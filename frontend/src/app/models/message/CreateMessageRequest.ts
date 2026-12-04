export interface CreateMessageRequest {
  content: string;
  // An OpenRouter model ID, or "council" to ask several models and let a judge pick the best answer.
  model: string;
  // Only sent with model "council": the models that answer.
  models?: string[];
}
