export interface MessageResponse {
  id: number;
  content: string;
  role: 'user' | 'assistant';
  createdAt: string;
  model: string;
  judgesChoice: boolean | null;
}
