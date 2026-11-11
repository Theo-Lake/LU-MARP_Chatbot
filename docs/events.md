# Events

Loading the MARP documents is event-driven: the document service and the embedding service never call each other, they only exchange messages through RabbitMQ.
Answering a question doesn't use events yet; that's plain HTTP (see [api.md](api.md)).

| Event | Queue | Sent by | Read by |
|---|---|---|---|
| `DocumentDiscovered` | `document.discovered` | document-service | nothing yet |
| `DocumentExtracted` | `document.extracted` | document-service | embedding-service |
| `ChunksIndexed` | `chunks.indexed` | embedding-service | nothing yet |

## Flow

```mermaid
sequenceDiagram
    participant DS as document-service
    participant MARP as MARP website
    participant MQ as RabbitMQ
    participant ES as embedding-service
    participant Q as Qdrant

    DS->>MARP: GET MARP page
    loop each PDF link
        DS->>MQ: DocumentDiscovered
    end
    DS->>MARP: download PDFs
    loop each extracted PDF
        DS->>MQ: DocumentExtracted
    end
    MQ->>ES: DocumentExtracted
    ES->>ES: chunk + embed
    ES->>Q: upsert chunks
    ES->>MQ: ChunksIndexed
```

1. The document service runs an ingestion when it starts (or on `POST /documents/ingest`).
2. It finds every `.pdf` link on the MARP page and sends a `DocumentDiscovered` for each one, before downloading anything.
3. It downloads the PDFs, extracts each page with pypdf and sends one `DocumentExtracted` per PDF. Failed downloads get no event; they only appear in the `failed` list of the `/documents/ingest` response.
4. The embedding service reads `document.extracted` one message at a time (`prefetch_count=1`).
   - It splits each page into 150-word chunks with a 30-word overlap. Chunks never cross a page, so every chunk has one page number to cite.
   - Each chunk keeps `title`, `url`, `published`, `page_number` and `chunk_index`.
   - It embeds the chunks, upserts them into the `marp_chunks` collection in Qdrant, and sends `ChunksIndexed`.

Ingestion runs again on every start-up, but that doesn't duplicate anything: each chunk's Qdrant ID is generated from its chunk ID (PDF name, page, chunk number), so the same points are overwritten.

If indexing a message fails, the error is logged and the message is dropped (not requeued, no dead-letter queue yet). The document is picked up again on the next ingestion.

## Message format

- The body is the event itself as JSON. There's no envelope (no event ID, timestamp or type); the queue name says what it is.
- Messages go to RabbitMQ's default exchange with the queue name as routing key.
- Queues are `durable` and messages `persistent`, so they survive a RabbitMQ restart.
- The schemas are Pydantic models in [document-service/app/models.py](../document-service/app/models.py) and [embedding-service/app/schemas.py](../embedding-service/app/schemas.py).

The examples are real messages from our system for the 37-page *Collaborative Teaching Partnerships* PDF. Long text is shortened, and `…/marp/` stands for
`https://www.lancaster.ac.uk/media/lancaster-university/content-assets/documents/student-based-services/asq/marp/`.

## DocumentDiscovered

Sent by [document-service/app/main.py](../document-service/app/main.py) once per PDF link found.

| Field | Type | Description |
|---|---|---|
| `title` | string | Link text on the MARP page |
| `url` | string | Absolute URL of the PDF |

```json
{ "title": "Collaborative Teaching Partnerships", "url": "…/marp/CTP.pdf" }
```

## DocumentExtracted

Sent by [document-service/app/main.py](../document-service/app/main.py) once per extracted PDF. Read by [embedding-service/app/indexer.py](../embedding-service/app/indexer.py).

| Field | Type | Description |
|---|---|---|
| `document.title` | string | Link text on the MARP page |
| `document.url` | string | Absolute URL of the PDF |
| `document.published` | string or `null` | Modification date from the PDF metadata (ISO 8601), `null` if missing |
| `document.pages[].page_number` | integer | Starts at 1 |
| `document.pages[].text` | string | Text pypdf extracted from that page |

```json
{
  "document": {
    "title": "Collaborative Teaching Partnerships",
    "url": "…/marp/CTP.pdf",
    "published": "2026-09-07T08:17:32+01:00",
    "pages": [
      { "page_number": 1, "text": " \n \n \n \n \n  \n  \nAcademic Quality, Standards and Conduct \nStudent and Education Services \nMARP 2026-27 \nMANUAL OF ACADEMIC REGULATIONS \nAND PROCEDURES 2026-27 \nCOLLABORATIVE TEACHING PROVISION \n(APPLICABLE FROM OCTOBER 2026) " },
      { "page_number": 2, "text": "MARP 2026-27 \nCollaborative Teaching Provision \nVersion 1.0   1 \nCONTENTS \nCP 1 DEFINITIONS ..." }
    ]
  }
}
```

(Pages 3–37 left out.)

## ChunksIndexed

Sent by [embedding-service/app/indexer.py](../embedding-service/app/indexer.py) after all chunks of one document are in Qdrant.

| Field | Type | Description |
|---|---|---|
| `title` | string | Document title |
| `url` | string | Document URL |
| `chunk_count` | integer | Chunks saved for this document |
| `collection` | string | Qdrant collection used |

```json
{ "title": "Collaborative Teaching Partnerships", "url": "…/marp/CTP.pdf", "chunk_count": 116, "collection": "marp_chunks" }
```

## Seeing the events

Open the RabbitMQ UI at http://localhost:15672 (`guest` / `guest`), go to **Queues**, pick one and use **Get messages**. Or from the terminal:

```bash
docker compose exec rabbitmq rabbitmqctl list_queues name messages
```

After one ingestion of the 18 MARP PDFs we got:

```text
document.discovered   18
document.extracted    0
chunks.indexed        18
```

`document.extracted` is empty because the embedding service has already consumed it. The other two fill up because nothing reads them yet.
