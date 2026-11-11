# Product Backlog

**Product goal:** A chat application that answers questions about Lancaster University's MARP.
Answers come only from the MARP PDFs, are cited with title, page and link, and say clearly when no source was found.

The backlog is managed in our GitHub Project (views: Backlog, Priority board, Team items, Roadmap).
This file is a snapshot at the end of Sprint 1 (11.11.2026).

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

## Sprint 2: to do

Ordered by priority. The first group is required for Assessment 2.

### Required for Assessment 2

| Issue | Item | Epic |
|---|---|---|
| _new_ | Answers contain at least 2 citations | Chat & RAG |
| _new_ | At least 5 events, with event flow documentation | EDA |
| _new_ | Unit and integration tests (at least 10–15) | Quality |
| _new_ | GitHub Actions CI pipeline running the tests on push | Quality |
| _new_ | Test catalogue with 10–15 demo questions, ≥ 90 % correct citations | Quality |
| _new_ | Clear "no source found" fallback, including when retrieval fails | Chat & RAG |
| PR #34 | Logs for all services (document service has none yet) | Quality |
| _new_ | Health check for the backend | Operations |

### Tier 2 feature: Multi-model council ([design](../features/multi-model-council.md))

| Issue | Item |
|---|---|
| #28 | Parallel calls to several models in the llm-proxy |
| #28 | Judge prompt and choosing the best answer |
| #28 | `POST /llm/council` endpoint and schemas |
| _new_ | Backend calls the council endpoint |
| _new_ | Tests for the council logic |

### Tier 1 feature: Chat history ([design](../features/chat-history.md))

| Issue | Item |
|---|---|
| #26 | Rename a chat from the sidebar |
| #26 | Sending a message without a chat creates a new chat automatically |
| _new_ | Return `404` instead of `500` for a missing chat |
| _new_ | Don't keep a question without an answer when the LLM call fails |
| _new_ | Limit how many earlier messages are sent to the LLM |
| _new_ | Backend tests for the chat and message endpoints |

### Other ideas (lower priority)

| Issue | Item |
|---|---|
| #28 | Make the document service work with any URL and any PDF |
| #28 | Render Markdown in chat messages |
| #26 | Let users add their own model in the frontend |
| _new_ | Move the OpenRouter key out of the repository |
