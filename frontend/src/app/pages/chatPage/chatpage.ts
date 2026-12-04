// todo add functionality

import { Component, ElementRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AddDocuments } from '../../components/addDocuments/addDocuments';
import { Button } from '../../components/button/button';
import { ChatInput } from '../../components/chatInput/chatInput';
import { IconButton } from '../../components/iconButton/iconButton';
import { MessageList } from '../../components/messageList/messageList';
import { ModelSelector } from '../../components/modelSelector/modelSelector';
import { ModelStore } from '../../services/modelStore';
import { PastConvo } from '../../components/pastConvo/pastConvo';
import { ChatMessage } from '../../types/chatMessages';
import { ChatService } from '../../services/chatService';
import { MessageService } from '../../services/messageService';
import { ChatResponse } from '../../models/chat/chatResponse';

// Placeholder name for chats created by sending a message. Replaced by an AI title after the first reply.
const NEW_CHAT_TITLE = 'New chat';

@Component({
  selector: 'app-chat-page',
  imports: [AddDocuments, Button, ChatInput, FormsModule, IconButton, MessageList, ModelSelector, PastConvo],
  templateUrl: './chatpage.html',
  styleUrl: './chatpage.css',
})
export class Chatpage implements OnInit {
  private chatService = inject(ChatService);
  private messageService = inject(MessageService);
  readonly modelStore = inject(ModelStore);

  conversations = signal<ChatResponse[]>([]);
  selectedConversation = signal<number | null>(null);
  messages = signal<ChatMessage[]>([]);
  isLoading = signal(false);

  sidebarOpen = true;
  modelSelectorOpen = false;
  isCreatingConversation = false;
  newConversationTitle = '';

  // `autofocus` doesn't fire for elements Angular inserts later, so focus the input when it appears.
  @ViewChild('newConversationInput') set newConversationInput(
    ref: ElementRef<HTMLInputElement> | undefined,
  ) {
    ref?.nativeElement.focus();
  }

  ngOnInit(): void {
    this.chatService.getAllChats().subscribe((chats) => this.conversations.set(chats));
  }

  startNewConversation(): void {
    this.isCreatingConversation = true;
    this.newConversationTitle = '';
    this.messages.set([]);
    this.selectedConversation.set(null);
  }

  cancelNewConversation(): void {
    this.isCreatingConversation = false;
    this.newConversationTitle = '';
  }

  saveNewConversation(): void {
    const title = this.newConversationTitle.trim();
    if (!title) {
      return;
    }

    this.chatService.createChat({ title }).subscribe({
      next: (chat) => {
        this.conversations.update((list) => [chat, ...list]);
        this.selectedConversation.set(chat.id);
        this.messages.set([]);
      },
      error: (err) => {
        console.error('Failed to create conversation', err);
        alert('Could not create the conversation. Is the backend running?');
      },
    });

    this.cancelNewConversation();
  }

  selectConversation(id: number): void {
    this.selectedConversation.set(id);
    this.isCreatingConversation = false;

    this.messageService.getAllMessages(id).subscribe((list) => {
      this.messages.set(list.map((m) => ({ text: m.content, role: m.role })));
    });
  }

  deleteConversation(id: number): void {
    this.chatService.deleteChat(id).subscribe({
      next: () => {
        this.conversations.update((list) => list.filter((c) => c.id !== id));

        if (this.selectedConversation() === id) {
          this.selectedConversation.set(null);
          this.messages.set([]);
        }
      },
      error: (err) => {
        console.error('Failed to delete conversation', err);
        alert('Could not delete the conversation. Please try again.');
      },
    });
  }

  renameConversation(id: number, title: string): void {
    const previous = this.conversations().find((c) => c.id === id)?.title;
    // Optimistic update so the sidebar reflects the new name immediately.
    this.conversations.update((list) => list.map((c) => (c.id === id ? { ...c, title } : c)));

    this.chatService.updateChat(id, { title }).subscribe({
      next: (chat) => {
        this.conversations.update((list) => list.map((c) => (c.id === id ? chat : c)));
      },
      error: (err) => {
        console.error('Failed to rename conversation', err);
        if (previous !== undefined) {
          this.conversations.update((list) =>
            list.map((c) => (c.id === id ? { ...c, title: previous } : c)),
          );
        }
        alert('Could not rename the conversation. Please try again.');
      },
    });
  }

