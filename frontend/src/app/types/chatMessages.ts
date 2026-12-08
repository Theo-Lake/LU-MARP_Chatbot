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
}
