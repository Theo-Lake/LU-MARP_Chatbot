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
  modelLabel,
} from '../../components/modelSelector/modelSelector';
import { PastConvo } from '../../components/pastConvo/pastConvo';
import { ChatMessage } from '../../types/chatMessages';
import { ChatService } from '../../services/chatService';
import { MessageService } from '../../services/messageService';
import { ChatResponse } from '../../models/chat/chatResponse';
import { CouncilAnswer } from '../../models/message/CouncilAnswer';

// Must match MessageService.NO_CONTEXT_MODEL in the backend.
const NO_CONTEXT_MODEL = 'MARP Assistant';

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
  // The models that are still answering: one for a normal question, two for the AI Council.
  loadingModels = signal<string[]>([]);
  isLoading = computed(() => this.loadingModels().length > 0);

  selectedModel = signal('deepseek/deepseek-v4.1-flash-1017');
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
      this.messages.set(
        list.map((m) => ({
          text: m.content,
          role: m.role,
          model: m.role === 'assistant' ? m.model : undefined,
        })),
      );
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

  // Rename a chat. The sidebar shows the new name straight away, and goes back to the old one
  // if the backend could not save it.
  renameConversation(id: number, title: string): void {
    const previous = this.conversations().find((c) => c.id === id)?.title;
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
    if (this.canSend() == false) {
      return;
    }

    const chatId = this.selectedConversation();

    if (chatId !== null) {
      this.sendToChat(chatId, text);
      return;
    }
    this.chatService.createChat({ title: 'New chat' }).subscribe({
      next: (chat) => {
        this.conversations.update((list) => [chat, ...list]);
        this.selectedConversation.set(chat.id);
        this.sendToChat(chat.id, text);
      },
      error: () => this.showAssistantError('Could not start a new chat. Please try again.'),
    });
  }

  private sendToChat(chatId: number, text: string): void {
    const isFirstMessage = this.messages().length === 0;
    this.messages.update((list) => [...list, { text, role: 'user' }]);
    if (this.isCouncil()) {
      this.askCouncil(chatId, text, isFirstMessage);
      return;
    }

    const model = this.selectedModel();
    this.loadingModels.set([model]);

    this.messageService.createMessage({ content: text, model }, chatId).subscribe({
      next: (replies) => {
        const reply = replies.find((m) => m.role === 'assistant');
        if (reply) {
          this.messages.update((list) => [
            ...list,
            { text: reply.content, role: 'assistant', model: reply.model },
          ]);
        }
        this.loadingModels.set([]);
        if (isFirstMessage) {
          this.updateChatTitle(chatId);
        }
      },
      error: () =>
        this.showAssistantError(
          `Sorry, ${modelLabel(model)} could not respond. It may be rate-limited right now. Try again in a moment or pick another model.`,
        ),
    });
  }

  private updateChatTitle(chatId: number): void {
    this.chatService
      .getChatById(chatId)
      .subscribe((chat) =>
        this.conversations.update((list) => list.map((c) => (c.id === chatId ? chat : c))),
      );
  }
  // AI Council: both models answer. The backend saves the question but not the answers:
  // an answer is only saved once the user picks it (see pickAnswer).
  private askCouncil(chatId: number, text: string, isFirstMessage: boolean): void {
    const asked = this.councilModels();
    this.loadingModels.set(asked);

    this.messageService.askCouncil({ content: text, models: asked }, chatId).subscribe({
      next: (answers) => {
        this.loadingModels.set([]);
        if (isFirstMessage) {
          this.updateChatTitle(chatId);
        }
        if (this.selectedConversation() !== chatId) {
          return;
        }
        if (answers.length >= 2) {
          // Show both answers side by side for the user to pick from.
          const choices = answers.slice(0, 2).map((a) => ({ text: a.content, model: a.model }));
          this.messages.update((list) => [...list, { text: '', role: 'assistant', choices }]);
          const answer = answers[0];
          this.saveAnswer(chatId, answer);
          this.messages.update((list) => [
            ...list,
            { text: answer.content, role: 'assistant', model: answer.model },
          ]);
        } else if (answers.length === 1) {
          // Only one model answered: nothing to pick, so save and show it as a normal answer,
          // with a note saying which model failed. The llm-proxy leaves failed models out.
          const answer = answers[0];
          const failed = asked
            .filter((m) => m !== answer.model)
            .map(modelLabel)
            .join(' and ');
          this.saveAnswer(chatId, answer);
          this.messages.update((list) => [
            ...list,
            {
              text: answer.content,
              role: 'assistant',
              model: answer.model,
              notice: `${failed} could not answer, so only ${modelLabel(answer.model)}'s answer is shown.`,
            },
          ]);
        }
      },
      error: () =>
        this.showAssistantError(
          `Sorry, neither ${asked.map(modelLabel).join(' nor ')} could answer. Try again in a moment, or pick a single model.`,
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
      list.map((m, i) =>
        i === messageIndex ? { text: kept.text, role: 'assistant', model: kept.model } : m,
      ),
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
    this.loadingModels.set([]);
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
