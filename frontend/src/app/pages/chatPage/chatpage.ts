// todo add functionality

import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Button } from '../../components/button/button';
import { ChatInput } from '../../components/chatInput/chatInput';
import { IconButton } from '../../components/iconButton/iconButton';
import { AnswerPick, MessageList } from '../../components/messageList/messageList';
import {
  COUNCIL_ID,
  COUNCIL_SIZE,
  MODEL_OPTIONS,
  ModelSelector,
} from '../../components/modelSelector/modelSelector';
import { PastConvo } from '../../components/pastConvo/pastConvo';
import { ChatMessage } from '../../types/chatMessages';
import { ChatService } from '../../services/chatService';
import { MessageService } from '../../services/messageService';
import { ChatResponse } from '../../models/chat/chatResponse';
import { CouncilAnswer } from '../../models/message/CouncilAnswer';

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

  selectedModel = signal('google/gemma-4-31b-it:free');
  // The two models that answer when the AI Council is selected. Defaults to the first two.
  councilModels = signal<string[]>(MODEL_OPTIONS.slice(0, COUNCIL_SIZE).map((m) => m.id));
  isCouncil = computed(() => this.selectedModel() === COUNCIL_ID);

  // True while two AI Council answers are waiting for the user to pick one.
  awaitingPick = computed(() => this.messages().some((m) => m.choices));

  // New questions wait until the reply has arrived, the user has picked a council answer, and
  // (with the council) two models are ticked. The text box keeps what was typed meanwhile.
  canSend = computed(
    () =>
      !this.isLoading() &&
      !this.awaitingPick() &&
      (!this.isCouncil() || this.councilModels().length === COUNCIL_SIZE),
  );

  selectedModelLabel = computed(() => {
    if (this.isCouncil()) {
      return this.councilModels().length === COUNCIL_SIZE ? 'AI Council' : 'AI Council (pick 2)';
    }
    return MODEL_OPTIONS.find((m) => m.id === this.selectedModel())?.label ?? 'Choose AI model';
  });

  sidebarOpen = true;
  modelSelectorOpen = false;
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
    if (chatId === null || !this.canSend()) {
      return;
    }

    this.messages.update((list) => [...list, { text, role: 'user' }]);
    this.isLoading.set(true);

    if (this.isCouncil()) {
      this.askCouncil(chatId, text);
      return;
    }

    this.messageService
      .createMessage({ content: text, model: this.selectedModel() }, chatId)
      .subscribe({
        next: (replies) => {
          const reply = replies.find((m) => m.role === 'assistant');
          if (reply) {
            this.messages.update((list) => [...list, { text: reply.content, role: 'assistant' }]);
          }
          this.isLoading.set(false);
        },
        error: () =>
          this.showAssistantError(
            'Sorry, the model could not respond. It may be rate-limited right now. Try again in a moment or pick another model.',
          ),
      });
  }

  // AI Council: both models answer. The backend saves the question but not the answers:
  // an answer is only saved once the user picks it (see pickAnswer).
  private askCouncil(chatId: number, text: string): void {
    this.messageService.askCouncil({ content: text, models: this.councilModels() }, chatId).subscribe({
      next: (answers) => {
        this.isLoading.set(false);
        if (this.selectedConversation() !== chatId) {
          return;
        }
        if (answers.length >= 2) {
          // Show both answers side by side for the user to pick from.
          const choices = answers.slice(0, 2).map((a) => ({ text: a.content, model: a.model }));
          this.messages.update((list) => [...list, { text: '', role: 'assistant', choices }]);
        } else if (answers.length === 1) {
          // Only one model answered: nothing to pick, so save and show it as a normal answer.
          this.saveAnswer(chatId, answers[0]);
          this.messages.update((list) => [...list, { text: answers[0].content, role: 'assistant' }]);
        }
      },
      error: () =>
        this.showAssistantError(
          'Sorry, the AI Council could not respond. Try again in a moment, or pick a single model.',
        ),
    });
  }

  // The user picked one of two AI Council answers. Keep it as a normal answer, drop the other,
  // and save the picked one so it is still there after a reload.
  pickAnswer({ messageIndex, choiceIndex }: AnswerPick): void {
    const chatId = this.selectedConversation();
    const choices = this.messages()[messageIndex]?.choices;
    if (chatId === null || !choices) {
      return;
    }

    const kept = choices[choiceIndex];
    const before = this.messages();

    // Update the chat straight away, and undo it if the backend says no.
    this.messages.update((list) =>
      list.map((m, i) => (i === messageIndex ? { text: kept.text, role: 'assistant' } : m)),
    );

    this.saveAnswer(chatId, { content: kept.text, model: kept.model }, () => {
      if (this.selectedConversation() === chatId) {
        this.messages.set(before);
      }
      alert('Could not save your choice. Please try again.');
    });
  }

  private saveAnswer(chatId: number, answer: CouncilAnswer, onError = () => {}): void {
    this.messageService
      .chooseCouncilAnswer({ content: answer.content, model: answer.model }, chatId)
      .subscribe({
        error: (err) => {
          console.error('Failed to save the council answer', err);
          onError();
        },
      });
  }

  private showAssistantError(text: string): void {
    this.messages.update((list) => [...list, { text, role: 'assistant' }]);
    this.isLoading.set(false);
  }

  selectModel(model: string): void {
    this.selectedModel.set(model);
    // Keep the menu open for the council, so its two models can be picked straight away.
    if (model !== COUNCIL_ID) {
      this.modelSelectorOpen = false;
    }
  }

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }
}
