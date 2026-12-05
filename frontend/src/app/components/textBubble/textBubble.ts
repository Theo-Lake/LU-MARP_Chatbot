import { Component, Input } from '@angular/core';
import { renderMarkdown } from '../../utils/markdown';

export type TextBubbleRole = 'assistant' | 'user';

@Component({
  selector: 'app-text-bubble',
  templateUrl: './textBubble.html',
  styleUrl: './textBubble.css'
})
export class TextBubble {
  @Input() role: TextBubbleRole = 'assistant';

  // Rendered once when the text arrives (not on every change check).
  // Assistant replies are shown as formatted markdown with clickable citations.
  // User messages stay plain text, so what someone types (e.g. *stars*) shows exactly as typed.
  @Input({ required: true }) set text(value: string) {
    this.plainText = value;
    this.html = renderMarkdown(value);
  }

  plainText = '';
  html = '';
}