  sendMessage(text: string): void {
    // Ignore new sends while a reply (or a new chat) is still on its way, so a double Enter
    // can't create two chats or send out of order.
    if (this.isLoading()) {
      return;
    }

    // Show the user's message straight away, before any request finishes.
    this.messages.update((list) => [...list, { text, role: 'user' }]);
    this.isLoading.set(true);

    const chatId = this.selectedConversation();
    if (chatId !== null) {
      this.requestReply(chatId, text);
      return;
    }

    // No conversation selected: create one, send the message into it, then let the AI name it.
    this.isCreatingConversation = false;
    this.chatService.createChat({ title: NEW_CHAT_TITLE }).subscribe({
      next: (chat) => {
        this.conversations.update((list) => [chat, ...list]);
        this.selectedConversation.set(chat.id);
        this.requestReply(chat.id, text);
      },
      error: (err) => {
        console.error('Failed to create conversation', err);
        this.showAssistantError('Could not start a new chat. Check the backend is running and try again.');
      },
    });
  }

  private requestReply(chatId: number, text: string): void {
    const model = this.modelStore.selected();
    const isCouncil = this.modelStore.isCouncil();
    const members = this.modelStore.councilMembers();
    const request = isCouncil ? { content: text, model, models: members } : { content: text, model };
    // "council" isn't a real model, so name new chats with one of its members.
    const titleModel = isCouncil ? members[0] : model;

    this.messageService.createMessage(request, chatId).subscribe({
      next: (replies) => {
        const reply = replies.find((m) => m.role === 'assistant');
        // Only show the reply if the user is still looking at this chat.
        if (reply && this.selectedConversation() === chatId) {
          this.messages.update((list) => [...list, { text: reply.content, role: 'assistant' }]);
        }
        this.isLoading.set(false);

        // Name the chat after its first successful reply. Checking the title (rather than only the
        // first attempt) means a chat whose first message failed still gets named on a later one.
        const chat = this.conversations().find((c) => c.id === chatId);
        if (chat?.title === NEW_CHAT_TITLE) {
          this.generateTitle(chatId, text, titleModel);
        }
      },
      error: () => {
        if (this.selectedConversation() === chatId) {
          const isCustom = this.modelStore.models().some((m) => m.id === model && m.custom);
          this.showAssistantError(
            isCouncil
              ? 'Sorry, the AI Council could not respond. Try again in a moment, or pick a single model.'
              : isCustom
              ? `Sorry, "${model}" could not respond. Check the ID exists on OpenRouter (free models end in ":free"), or pick another model.`
              : 'Sorry, the model could not respond. It may be rate-limited right now. Try again in a moment or pick another model.',
          );
        } else {
          this.isLoading.set(false);
        }
      },
    });
  }

  // Asks the AI for a short title, like ChatGPT does. Falls back to the start of the first message.
  private generateTitle(chatId: number, firstMessage: string, model: string): void {
    const setTitle = (chat: ChatResponse) =>
      this.conversations.update((list) => list.map((c) => (c.id === chatId ? chat : c)));

    this.chatService.generateTitle(chatId, model).subscribe({
      next: setTitle,
      error: () => {
        const title = firstMessage.length > 40 ? `${firstMessage.slice(0, 40)}…` : firstMessage;
        this.chatService.updateChat(chatId, { title }).subscribe({ next: setTitle, error: () => {} });
      },
    });
  }

  private showAssistantError(text: string): void {
    this.messages.update((list) => [...list, { text, role: 'assistant' }]);
    this.isLoading.set(false);
  }

  closeModelSelector(): void {
    this.modelSelectorOpen = false;
  }

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }
}
