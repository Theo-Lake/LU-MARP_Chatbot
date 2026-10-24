import { Component } from '@angular/core';
import { Button } from '../../components/button/button';
import { ChatInput } from '../../components/chatInput/chatInput';
import { PastConvo } from '../../components/pastConvo/pastConvo';
import { TextBubble, TextBubbleRole } from '../../components/textBubble/textBubble';

interface ChatMessage {
  text: string;
  role: TextBubbleRole;
}

@Component({
  selector: 'app-chat-page',
  imports: [Button, ChatInput, PastConvo, TextBubble],
  templateUrl: './chatpage.html',
  styleUrl: './chatpage.css',
})
export class Chatpage {
  messages: ChatMessage[] = [];
  selectedConversation = 0;
  conversations = [
    'Academic regulations',
    'Course registration requirements',
    'Exam and assessment policies',
  ]; //TODO fetch from DB and make it dynamic

  sendMessage(text: string): void {
    this.messages.push({ text, role: 'user' });
  }
}
