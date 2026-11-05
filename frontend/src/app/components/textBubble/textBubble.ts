// todo add functionality

import { Component, Input } from '@angular/core';

export type TextBubbleRole = 'assistant' | 'user';

@Component({
  selector: 'app-text-bubble',
  templateUrl: './textBubble.html',
  styleUrl: './textBubble.css'
})
export class TextBubble {
  @Input({ required: true }) text = '';
  @Input() role: TextBubbleRole = 'assistant';
}