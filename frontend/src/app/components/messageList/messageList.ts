import { Component, EventEmitter, Input, Output } from '@angular/core';
import { TextBubble } from '../textBubble/textBubble';
import { ChatMessage } from '../../types/chatMessages';
import { modelLabel } from '../modelSelector/modelSelector';

// Which answer the user picked in an AI Council comparison.
export interface AnswerPick {
  messageIndex: number; // position of the comparison in the chat
  choiceIndex: number; // 0 = left answer, 1 = right answer
}

@Component({
  selector: 'app-message-list',
  imports: [TextBubble],
  templateUrl: './messageList.html',
  styleUrl: './messageList.css'
})
export class MessageList {
  @Input() messages: ChatMessage[] = [];
  @Input() isLoading = false;
  @Output() picked = new EventEmitter<AnswerPick>();

  readonly modelLabel = modelLabel; // the model's name above each answer

  pick(messageIndex: number, choiceIndex: number): void {
    this.picked.emit({ messageIndex, choiceIndex });
  }
}
