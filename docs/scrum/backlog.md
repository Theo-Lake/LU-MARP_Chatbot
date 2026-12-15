# Product Backlog

**Product goal:** A chat application that answers questions about Lancaster University's MARP.
Answers come only from the MARP PDFs, are cited with title, page and link, and say clearly when no source was found.

The backlog is managed in our GitHub Project (views: Backlog, Priority board, Team items, Roadmap).
This file was written as a snapshot at the end of Sprint 1 (11.11.2026).
The **Status** columns in the Sprint 2 section were added at the end of Sprint 2 (15.12.2026), from the merged pull requests.

## Sprint 1: done

| Issue | Item | Epic |
|---|---|---|
| #2 | Deployment of frontend and backend (Docker, Docker Compose) | Operations |
| #7 | Temporary H2 database + Chat/Message JPA models | Chat & RAG |
| #8 | POST mapping + DTOs | Chat & RAG |
| #9 | Message API | Chat & RAG |
| #5 | PostgreSQL + Hibernate setup | Chat & RAG |
| #12 | PostgreSQL in Docker Compose with health check and backend-tests container | Operations |
| #14 | LLM proxy | Chat & RAG |
| #15 | Message request and response DTOs | Chat & RAG |
| #17 | LLM and backend integration | Chat & RAG |
| #18 | Move message and chat logic from controllers into services | Chat & RAG |
| #19 | Finish chat controller endpoints (GET, PUT, DELETE) | Chat & RAG |
| #10 | Initial frontend chat page | UX |
| #24 | Frontend logic (models and services for the backend API) | UX |
| #25 | Retrieval service (`/search`) and backend integration | Retrieval |

Also done in Sprint 1, but without a GitHub issue (tracked through pull requests only):

| PR | Item | Epic |
|---|---|---|
| #27 | Document service: discover, download and extract MARP PDFs; `DocumentDiscovered`, `DocumentExtracted` events | Ingestion, Extraction |
| #27 | Embedding service: chunking and embeddings | Index |
| #29 | Store chunk vectors in Qdrant | Index |
| #32 | Ingestion fix and citations with URL in the prompt | Ingestion, Chat & RAG |
| #33 | `ChunksIndexed` event | Index |

## Sprint 2

Ordered by priority. The first group is required for Assessment 2.

✅ done · ⚠️ partly done · ❌ not done (moved to the next sprint)

### Required for Assessment 2

| Issue | Item | Epic | Status |
|---|---|---|---|
| _new_ | Answers contain at least 2 citations | Chat & RAG | ⚠️ The system prompt requires a citation for every fact (PR #97, 15.12). Not measured yet, see the test catalogue below |
| _new_ | At least 5 events, with event flow documentation | EDA | ✅ 5 events after the chunking and indexing services were split out (PR #43, 03.12). Documented in [events.md](../events.md) |
| _new_ | Unit and integration tests (at least 10–15) | Quality | ✅ About 40 tests across the backend, the six Python services and the frontend (PRs #60, #64, #65, #66, #71, #80, #81, #85; 06.12–09.12) |
| _new_ | GitHub Actions CI pipeline running the tests on push | Quality | ✅ PR #76 (09.12); `.env` from a GitHub secret in PR #82 (09.12); formatting checks in PR #87 (09.12) |
| _new_ | Test catalogue with 10–15 demo questions, ≥ 90 % correct citations | Quality | ❌ Not done |
| _new_ | Clear "no source found" fallback, including when retrieval fails | Chat & RAG | ✅ PR #97 (15.12): if no passage scores at least 0.25, or retrieval fails, a fixed answer is given and the LLM is not called |
| PR #34 | Logs for all services (document service has none yet) | Quality | ✅ PR #34 merged on 11.11 |
| _new_ | Health check for the backend | Operations | ✅ `/actuator/health`, used by Docker Compose (PR #76, 09.12) |

### Tier 2 feature: AI Council ([design](../features/multi-model-council.md))

| Issue | Item | Status |
|---|---|---|
| #28 | Parallel calls to several models in the llm-proxy | ✅ PR #75 (07.12) |
| #28 | Judge prompt and choosing the best answer | ✅ PR #94 (13.12). First version (PR #75, 07.12) let the user pick the answer instead |
| #28 | `POST /llm/council` endpoint and schemas | ✅ PR #75 (07.12) |
| _new_ | Backend calls the council endpoint | ✅ PR #75 (07.12); saves both answers with `judgesChoice` since PR #94 (13.12) |
| _new_ | Council UI in the frontend | ✅ PR #78 (08.12); judge's choice with a "Show second response" dropdown in PR #95 (14.12) |
| _new_ | Tests for the council logic | ⚠️ Only the backend controller is tested (`MessageControllerTest`). The judge in the llm-proxy has no test |

### Tier 1 feature: Chat history ([design](../features/chat-history.md))

| Issue | Item | Status |
|---|---|---|
| #26 | Rename a chat from the sidebar | ✅ PR #78 (08.12) and PR #83 (09.12) |
| #26 | Sending a message without a chat creates a new chat automatically | ✅ PR #83 (09.12) |
| _new_ | Return `404` instead of `500` for a missing chat | ✅ branch `fix/further-needed-fixes` (15.12) |
| _new_ | Don't keep a question without an answer when the LLM call fails | ✅ branch `fix/further-needed-fixes` (15.12) |
| _new_ | Limit how many earlier messages are sent to the LLM | ✅ The latest 10 messages, branch `fix/further-needed-fixes` (15.12) |
| _new_ | Backend tests for the chat and message endpoints | ✅ PR #60 (09.12) |

### Other ideas (lower priority)

| Issue | Item | Status |
|---|---|---|
| #28 | Make the document service work with any URL and any PDF | ⚠️ The MARP page URL can be set with `MARP_URL` (PR #73, 09.12). Other sites are not tested |
| #28 | Render Markdown in chat messages | ✅ PR #83 (09.12), with clickable citations |
| #26 | Let users add their own model in the frontend | ❌ |
| _new_ | Move the OpenRouter key out of the repository | ✅ `.env` is no longer tracked (PR #73, 09.12) |

### Added during Sprint 2

| Item | Epic | Status |
|---|---|---|
| Split the embedding service into chunking, embedding and indexing services | Index, EDA | ✅ PR #43 (03.12) |
| Linting and formatting for all code (ruff, Spotless, Prettier) | Quality | ✅ PR #87 (09.12) |
| Switch to small paid models, which are rarely rate-limited | Chat & RAG | ✅ PR #94 (13.12) |
| Stricter system prompt, minimum retrieval score, follow-up questions | Chat & RAG | ✅ PR #97 (15.12) |
| Automatic chat titles | UX | ✅ PR #83 (09.12) |
