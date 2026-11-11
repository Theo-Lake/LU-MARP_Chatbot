# Sprint Log

## Team

| Name | GitHub |
|---|---|
| Theo Scarton Lago | Theo-Lake |
| Velislav Karabelyov | velislav-gk |
| Abdel Rahman Moustafa | AbdelRahmanM-107 |

## Sprint 1 (15.10.2026 – 11.11.2026)

**Sprint goal:** A working core RAG pipeline that starts with `docker compose up`.
- MARP PDFs are ingested and indexed.
- `/search` returns top-k snippets.
- `/chat` answers with at least one citation.
- At least 3 events.

**Workflow:**
- Each item is a GitHub issue on the project board.
- Work happens on a `feature/...` branch and is merged into `dev` through a pull request.

### Week 1 (15.10 – 21.10): setup

| What | Who | Issue / PR |
|---|---|---|
| Repository, Spring Boot and Angular projects | Theo | – |
| Dockerfiles for backend and frontend, frontend switched from SSR to SPA | Velislav | #2, PR #1 |
| Docker Compose setup | Velislav | #2, PR #1 |
| Backend folder structure and README | Velislav | PR #3 |
| Chat and Message JPA models, temporary H2 database, first endpoint | Velislav | #7, #8, PR #6 |

### Week 2 (22.10 – 28.10): backend, LLM proxy, database

| What | Who | Issue / PR |
|---|---|---|
| LLM proxy (FastAPI → OpenRouter), running in Docker | Theo | #14, PR #11 |
| Message API endpoints | Velislav | #9, PR #16 |
| PostgreSQL in Docker Compose, health checks, backend-tests container | Velislav | #12, PR #13 |
| First chat page files and fullscreen chat interface | AbdelRahman | #10 |
| Message request and response DTOs, LLM proxy DTOs | Theo | #15 |

### Week 3 (29.10 – 04.11): LLM integration

| What | Who | Issue / PR |
|---|---|---|
| LLM proxy client in the backend, LLM proxy Docker image | Theo | #17 |
| Message and chat logic moved from controllers into services | Theo | #18 |

### Week 4 (05.11 – 11.11): RAG pipeline and integration

| What | Who | Issue / PR |
|---|---|---|
| Basic chat interface, frontend URLs and endpoints | AbdelRahman | #10, PR #23 |
| Chat controller endpoints finished | Theo | #19, PR #21, PR #22 |
| Document service (discovery, download, extraction, events) and embedding service | Velislav | PR #27 |
| Retrieval service and retrieval client in the backend | Theo | #25 |
| Frontend models and logic | Theo | #24, PR #30 |
| Chunk vectors stored in Qdrant | Velislav | PR #29 |
| Citations with URL in the prompt, ingestion fix | Theo | PR #32 |
| `ChunksIndexed` event | Velislav | PR #33 |
| Logs for the services | Theo | PR #34 (open) |

### Sprint 1 result

All parts of the sprint goal work in the running system:
- The 18 MARP PDFs are discovered, extracted and indexed into Qdrant (1,148 chunks).
- `POST /search` returns the top-k chunks with title, page and URL.
- The chat answers with citations in the form `[Title, p.N, URL]`.
- Three events are implemented: `DocumentDiscovered`, `DocumentExtracted` and `ChunksIndexed`.
- Chats and messages are saved in PostgreSQL.

**Not finished, moved to Sprint 2:**
- #26 (further frontend features) and #28 (additional features).
- Logs for the document service (PR #34 is open).

See the [backlog](backlog.md) for the Sprint 2 items.
