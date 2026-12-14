import { Component, Input } from '@angular/core';
import { TextBubble } from '../textBubble/textBubble';
import { ChatMessage } from '../../types/chatMessages';
import { JUDGE_LABEL, modelLabel } from '../modelSelector/modelSelector';

@Component({
  selector: 'app-message-list',
  imports: [TextBubble],
  templateUrl: './messageList.html',
  styleUrl: './messageList.css',
})
export class MessageList {
  @Input() messages: ChatMessage[] = [];
  // The models that are still answering. One "thinking" bubble is shown per model:
  // one for a normal question, two side by side for the AI Council.
  @Input() loadingModels: string[] = [];

  @Input() judging = false;

  readonly modelLabel = modelLabel; // the model's name under each answer

  readonly judgeLabel = JUDGE_LABEL;

  get isLoading(): boolean {
    return this.loadingModels.length > 0;
  }
}
