# Tier 2 feature: AI Council (compare two models)

> Status: implemented (backend, llm-proxy and frontend).
> This replaces the earlier design, where a judge model picked the best answer. Now the **user** is the judge.

## What

The user picks **two** models. Both answer the same question, and the chat shows the two answers side by side with a line between them.
The user clicks **"Use this answer"** under the better one. The chat then keeps only that answer, and the other one is dropped.

**Why we chose it:** free models often give different or wrong answers. Seeing two answers side by side lets the student pick the one that is clearer and better supported by the cited documents. It also shows how different models compare.

### User stories

**1. As a student, I want to see two models' answers side by side, so that I can compare them.**
- With the AI Council selected and two models ticked, each question gets two answers, shown in two columns.
- Each answer shows the name of the model that wrote it.

**2. As a student, I want to keep only the better answer, so that my chat stays clean.**
- Clicking "Use this answer" keeps that answer as a normal message, also after a reload. The other answer is not saved.
- Until one is picked, a new question can't be sent. The text box keeps what was typed.

**3. As a student, I want to still get an answer when one model is down.**
- If only one of the two models answers, that answer is saved and shown as a normal answer, with nothing to pick.
- If both fail, the chat shows an error message.

## Where it fits

```mermaid
flowchart LR
    FE[frontend]:::changed
    BE[backend<br/>MessageService]:::changed
    RS[retrieval-service]
    LP[llm-proxy<br/>/llm/council]:::changed
    OR[(OpenRouter)]

    FE -->|"POST messages/council"| BE
    FE -->|"POST messages/council/choose"| BE
    BE -->|HTTP /search| RS
    BE -->|"POST /llm/council"| LP
    LP -->|both models at the same time| OR

    classDef changed fill:#ffe9a8,stroke:#b58900
```

- **frontend:** the model menu has "AI Council" with **exactly 2** models ticked. It shows the two answers side by side and lets the user pick one.
- **backend:** `/council` builds the prompt as for a normal question and asks the llm-proxy for both answers. `/council/choose` saves the picked answer.
- **llm-proxy:** `/llm/council` calls the models at the same time (`asyncio.gather`), so it takes about as long as one answer. A model that fails is skipped.
- **retrieval, embedding, document services:** no change.

## Interfaces

### Asking: `POST /api/chats/{chatId}/messages/council`

```json
{
  "content": "How long do I have to appeal after my exam?",
  "models": ["nvidia/nemotron-3.5-super-vl:free", "google/gemma-4-31b-it:free"]
}
```

- Saves the **question** only. The answers are not saved yet.
- Returns `200` with the answers, one per model that answered:

```json
[
  { "model": "nvidia/nemotron-3.5-super-vl:free", "content": "You have 15 days ... [Academic Appeals, p.3, ...]" },
  { "model": "google/gemma-4-31b-it:free", "content": "Appeals must be made within 15 calendar days ... [Academic Appeals, p.3, ...]" }
]
```

- `400` if `models` is empty or has more than 2 models. `404` if the chat doesn't exist.
- If both models fail, the llm-proxy returns `502` and the backend fails the request.

### Picking: `POST /api/chats/{chatId}/messages/council/choose`

```json
{ "content": "You have 15 days ... [Academic Appeals, p.3, ...]", "model": "nvidia/nemotron-3.5-super-vl:free" }
```

Saves the picked answer as an `assistant` message with its model, and returns it with `201`.
The frontend also calls this by itself when only one model answered.

### Loading a chat: `GET /api/chats/{chatId}/messages` (no change)

Only the question and the picked answer are saved, so a chat loads like any other chat.

### Note: reloading before picking

The answers live only in the page until one is picked. If the page is reloaded (or another chat is opened) before picking, the two answers are gone and the chat shows the question with no answer.
Keeping them would need the backend to save both answers and delete the other one after the pick.

### Data model

No change. `messages.model` already stores which model wrote an answer.

## Plan

| Item | Owner |
|---|---|
| llm-proxy: `POST /llm/council` | Theo Scarton Lago |
| Backend: `/council` and `/council/choose` | Theo Scarton Lago |
| Frontend: service calls (`askCouncil`, `chooseCouncilAnswer`) | Theo Scarton Lago |
| Frontend: pick 2 models, side-by-side answers, pick one | Abdel Rahman Moustafa |

## Verification

**Manual (browser, real backend):**
- Select AI Council: two models are ticked by default, and a third can't be ticked until one is unticked.
- Ask a question: both answers appear side by side, each with its model name. A new question can't be sent yet.
- Click "Use this answer": the other answer disappears. After a reload, the picked answer is still there.
- When one of the two models fails (for example GeXing, which is no longer on OpenRouter), the other model's answer is shown and saved as a normal answer.
