import { TextBubbleRole } from '../components/textBubble/textBubble';

export interface ChatMessage {
  text: string;
  role: TextBubbleRole;
}