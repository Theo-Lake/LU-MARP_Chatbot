// todo add functionality

import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Button } from '../../components/button/button';
import { ChatInput } from '../../components/chatInput/chatInput';
import { IconButton } from '../../components/iconButton/iconButton';
import { MessageList } from '../../components/messageList/messageList';
import { MODEL_OPTIONS, ModelSelector } from '../../components/modelSelector/modelSelector';
import { PastConvo } from '../../components/pastConvo/pastConvo';
import { ChatMessage } from '../../types/chatMessages';
import { ChatService } from '../../services/chatService';
import { MessageService } from '../../services/messageService';
import { ChatResponse } from '../../models/chat/chatResponse';

@Component({
  selector: 'app-chat-page',
  imports: [Button, ChatInput, FormsModule, IconButton, MessageList, ModelSelector, PastConvo],
  templateUrl: './chatpage.html',
  styleUrl: './chatpage.css',
})
export class Chatpage implements OnInit {
  private chatService = inject(ChatService);
  private messageService = inject(MessageService);

  conversations = signal<ChatResponse[]>([]);
  selectedConversation = signal<number | null>(null);
  messages = signal<ChatMessage[]>([]);
  isLoading = signal(false);

  sidebarOpen = true;
  modelSelectorOpen = false;
  selectedModel = 'google/gemma-4-31b-it:free';
  isCreatingConversation = false;
  newConversationTitle = '';

  ngOnInit(): void {
    this.chatService.getAllChats().subscribe((chats) => this.conversations.set(chats));
  }

  startNewConversation(): void {
    this.isCreatingConversation = true;
    this.newConversationTitle = '';
    this.messages.set([]);
    this.selectedConversation.set(null);
  }

  saveNewConversation(): void {
    const title = this.newConversationTitle.trim();
    if (!title) {
      return;
    }

    this.chatService.createChat({ title }).subscribe((chat) => {
      this.conversations.update((list) => [chat, ...list]);
      this.selectedConversation.set(chat.id);
    });

    this.isCreatingConversation = false;
    this.newConversationTitle = '';
  }

  selectConversation(id: number): void {
    this.selectedConversation.set(id);
    this.isCreatingConversation = false;

    this.messageService.getAllMessages(id).subscribe((list) => {
      this.messages.set(list.map((m) => ({ text: m.content, role: m.role })));
    });
  }

  deleteConversation(id: number): void {
    this.chatService.deleteChat(id).subscribe(() => {
      this.conversations.update((list) => list.filter((c) => c.id !== id));

      if (this.selectedConversation() === id) {
        this.selectedConversation.set(null);
        this.messages.set([]);
      }
    });
  }

  sendMessage(text: string): void {
    const chatId = this.selectedConversation();
    if (chatId === null) {
      return;
    }

    this.messages.update((list) => [...list, { text, role: 'user' }]);
    this.isLoading.set(true);

    this.messageService
      .createMessage({ content: text, model: this.selectedModel }, chatId)
      .subscribe({
        next: (replies) => {
          const reply = replies.find((m) => m.role === 'assistant');
          if (reply) {
            this.messages.update((list) => [...list, { text: reply.content, role: 'assistant' }]);
          }
          this.isLoading.set(false);
        },
        error: () => {
          this.messages.update((list) => [
            ...list,
            {
              text: 'Sorry, the model could not respond. It may be rate-limited right now. Try again in a moment or pick another model.',
              role: 'assistant',
            },
          ]);
          this.isLoading.set(false);
        },
      });
  }

  get selectedModelLabel(): string {
    return (
      MODEL_OPTIONS.find((model) => model.id === this.selectedModel)?.label ?? 'Choose AI model'
    );
  }

  selectModel(model: string): void {
    this.selectedModel = model;
    this.modelSelectorOpen = false;
  }

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }
}
