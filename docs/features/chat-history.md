# Tier 1 feature: Chat History Persistence

> Status at the end of Sprint 2: implemented. All 6 planned Sprint 2 items are done, and 6 more improvements were added.
> See [Plan and status](#plan-and-status).

## What

Every chat and every message is saved in PostgreSQL.
Users can see their past chats in the sidebar, open one to read it again, continue it, rename it or delete it.

**Why we chose it:** Students often come back to the same regulations.
Saving chats lets them reread answers and ask follow-up questions without starting again.

Most of the feature was built in Sprint 1 (issues #7, #12, #19, #24).
Sprint 2 finishes the missing parts and fixes the bugs listed under [Plan](#plan).

### User stories

**1. As a student, I want my chats to be saved, so that I can come back to an answer later.**
- After a page reload, all chats are still listed in the sidebar.
- After `docker compose down` and `docker compose up`, the chats and messages are still there.

**2. As a student, I want to open an old chat and continue it, so that I don't have to ask everything again.**
- Clicking a chat in the sidebar shows all its messages, oldest first.
- A new question in that chat is added to the same chat.
- The earlier messages of the chat are sent to the LLM as context.

**3. As a student, I want to rename and delete chats, so that my list stays tidy.**
- Deleting a chat removes it and all its messages.
- Renaming a chat changes its title in the sidebar and in the database.

## Where it fits

```mermaid
flowchart LR
    FE[frontend<br/>sidebar, chat page]:::changed
    BE[backend<br/>ChatController, MessageController]:::changed
    DB[(PostgreSQL<br/>chats, messages)]:::changed
    RS[retrieval-service]
    LP[llm-proxy]

    FE -->|HTTP| BE
    BE -->|JDBC| DB
    BE -->|HTTP| RS
    BE -->|HTTP| LP

    classDef changed fill:#ffe9a8,stroke:#b58900
```

The highlighted parts are the ones this feature touches.
- **frontend:** the sidebar (`pastConvo`) and the chat page.
- **backend:** the chat and message endpoints and the `Chat` and `Message` JPA entities.
- **database:** a PostgreSQL 17 container with a Docker volume (`postgres-data`), so the data survives restarts.

No other service changes.

## Interfaces

### REST endpoints (backend)

| Endpoint | Purpose |
|---|---|
| `GET /api/chats` | List chats |
| `POST /api/chats` | Create a chat |
| `GET /api/chats/{id}` | Get one chat |
| `PUT /api/chats/{id}` | Rename a chat |
| `DELETE /api/chats/{id}` | Delete a chat and its messages |
| `GET /api/chats/{chatId}/messages` | Get a chat's messages |
| `POST /api/chats/{chatId}/messages` | Ask a question and save the question and the answer |
| `POST /api/chats/{chatId}/messages/council` | Ask the AI Council and save the question and both answers (Tier 2, see [multi-model-council.md](multi-model-council.md)) |

Request and response examples are in [api.md](../api.md).

### Events

None. Chat history only uses synchronous HTTP between the frontend, the backend and the database.

### Data model

```mermaid
erDiagram
    chats ||--o{ messages : has
    chats {
        bigint id PK
        varchar title
        timestamp created_at
    }
    messages {
        bigint id PK
        bigint chat_id FK
        varchar role "user or assistant"
        text content
        varchar model "OpenRouter model ID"
        timestamp created_at
        boolean judges_choice "AI Council only, else null"
    }
```

The tables are created by Hibernate from the JPA entities (`ddl-auto: update`).
`judges_choice` was added in Sprint 2 for the AI Council (PR #94, 13.12). Hibernate added the column to the existing table on start-up; old messages have `null`.

## How

- Spring Data JPA repositories (`ChatRepository`, `MessageRepository`) handle all database access.
- Messages are loaded with `findByChatIdOrderByCreatedAtAsc`, so a chat is always shown in the order it was written.
- When a question is asked, the backend loads the chat's previous messages and sends them to the LLM together with the MARP passages.
  - This lets follow-up questions like "What about bachelors?" work.
  - Only the latest 10 messages are sent, so a long chat doesn't make the prompt too long. This is set with `app.max-history-messages` (env `MAX_HISTORY_MESSAGES`, `0` = no limit).
- If the LLM call fails, the question that was just saved is deleted again, so the chat never keeps a question without an answer.
- Each message stores the model that produced it. The AI Council uses this to show which model wrote each answer.
- AI Council answers the judge did not pick (`judges_choice = false`) are saved and shown, but not sent to the LLM as history.
- Deleting a chat deletes its messages first, then the chat.

**Alternative considered:** We considered saving chats in the browser's localStorage.
We chose PostgreSQL so chats survive a browser reset, and so the backend can send earlier messages to the LLM as context.

## Plan and status

This plan was written at the end of Sprint 1 (11.11). The status columns were filled in at the end of Sprint 2 (15.12), from the merged pull requests.

Sizes are rough: S = up to half a day, M = 1–2 days.
Owners are the team members who wrote the related code in Sprint 1.
Each item also has a co-owner, so the work and the knowledge are shared across the team.

| Item | Issue | Size | Owner | Co-owner | Status |
|---|---|---|---|---|---|
| Rename a chat from the sidebar (the endpoint already exists) | #26 | S | Abdel Rahman Moustafa | Theo Scarton Lago | ✅ Done, PR #78 (08.12) and PR #83 (09.12) |
| Sending a message without a chat creates a new chat automatically | #26 | S | Abdel Rahman Moustafa | Theo Scarton Lago | ✅ Done, PR #83 (09.12) |
| Return `404` instead of `500` for a missing chat in `ChatService` | _new_ | S | Velislav Karabelyov | Abdel Rahman Moustafa | ✅ Done, branch `fix/further-needed-fixes` (15.12). `GET`, `PUT` and `DELETE /api/chats/{id}` return `404` |
| Don't keep a question without an answer when the LLM call fails | _new_ | S | Theo Scarton Lago | Velislav Karabelyov | ✅ Done, branch `fix/further-needed-fixes` (15.12). If the LLM fails, the question is deleted again and the request fails with `502` |
| Limit how many earlier messages are sent to the LLM (TODO in `MessageService`) | _new_ | M | Theo Scarton Lago | Abdel Rahman Moustafa | ✅ Done, branch `fix/further-needed-fixes` (15.12). Only the latest 10 messages are sent (`MAX_HISTORY_MESSAGES`) |
| Backend tests for the chat and message endpoints | _new_ | M | Velislav Karabelyov | Abdel Rahman Moustafa | ✅ Done by Theo Scarton Lago, PR #60 (09.12) |

**Not in the plan, but done in Sprint 2:**

| Item | PR |
|---|---|
| A new chat gets a title automatically: the model writes a short title from the first question, or the question itself is used if that fails | #83 (09.12) |
| Answers are shown as Markdown (bold, lists) | #83 (09.12) |
| Citations `[Title, p.N, URL]` in answers are clickable links to the PDF | #83 (09.12) |
| Only the messages and the sidebar's chat list scroll, not the whole page | #83 (09.12) |
| Fixed the delete chat button | #77 (08.12) |
| Short follow-up questions ("What about postgrads?") are searched together with the previous question, so they find the right MARP passages | #97 (15.12) |

## Verification

**Automated (backend, run in the `backend-tests` container and in CI):**
- Create, list, get, rename and delete chats through the controller (`ChatControllerTest`).
- Messages of a missing chat return `404` (`MessageControllerTest`).
- Messages are returned oldest first, and only the chat's own messages (`MessageRepositoryTest`).
- Deleting a chat also deletes its messages (`ChatRepositoryTest`).
- A question and its answer are saved in a real database (`MessageIntegrationTest`).

**Automated (end-to-end, Playwright, in CI):** creating a chat shows it in the sidebar, asking a question shows an answer, and deleting a chat removes it from the sidebar ([chat.spec.ts](../../frontend/e2e/chat.spec.ts)).

**Manual:**
1. Create a chat and ask two questions.
2. Reload the page. The chat and both answers are still there.
3. Run `docker compose down` and then `docker compose up`. The chat is still there.
4. Rename and delete the chat; check that the sidebar updates.
