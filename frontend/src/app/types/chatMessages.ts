import { TextBubbleRole } from '../components/textBubble/textBubble';

export interface AnswerChoice {
  text: string;
  model: string;
}

export interface ChatMessage {
  text: string;
  role: TextBubbleRole;
  otherAnswer?: AnswerChoice;
  // The model that wrote an assistant answer. Its name is shown under the bubble.
  model?: string;
  // A short warning shown under the bubble, e.g. that one council model failed.
  notice?: string;
}
