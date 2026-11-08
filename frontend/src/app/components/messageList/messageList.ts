// todo add functionality

import { Component, Input } from '@angular/core';
import { TextBubble } from '../textBubble/textBubble';
import { ChatMessage } from '../../types/chatMessages';

@Component({
  selector: 'app-message-list',
  imports: [TextBubble],
  templateUrl: './messageList.html',
  styleUrl: './messageList.css'
})
export class MessageList {
  @Input() messages: ChatMessage[] = [];
  @Input() isLoading = false;
}