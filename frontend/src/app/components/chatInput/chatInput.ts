// todo add functionality

import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { IconButton } from '../iconButton/iconButton';

@Component({
  selector: 'app-chat-input',
  imports: [FormsModule, IconButton],
  templateUrl: './chatInput.html',
  styleUrl: './chatInput.css',
})
export class ChatInput {
  // While a reply is loading, keep what the user typed instead of sending (and clearing) it.
  @Input() busy = false;
  @Output() messageSent = new EventEmitter<string>();

  question = '';

  sendMessage(): void {
    const text = this.question.trim();

    if (!text || this.busy) {
      return;
    }

    this.messageSent.emit(text);
    this.question = '';
  }

  handleKeydown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }
}
