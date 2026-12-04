import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ChatResponse } from '../models/chat/chatResponse';
import { CreateChatRequest } from '../models/chat/CreateChatRequest';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api/chats';

  getAllChats() {
    return this.http.get<ChatResponse[]>(this.baseUrl);
  }

  createChat(request: CreateChatRequest) {
    return this.http.post<ChatResponse>(this.baseUrl, request);
  }
  getChatById(id: number) {
    return this.http.get<ChatResponse>(`${this.baseUrl}/${id}`);
  }
  updateChat(id: number, request: CreateChatRequest) {
    return this.http.put<ChatResponse>(`${this.baseUrl}/${id}`, request);
  }
  generateTitle(id: number, model: string) {
    return this.http.post<ChatResponse>(`${this.baseUrl}/${id}/title`, { model });
  }
  deleteChat(id: number) {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
