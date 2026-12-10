import { TextBubbleRole } from '../components/textBubble/textBubble';

// One of the two answers in an AI Council comparison.
export interface AnswerChoice {
  text: string;
  model: string;
}

export interface ChatMessage {
  text: string;
  role: TextBubbleRole;
  // Set while the user still has to pick between two AI Council answers. Shown side by side.
  choices?: AnswerChoice[];
  // The model that wrote an assistant answer. Its name is shown under the bubble.
  model?: string;
  // A short warning shown under the bubble, e.g. that one council model failed.
  notice?: string;
}
