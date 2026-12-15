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
| Dockerfiles for orchestrator and frontend, frontend switched from SSR to SPA | Velislav | #2, PR #1 |
| Docker Compose setup | Velislav | #2, PR #1 |
| Orchestrator folder structure and README | Velislav | PR #3 |
| Chat and Message JPA models, temporary H2 database, first endpoint | Velislav | #7, #8, PR #6 |

### Week 2 (22.10 – 28.10): orchestrator, LLM proxy, database

| What | Who | Issue / PR |
|---|---|---|
| LLM proxy (FastAPI → OpenRouter), running in Docker | Theo | #14, PR #11 |
| Message API endpoints | Velislav | #9, PR #16 |
| PostgreSQL in Docker Compose, health checks, orchestrator-tests container | Velislav | #12, PR #13 |
| First chat page files and fullscreen chat interface | AbdelRahman | #10 |
| Message request and response DTOs, LLM proxy DTOs | Theo | #15 |

### Week 3 (29.10 – 04.11): LLM integration

| What | Who | Issue / PR |
|---|---|---|
| LLM proxy client in the orchestrator, LLM proxy Docker image | Theo | #17 |
| Message and chat logic moved from controllers into services | Theo | #18 |

### Week 4 (05.11 – 11.11): RAG pipeline and integration

| What | Who | Issue / PR |
|---|---|---|
| Basic chat interface, frontend URLs and endpoints | AbdelRahman | #10, PR #23 |
| Chat controller endpoints finished | Theo | #19, PR #21, PR #22 |
| Document service (discovery, download, extraction, events) and embedding service | Velislav | PR #27 |
| Retrieval service and retrieval client in the orchestrator | Theo | #25 |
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

## Sprint 2 (12.11.2026 – 15.12.2026)

**Sprint goal:** Finish what Assessment 2 requires, and add the AI Council.
- At least 5 events.
- Automated tests and a CI pipeline.
- A clear answer when nothing is found in MARP.
- Two models answer the same question (Tier 2 feature).

### Week 1 (12.11 – 18.11)

No commits, issues or pull requests.

### Week 2 (19.11 – 25.11): planning

| What | Who | Issue / PR |
|---|---|---|
| First issues for Sprint 2: tests, splitting the embedding service, AI Council, CI | Team | #37 – #42 |

### Week 3 (26.11 – 02.12): splitting the embedding service

| What | Who | Issue / PR |
|---|---|---|
| Embedding service split into chunking, embedding and indexing, with two new events (merged on 03.12) | Velislav | #38, PR #43 |
| Issues for the tests of each service | Team | #44 – #51 |

### Week 4 (03.12 – 09.12): tests, CI and AI Council

| What | Who | Issue / PR |
|---|---|---|
| Document service tests | Velislav | #46, PR #65 |
| Chunking, embedding and indexing service tests | Velislav | #48, #69, #70, PR #64, PR #71, PR #85 |
| Retrieval service tests | Velislav | #47, PR #80 |
| LLM proxy tests | Theo | #45, PR #66 |
| Orchestrator tests | Theo | #50, PR #60 |
| End-to-end tests with Playwright | Theo | #44, #79, PR #81 |
| CI pipeline, orchestrator health check, `.env` from a GitHub secret | Theo | #42, PR #76, PR #82 |
| AI Council, first version: the user picks the better answer | Theo | #40, #74, PR #75, PR #78 |
| Delete chat button fixed | Theo | PR #77 |
| Renaming chats, Markdown, clickable citations, automatic new chat | AbdelRahman | PR #83 |
| OpenRouter key removed from the repository | Velislav | PR #73 |
| Formatting for all code (ruff, Spotless, Prettier) | Velislav | #54, PR #87 |

### Week 5 (10.12 – 15.12): judge model, better answers, documentation

| What | Who | Issue / PR |
|---|---|---|
| `dev` merged into `main` | Theo | PR #88 |
| AI Council: a judge model now picks the better answer (orchestrator, LLM proxy) | Theo | #90, PR #94 |
| AI Council: judge's choice and "Show second response" in the frontend | AbdelRahman | #90, PR #95 |
| Stricter prompt, minimum score, "nothing found" answer, follow-up questions | Velislav | #92, PR #97 |
| Documentation updated for the new services and events | Velislav | #93, PR #96 |
| Documentation updated for Sprint 2 | Theo, Velislav | #93 |
| Coverage badges added, then removed again. Only the CI badge is left | Theo | #52, PR #99, PR #101 |
| Frontend unit tests added to CI | Velislav | #67 |
| `404` for a missing chat, no unanswered questions, shorter history for the LLM | Theo | PR #100 |
| Test catalogue with 15 questions, better search and citations | Velislav | #58, #92, PR #102 |

### Sprint 2 result

All parts of the sprint goal are done:
- There are 5 events, and each step of loading the documents has its own service.
- There are 65 tests. CI runs 64 of them on every pull request (see [testing.md](../testing.md)).
- The test catalogue checks the citations of 15 questions.
- If nothing is found in MARP, the chatbot says so and doesn't call the AI (see [rag.md](../rag.md)).
- The AI Council works: two models answer and a judge picks the better answer.
- Chats can be renamed, and citations open the PDF on the right page.