import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CreateMessageRequest } from '../models/message/CreateMessageRequest';
import { MessageResponse } from '../models/message/messageResponse';
import { environment } from '../../environments/environment';
import { CouncilAnswer } from '../models/message/CouncilAnswer';

@Injectable({ providedIn: 'root' })
export class MessageService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/chats`;

  getAllMessages(chatId: number) {
    return this.http.get<MessageResponse[]>(`${this.baseUrl}/${chatId}/messages`);
  }

  createMessage(request: CreateMessageRequest, chatId: number) {
    return this.http.post<MessageResponse[]>(`${this.baseUrl}/${chatId}/messages`, request);
  }

  askCouncil(request: CreateMessageRequest, chatId: number) {
    return this.http.post<CouncilAnswer[]>(`${this.baseUrl}/${chatId}/messages/council`, request);
  }

  chooseCouncilAnswer(request: CreateMessageRequest, chatId: number) {
    return this.http.post<MessageResponse>(
      `${this.baseUrl}/${chatId}/messages/council/choose`,
      request,
    );
  }
}
