# Architecture

The system has six services of our own plus three pieces of infrastructure (PostgreSQL, RabbitMQ, Qdrant).
They all run as separate containers on one Docker network (`chatbot-network`) and reach each other by container name.
No service imports another service's code; they only communicate over HTTP or RabbitMQ.

## Communication

```mermaid
flowchart LR
    FE[frontend :4200]
    BE[backend :8080]
    RS[retrieval-service :8003]
    ES[embedding-service :8002]
    DS[document-service :8001]
    LP[llm-proxy :8000]
    DB[(PostgreSQL :5432)]
    Q[(Qdrant :6333)]
    MQ{{RabbitMQ :5672}}
    OR[(OpenRouter)]
    MARP[(MARP website)]

    FE -->|HTTP| BE
    BE -->|HTTP| RS
    BE -->|HTTP| LP
    RS -->|HTTP| ES
    BE -->|JDBC| DB
    RS -->|HTTP| Q
    ES -->|HTTP| Q
    LP -->|HTTPS| OR
    DS -->|HTTPS| MARP
    DS -.->|AMQP events| MQ
    MQ -.->|AMQP events| ES
    ES -.->|AMQP events| MQ
```

Solid lines are synchronous calls. Dotted lines are asynchronous events.

| From | To | How | What for |
|---|---|---|---|
| frontend | backend | HTTP | All chat actions |
| backend | retrieval-service | HTTP `POST /search` | Get the 5 closest chunks for a question |
| backend | llm-proxy | HTTP `POST /llm/generate` | Get the answer |
| retrieval-service | embedding-service | HTTP `POST /embeddings/query` | Turn the question into a vector |
| retrieval-service | Qdrant | HTTP (qdrant-client) | Vector search |
| backend | PostgreSQL | JDBC (Spring Data JPA) | Save chats and messages |
| document-service | embedding-service | RabbitMQ `document.extracted` | Hand over extracted documents |
| document-service, embedding-service | RabbitMQ | `document.discovered`, `chunks.indexed` | Progress events, not consumed yet |
| embedding-service | Qdrant | HTTP (qdrant-client) | Store chunk vectors |
| llm-proxy | OpenRouter | HTTPS | LLM call |

Answering a question is synchronous because the user is waiting for the reply.
Loading documents is event-based because it is a long background job and nobody is waiting on it.
Events are described in [events.md](events.md), endpoints in [api.md](api.md).

## Answering a question

```mermaid
sequenceDiagram
    participant FE as frontend
    participant BE as backend
    participant DB as PostgreSQL
    participant RS as retrieval-service
    participant ES as embedding-service
    participant Q as Qdrant
    participant LP as llm-proxy
    participant OR as OpenRouter

    FE->>BE: POST /api/chats/{id}/messages
    BE->>DB: save question
    BE->>RS: POST /search (k=5)
    RS->>ES: POST /embeddings/query
    ES-->>RS: vector
    RS->>Q: nearest chunks
    Q-->>RS: chunks + metadata
    RS-->>BE: results
    BE->>BE: build prompt with [Title, p.N, URL] labels
    BE->>LP: POST /llm/generate
    LP->>OR: chat completion
    OR-->>LP: answer
    LP-->>BE: answer
    BE->>DB: save answer
    BE-->>FE: question + answer
```

## Where data lives

| Store | Contents | Written by |
|---|---|---|
| PostgreSQL (`chats`, `messages` tables) | Chat history | backend |
| Qdrant (`marp_chunks` collection) | Chunk text, vector (384, cosine) and metadata: title, url, published, page_number, chunk_index | embedding-service |
| RabbitMQ queues | Events waiting to be read | document-service, embedding-service |

PostgreSQL and Qdrant use Docker volumes, so their data survives `docker compose down`.
The PDFs themselves aren't stored; they are downloaded and processed in memory.

## Main design decisions

- **One LLM proxy.** Only the llm-proxy has the OpenRouter key. The backend never deals with OpenRouter directly.
- **Chunks never cross a page.** Each chunk is 150 words with a 30-word overlap, cut within one page. That way every chunk has exactly one page number to cite.
- **Same model for chunks and questions.** The retrieval service doesn't load the model. It asks the embedding service, so both sides always use the same model.
- **Model inside the image.** The embedding model is downloaded when the image is built, so the container starts without internet access to Hugging Face.
- **Repeatable indexing.** Chunk point IDs are derived from the PDF name, page and chunk number. Re-running ingestion overwrites the same points instead of adding duplicates.
- **Start-up order.** Compose waits for health checks:
  - The backend waits for the database, the retrieval service and the llm-proxy.
  - The retrieval service waits for the embedding service.
  - The document and embedding services wait for RabbitMQ.
