# Tier 2 feature: Multi-Model Council

> Status: design only. Nothing in this document is implemented yet. Endpoint and field names are drafts.

## What

Instead of one model answering, several models answer the same question in parallel.
A separate judge model then reads all the answers and picks the best one.
The user sees only that best answer.

**Why we chose it:** Free models often give different or wrong answers.
A judge helps pick the answer that is best supported by MARP.

### User stories

**1. As a student, I want the answer to be checked against other models' answers, so that I get the most reliable one.**
- Each question is answered by more than one model.
- Only one answer is shown in the chat.

**2. As a student, I want the chosen answer to stick to MARP, so that I can trust its citations.**
- The judge is told to prefer answers that are supported by the MARP passages and cite them correctly.
- The shown answer contains `[Title, p.N, URL]` citations, the same as a normal answer.

**3. As a student, I want to still get an answer when one model is down, so that the chat keeps working.**
- If one model fails or is rate-limited, the council continues with the answers it has.
- If only one answer comes back, that answer is returned without judging.

## Where it fits

```mermaid
flowchart LR
    FE[frontend]
    BE[backend<br/>MessageService]:::changed
    RS[retrieval-service]
    LP[llm-proxy<br/>new council endpoint]:::changed
    OR[(OpenRouter)]

    FE -->|HTTP| BE
    BE -->|HTTP /search| RS
    BE -->|HTTP council request| LP
    LP -->|parallel calls, one per model| OR
    LP -->|judge call| OR

    classDef changed fill:#ffe9a8,stroke:#b58900
```

- **llm-proxy:** gets the council logic. It already has a TODO for this in `main.py`. The proxy already holds the OpenRouter key and already makes the model calls, so all LLM work stays in one service.
- **backend:** `MessageService` calls the council endpoint instead of `POST /llm/generate`. Building the prompt with the MARP passages doesn't change.
- **frontend:** an "AI Council" option in the model menu, with checkboxes to pick at least 2 member models. Done (see Backend below for what it sends).
- **retrieval, embedding, document services:** no change.

## Interfaces

### New endpoint (llm-proxy), draft

`POST /llm/council`

The request is the same as `POST /llm/generate`, but it takes a list of models instead of one.

```json
{
  "models": ["<model A>", "<model B>", "<model C>"],
  "messages": [
    { "role": "system", "content": "Answer the question using only the MARP passages below. ..." },
    { "role": "user", "content": "How long do I have to appeal after my exam?" }
  ]
}
```

The response is the best answer and the model that wrote it, the same shape as `POST /llm/generate`.

```json
{
  "model": "<model that wrote the best answer>",
  "content": "You normally have 15 calendar days ... [Academic Appeals, p.3, https://...]"
}
```

Because the response shape is the same, the backend only needs to change which endpoint it calls.
`POST /llm/generate` stays as it is.

### Backend

`POST /api/chats/{chatId}/messages` keeps the same response.
The saved assistant message stores the model that wrote the chosen answer in its existing `model` field.

When the user picks the council, the frontend already sends `model: "council"` and the chosen members in a new `models` field:

```json
{
  "content": "How long do I have to appeal after my exam?",
  "model": "council",
  "models": ["nvidia/nemotron-3.5-super-vl:free", "google/gemma-4-31b-it:free"]
}
```

To do on the backend: add `models` to `CreateMessageRequest`, and when `model` is `"council"`, call `POST /llm/council` with those models.
Until then the backend ignores `models` and sends `"council"` to OpenRouter as a model name, which fails, and the chat shows an error.

### Events

None planned for now.

### Data model

No change. The `messages.model` column already stores which model produced an answer.

## How

1. The llm-proxy sends the same messages to every model at the same time (`asyncio.gather` with the existing async `httpx` client).
2. Failed or timed-out calls are logged and skipped. If no model answers, the request fails as it does today.
3. If more than one answer came back, the proxy sends one more request to a judge model.
   - That request contains the MARP passages, the question and the numbered answers.
   - The judge is asked to reply with only the number of the best answer.
   - "Best" means supported by the passages, with correct citations and no information that isn't in the passages.
4. The proxy returns the chosen answer. If the judge's reply can't be read as a number, it returns the first answer.

**Alternative considered:** We considered showing all the answers side by side.
We chose a single best answer instead, to keep the UI simple.

## Plan

Sprint 2 backlog items:

Sizes are rough: S = up to half a day, M = 1–2 days.
Owners are the team members who wrote the related code in Sprint 1.
Each item also has a co-owner, so the work and the knowledge are shared across the team.

| Item | Issue | Size | Owner | Co-owner |
|---|---|---|---|---|
| Parallel calls to several models in the llm-proxy | #28 | M | Theo Scarton Lago | Velislav Karabelyov |
| Judge prompt and choosing the best answer | #28 | M | Theo Scarton Lago | Abdel Rahman Moustafa |
| `POST /llm/council` endpoint and schemas | #28 | S | Theo Scarton Lago | Velislav Karabelyov |
| Backend calls the council endpoint | _new_ | S | Theo Scarton Lago | Abdel Rahman Moustafa |
| Tests for the council logic | _new_ | M | Velislav Karabelyov | Theo Scarton Lago |

## Verification

**Automated (pytest in the llm-proxy, OpenRouter mocked):**
- All models are called, and the judge picks answer 2 → answer 2 is returned with its model.
- One model fails → the council still returns an answer from the others.
- Only one answer → it is returned without calling the judge.
- The judge replies with something that isn't a number → the first answer is returned.

**Manual:**
- Ask questions from the test catalogue and check that the answer has correct citations.
- Read the llm-proxy logs to see each model's answer and which one the judge picked.
