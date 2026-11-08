// todo add functionality

import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Button } from '../../components/button/button';
import { ChatInput } from '../../components/chatInput/chatInput';
import { IconButton } from '../../components/iconButton/iconButton';
import { MessageList } from '../../components/messageList/messageList';
import { ModelSelector } from '../../components/modelSelector/modelSelector';
import { PastConvo } from '../../components/pastConvo/pastConvo';
import { ChatMessage } from '../../types/chatMessages';

@Component({
  selector: 'app-chat-page',
  imports: [Button, ChatInput, FormsModule, IconButton, MessageList, ModelSelector, PastConvo],
  templateUrl: './chatpage.html',
  styleUrl: './chatpage.css',
})
export class Chatpage {
  messages: ChatMessage[] = [];
  isLoading = false;
  sidebarOpen = true;
  modelSelectorOpen = false;
  selectedModel = 'chatGPT';
  selectedConversation = 0;
  isCreatingConversation = false;
  newConversationTitle = '';
  conversations = [
    'Academic regulations',
    'Course registration requirements',
    'Exam and assessment policies',
  ]; //TODO fetch from DB and make it dynamic

  sendMessage(text: string): void {
    this.messages.push({ text, role: 'user' });
  }

  startNewConversation(): void {
    this.isCreatingConversation = true;
    this.newConversationTitle = '';
    this.messages = [];
    this.selectedConversation = -1;
  }

  saveNewConversation(): void {
    const title = this.newConversationTitle.trim();

    if (!title) {
      return;
    }

    this.conversations = [title, ...this.conversations];
    this.selectedConversation = 0;
    this.isCreatingConversation = false;
    this.newConversationTitle = '';
  }

  selectConversation(index: number): void {
    this.selectedConversation = index;
    this.isCreatingConversation = false;
    this.messages = [];
  }

  deleteConversation(index: number): void {
    this.conversations = this.conversations.filter((_, conversationIndex) => conversationIndex !== index);

    if (this.conversations.length === 0) {
      this.selectedConversation = -1;
      this.messages = [];
      return;
    }

    if (index === this.selectedConversation) {
      this.selectedConversation = Math.min(index, this.conversations.length - 1);
      this.messages = [];
    } else if (index < this.selectedConversation) {
      this.selectedConversation--;
    }
  }

  selectModel(model: string): void {
    this.selectedModel = model;
    this.modelSelectorOpen = false;
  }

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }
}
