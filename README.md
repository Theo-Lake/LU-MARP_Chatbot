# MARP-Guide

[![CI](https://github.com/Theo-Lake/LU-MARP_Chatbot/actions/workflows/CI.yml/badge.svg)](https://github.com/Theo-Lake/LU-MARP_Chatbot/actions/workflows/CI.yml)
![Backend coverage](.github/badges/backend-coverage.svg)
![Python coverage](.github/badges/python-coverage.svg)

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
docker compose logs -f document-service embedding-service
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
    ES[Embedding service]
    DS[Document service]
    Q[(Qdrant)]
    MQ{{RabbitMQ}}
    LP[LLM proxy]
    OR[(OpenRouter)]
    MARP[(MARP website)]

    user --> FE
    FE -- HTTP --> BE
    BE --> DB
    BE -- "POST /search" --> RS
    BE -- "POST /llm/generate" --> LP
    LP --> OR
    RS -- "POST /embeddings/query" --> ES
    RS --> Q
    DS --> MARP
    DS -- "document.discovered<br/>document.extracted" --> MQ
    MQ -- "document.extracted" --> ES
    ES --> Q
    ES -- "chunks.indexed" --> MQ
```

| Service | What it does |
|---|---|
| frontend | Chat UI, list of past chats, model picker |
| backend | The API the frontend uses. Stores chats, gets matching chunks, builds the prompt, calls the LLM proxy |
| document-service | Finds and downloads the MARP PDFs, extracts the text page by page |
| embedding-service | Chunks the text, creates embeddings, saves them in Qdrant |
| retrieval-service | Returns the chunks closest to a question |
| llm-proxy | Sends prompts to OpenRouter. The only service that holds the API key |

## Tech stack

| Part | Technology | Used for |
|---|---|---|
| Frontend | Angular 21, TypeScript, Nginx | The chat UI. Nginx serves the built app inside the container. |
| Backend | Java 21, Spring Boot 4, Spring Data JPA, Maven | The main REST API, saving chats, building the RAG prompt |
| Database | PostgreSQL 17 | Storing chats and messages |
| Python services | Python (3.13 for document and embedding, 3.11 for retrieval and LLM proxy), FastAPI, Uvicorn | The document, embedding, retrieval and LLM proxy services |
| HTTP clients | httpx (Python), Spring `RestClient` (Java) | Calls between services and to the MARP site and OpenRouter |
| PDF processing | BeautifulSoup4, pypdf | Finding the PDF links on the MARP page, extracting text page by page |
| Embeddings | sentence-transformers with `all-MiniLM-L6-v2` (384 dimensions), CPU-only PyTorch | Turning chunks and questions into vectors |
| Vector database | Qdrant (cosine similarity) | Storing chunk vectors and finding the closest ones |
| Messaging | RabbitMQ 4, `aio-pika` | Events between the document and embedding services |
| LLM | Small, cheap OpenRouter models (paid, not `:free`, so rarely rate-limited): `meta-llama/llama-3.1-8b-instruct`, `google/gemma-3-12b-it`, `cohere/command-r7b-12-2024` | Generating the answers. The user picks one, or two for the AI Council |
| Council judge | OpenRouter model `mistralai/mistral-nemo`, set in `llm-proxy/app/config.py` | Picking the better of the two AI Council answers. It is not one of the answering models, so it never judges its own answer |
| Testing | pytest, JUnit | Python service tests, backend tests |
| Deployment | Docker, Docker Compose | Building and running all services together |

## Documentation

- [Architecture](docs/architecture.md): how the services communicate, request flow, data stores, design decisions
- [API](docs/api.md): every REST endpoint with request and response examples
- [Events](docs/events.md): event schemas, example payloads and the event flow
- [Chat history (Tier 1 feature)](docs/features/chat-history.md): design and Sprint 2 plan
- [Multi-model council (Tier 2 feature)](docs/features/multi-model-council.md): design and Sprint 2 plan
- [Backlog](docs/scrum/backlog.md), [sprint log](docs/scrum/sprint-log.md) and [retrospective](docs/scrum/retrospective.md)

## Tests

```bash
docker compose exec document-service pytest
docker compose exec embedding-service pytest
```

The backend tests run automatically in the `backend-tests` container on `docker compose up`.
The backend only starts if they pass.

## Project layout

```text
frontend/            Angular chat UI
backend/             Spring Boot API
document-service/    finds, downloads and extracts the MARP PDFs
embedding-service/   chunking, embeddings and indexing into Qdrant
retrieval-service/   /search endpoint
llm-proxy/           OpenRouter gateway
docker-compose.yml
.env.example
```
