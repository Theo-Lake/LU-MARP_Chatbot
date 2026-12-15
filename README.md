# MARP-Guide

[![CI](https://github.com/Theo-Lake/LU-MARP_Chatbot/actions/workflows/CI.yml/badge.svg)](https://github.com/Theo-Lake/LU-MARP_Chatbot/actions/workflows/CI.yml)
[![codecov](https://codecov.io/gh/OWNER/REPO/branch/main/graph/badge.svg)](https://codecov.io/gh/OWNER/REPO)

A chatbot that answers questions about Lancaster University's
[Manual of Academic Regulations and Procedures (MARP)](https://www.lancaster.ac.uk/academic-standards-and-quality/regulations-and-policies/manual-of-academic-regulations-and-procedures/).

We download the MARP PDFs, split them into small chunks, and store them in a vector database.
When you ask a question, the most relevant chunks are found and passed to an LLM through OpenRouter.
The LLM is told to answer only from those chunks and to cite each one as `[Title, p.N, URL]`.

The project is split into several small services that talk to each other over HTTP and RabbitMQ.

## Running it

You need Docker (with Docker Compose) and an OpenRouter API key.

The services read the key from a `.env` file in the project root.
If you don't have one yet, copy the template and put your key in it:

```bash
cp .env.example .env
```

```
OPENROUTER_API_KEY=your-key-here
```

Then start everything from the project root:

```bash
docker compose up --build
```

The first build is slow because the embedding service downloads PyTorch and the embedding model.
Once it's up, open http://localhost:4200.

On start-up the MARP PDFs are fetched and indexed automatically, which takes a few minutes.
You can follow the progress with:

```bash
docker compose logs -f document-service chunking-service embedding-service indexing-service
```

To stop everything:

```bash
docker compose down       # keeps the chat history and the indexed chunks
docker compose down -v    # also deletes the database and Qdrant volumes
```

### Ports

| What | Where |
|---|---|
| Chat UI | http://localhost:4200 |
| Backend API | http://localhost:8080 |
| LLM proxy | http://localhost:8000 |
| Document service | http://localhost:8001 |
| Embedding service | http://localhost:8002 |
| Retrieval service | http://localhost:8003 |
| Chunking service | http://localhost:8004 |
| Indexing service | http://localhost:8005 |
| RabbitMQ management UI | http://localhost:15672 (login `guest` / `guest`) |
| Qdrant dashboard | http://localhost:6333/dashboard |

Each Python service has a `GET /health` endpoint and an interactive API page at `/docs`.

## Architecture

```mermaid
flowchart LR
    user([User])
    FE[Frontend<br/>Angular]
    BE[Backend<br/>Spring Boot]
    DB[(PostgreSQL)]
    RS[Retrieval service]
    DS[Document service]
    CS[Chunking service]
    ES[Embedding service]
    IS[Indexing service]
    Q[(Qdrant)]
    MQ{{RabbitMQ}}
    LP[LLM proxy]
    OR[(OpenRouter)]
    MARP[(MARP website)]

    user --> FE
    FE -- HTTP --> BE
    BE --> DB
    BE -- "POST /search" --> RS
    BE -- "POST /llm/generate<br/>POST /llm/council" --> LP
    LP --> OR
    RS -- "POST /embeddings/query" --> ES
    RS --> Q
    DS --> MARP
    DS -- "document.discovered<br/>document.extracted" --> MQ
    MQ -- "document.extracted" --> CS
    CS -- "document.chunked" --> MQ
    MQ -- "document.chunked" --> ES
    ES -- "chunks.embedded" --> MQ
    MQ -- "chunks.embedded" --> IS
    IS --> Q
    IS -- "chunks.indexed" --> MQ
```

| Service | What it does |
|---|---|
| frontend | Chat UI, list of past chats, model picker, AI Council |
| backend | The API the frontend uses. Stores chats, gets matching chunks, builds the prompt, calls the LLM proxy |
| document-service | Finds and downloads the MARP PDFs, extracts the text page by page |
| chunking-service | Splits the extracted text into overlapping chunks |
| embedding-service | Turns chunks and questions into vectors |
| indexing-service | Saves the chunks and their vectors in Qdrant |
| retrieval-service | Returns the chunks closest to a question |
| llm-proxy | Sends prompts to OpenRouter, and runs the AI Council and its judge. The only service that holds the API key |

Chunking, embedding and indexing were one service in Sprint 1. They were split into three in Sprint 2 (PR #43, 03.12),
so each one can be changed, tested and restarted on its own. See [architecture.md](docs/architecture.md) and [events.md](docs/events.md).

## Tech stack

| Part | Technology | Used for |
|---|---|---|
| Frontend | Angular 21, TypeScript, Nginx | The chat UI. Nginx serves the built app inside the container. |
| Backend | Java 21, Spring Boot 4, Spring Data JPA, Maven | The main REST API, saving chats, building the RAG prompt |
| Database | PostgreSQL 17 | Storing chats and messages |
| Python services | Python (3.13 for document, chunking, embedding and indexing, 3.11 for retrieval and LLM proxy), FastAPI, Uvicorn | The six Python services |
| HTTP clients | httpx (Python), Spring `RestClient` (Java) | Calls between services and to the MARP site and OpenRouter |
| PDF processing | BeautifulSoup4, pypdf | Finding the PDF links on the MARP page, extracting text page by page |
| Embeddings | sentence-transformers with `all-MiniLM-L6-v2` (384 dimensions), CPU-only PyTorch | Turning chunks and questions into vectors |
| Vector database | Qdrant (cosine similarity) | Storing chunk vectors and finding the closest ones |
| Messaging | RabbitMQ 4, `aio-pika` | Events between the document, chunking, embedding and indexing services |
| LLM | Small, cheap OpenRouter models (paid, not `:free`, so rarely rate-limited): `meta-llama/llama-3.1-8b-instruct`, `google/gemma-3-12b-it`, `cohere/command-r7b-12-2024` | Generating the answers. The user picks one, or two for the AI Council |
| Council judge | OpenRouter model `mistralai/mistral-nemo`, set in `llm-proxy/app/config.py` | Picking the better of the two AI Council answers. It is not one of the answering models, so it never judges its own answer |
| Testing | pytest, JUnit 5 with Mockito and H2, Playwright | Python service tests, backend unit and integration tests, end-to-end tests in the browser |
| Code style | ruff (Python), Spotless with google-java-format (Java), Prettier (frontend) | Linting and formatting, checked in CI |
| CI | GitHub Actions | Lint, tests, build and end-to-end tests on every pull request and push to `main` and `dev` |
| Deployment | Docker, Docker Compose | Building and running all services together |

## Documentation

- [Architecture](docs/architecture.md): how the services communicate, request flow, data stores, design decisions
- [API](docs/api.md): every REST endpoint with request and response examples
- [Events](docs/events.md): event schemas, example payloads and the event flow
- [Chat history (Tier 1 feature)](docs/features/chat-history.md): design, and what was done in Sprint 2
- [AI Council (Tier 2 feature)](docs/features/multi-model-council.md): two models and a judge model
- [Backlog](docs/scrum/backlog.md), [sprint log](docs/scrum/sprint-log.md) and [retrospective](docs/scrum/retrospective.md)

## Tests

The backend tests run automatically in the `backend-tests` container on `docker compose up`.
The backend only starts if they pass. To run them yourself:

```bash
cd backend && ./mvnw test
```

Each Python service has its own tests in its `tests/` folder. Run them from the service's folder, the same way CI does:

```bash
cd chunking-service
pip install -r requirements.txt pytest
python -m pytest
```

This works for `document-service`, `chunking-service`, `embedding-service`, `indexing-service`, `retrieval-service` and `llm-proxy`.
The document and embedding service images also contain their tests, so `docker compose exec document-service pytest` works too.

The end-to-end tests use Playwright and need the whole stack running (`docker compose up`):

```bash
cd frontend && npx playwright test
```

GitHub Actions ([CI.yml](.github/workflows/CI.yml)) runs all of these on every pull request, plus the formatting checks:
`ruff check .` and `ruff format --check .` (Python), `./mvnw spotless:check` (Java) and `npm run format:check` (frontend).

## Project layout

```text
frontend/            Angular chat UI (Playwright tests in frontend/e2e/)
backend/             Spring Boot API
document-service/    finds, downloads and extracts the MARP PDFs
chunking-service/    splits the text into chunks
embedding-service/   turns chunks and questions into vectors
indexing-service/    saves chunks and vectors in Qdrant
retrieval-service/   /search endpoint
llm-proxy/           OpenRouter gateway, AI Council and judge
docs/                architecture, API, events, features and scrum documents
.github/workflows/   CI pipeline
docker-compose.yml
pyproject.toml       ruff settings for all Python services
.env.example
```
