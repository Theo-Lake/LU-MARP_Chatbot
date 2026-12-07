# API

All services use JSON over HTTP. The frontend talks to the backend, and to the document-service to add documents; the other APIs are called between services inside the Docker network.
Nothing needs authentication, and the backend and document-service only accept CORS requests from `http://localhost:4200`.
The Python services also have an interactive API page at `/docs` (e.g. http://localhost:8003/docs).

| Service | Inside Docker | From your machine | Called by |
|---|---|---|---|
| backend | `http://backend:8080` | http://localhost:8080 | frontend |
| retrieval-service | `http://retrieval-service:8003` | http://localhost:8003 | backend |
| llm-proxy | `http://llmproxy:8000` | http://localhost:8000 | backend |
| embedding-service | `http://embedding-service:8002` | http://localhost:8002 | retrieval-service |
| document-service | `http://document-service:8001` | http://localhost:8001 | frontend (adding documents); also runs on start-up |

The examples are real responses from our system. Long texts and vectors are shortened, and `…/marp/` stands for
`https://www.lancaster.ac.uk/media/lancaster-university/content-assets/documents/student-based-services/asq/marp/`.

## Backend (port 8080)

| Endpoint | Body | Success | Errors |
|---|---|---|---|
| `GET /api/chats` | – | `200`, list of chats | – |
| `POST /api/chats` | `{"title": "..."}` | `201`, the new chat | – |
| `GET /api/chats/{id}` | – | `200`, the chat (without messages) | `500` if missing* |
| `PUT /api/chats/{id}` | `{"title": "..."}` | `200`, the renamed chat | `500` if missing* |
| `DELETE /api/chats/{id}` | – | `204`, chat and its messages deleted | `500` if missing* |
| `POST /api/chats/{id}/title` | `{"model": "..."}` | `200`, the chat with an AI-written title | `404` if missing, `502` if the LLM fails |
| `GET /api/chats/{chatId}/messages` | – | `200`, messages oldest first | `404` if missing |
| `POST /api/chats/{chatId}/messages` | `{"content", "model"}` | `201`, question + answer | `404` if missing, `500` if the LLM fails |

\* This should be `404`, but [ChatService.java](../backend/src/main/java/com/example/backend/service/ChatService.java) throws a plain `RuntimeException`.

A chat is `{"id": 11, "title": "Chat"}`. A message looks like this:

| Field | Description |
|---|---|
| `id` | Message ID |
| `content` | Question or answer text |
| `role` | `user` or `assistant` |
| `model` | OpenRouter model ID chosen for this message |
| `createdAt` | Local time it was saved, no time zone |

### Asking a question: `POST /api/chats/{chatId}/messages`

This is the main RAG endpoint.

```json
{ "content": "How long do I have to appeal after my exam?", "model": "nvidia/nemotron-3.5-super-vl:free" }
```

The backend ([MessageService.java](../backend/src/main/java/com/example/backend/service/MessageService.java)):

1. saves the question as a `user` message,
2. asks the retrieval service for the 5 closest chunks (`POST /search`, `k = 5`),
3. if any come back, adds a system prompt with each chunk labelled `[Title, p.N, URL]`, telling the model to answer only from them, cite them, and say so if the answer isn't there,
4. sends that prompt plus all earlier messages of the chat to the LLM proxy,
5. saves the answer as an `assistant` message and returns both.

```json
[
  { "id": 51, "role": "user", "model": "nvidia/nemotron-3.5-super-vl:free", "createdAt": "2026-11-11T08:14:58.451857",
    "content": "How long do I have to appeal after my exam?" },
  { "id": 52, "role": "assistant", "model": "nvidia/nemotron-3.5-super-vl:free", "createdAt": "2026-11-11T08:15:02.679663",
    "content": "You normally have **15 calendar days** from the formal publication of your results to appeal. MBChB students must declare their intention to appeal within **10 calendar days**.[Academic Appeals, p.3, …/marp/Academic-Appeals.pdf]" }
]
```

Things to know:
- The model ID isn't checked; any ID is passed to OpenRouter.
- The request class also has a `role` field, but it's ignored; questions are always saved as `user`.
- If retrieval fails, step 3 is skipped and the LLM gets the question without MARP context.
- If the LLM fails, the question is already saved, so the chat keeps a question with no answer.

`GET /api/chats/{chatId}/messages` returns the same message objects for the whole chat.

## Retrieval service (port 8003)

### `POST /search`

Turns the query into a vector (via the embedding service) and returns the closest chunks from the `marp_chunks` collection in Qdrant, best first.

If the query names a document by its title (whole words, ignoring case, `_`, `-` and punctuation, e.g. "the 8 frontend file"), the closest chunks **from that document** come first, and the rest are filled from all documents.
A document's name is usually not in its text, so searching by meaning alone would miss it. Titles are read from Qdrant and cached for 60 seconds ([titles.py](../retrieval-service/app/titles.py)).

| Request field | Rules |
|---|---|
| `query` | string, at least 1 character |
| `k` | integer 1–20, default 5 |

```json
{ "query": "How long do I have to appeal my exam result?", "k": 2 }
```

```json
{
  "results": [
    { "title": "Academic Appeals", "url": "…/marp/Academic-Appeals.pdf", "page_number": 3,
      "score": 0.67017365, "published": "2026-09-07T08:05:07+01:00",
      "text": "1.5 and AA 1.6 must appeal within 15 calendar days of the formal publication of results ..." },
    { "title": "Academic Appeals", "url": "…/marp/Academic-Appeals.pdf", "page_number": 3,
      "score": 0.6365298, "published": "2026-09-07T08:05:07+01:00",
      "text": "that there are non-academic elements to assessment judgments ..." }
  ]
}
```

`score` is cosine similarity (higher is closer) and `published` is the PDF's modification date or `null`.
There is no minimum score, so you always get `k` results, even if none are relevant.

Errors: `422` for an empty query or `k` outside 1–20; `503` `{"detail": "Search is not available"}` if the embedding service or Qdrant is down.

## Embedding service (port 8002)

Both endpoints use `sentence-transformers/all-MiniLM-L6-v2` and return 384-number vectors.

### `POST /embeddings/query`

Embeds one text. The retrieval service uses this for questions.

```json
{ "text": "How long do I have to appeal my exam result?" }
```
```json
{ "model": "sentence-transformers/all-MiniLM-L6-v2", "dimension": 384, "embedding": [-0.009, 0.0047, -0.0028, "...384 numbers"] }
```

Empty or whitespace-only `text` gives `422`.

### `POST /embeddings/chunks`

Embeds 1–256 chunks and returns each `id` and `metadata` unchanged with its vector.
The indexer doesn't use it (it calls the model directly); it's there for embedding chunks over HTTP.

```json
{ "chunks": [ { "id": "CTP-p15-c2", "text": "External examiners are appointed by the University.", "metadata": { "page_number": 15 } } ] }
```
```json
{ "model": "sentence-transformers/all-MiniLM-L6-v2", "dimension": 384,
  "embeddings": [ { "id": "CTP-p15-c2", "embedding": [-0.0153, -0.0122, 0.0166, "...384 numbers"], "metadata": { "page_number": 15 } } ] }
```

`id` and `text` can't be empty, IDs must be unique, and `metadata` is optional.

Errors: `422` if a rule is broken (e.g. `"chunk ids must be unique"`); `500` `{"detail": "Failed to generate embeddings"}` if the model fails.

## LLM proxy (port 8000)

### `POST /llm/generate`

Forwards a conversation to OpenRouter and returns the reply. The proxy adds the API key, so no other service has it.
`role` is `system`, `user` or `assistant`. Below is what the backend sends (real prompt template, passages shortened):

```json
{
  "model": "nvidia/nemotron-3.5-super-vl:free",
  "messages": [
    { "role": "system", "content": "Answer the question using only the MARP passages below. Cite the title, page number and link for each fact, in the form [Title, p.N, URL]. If the answer is not in the passages, say you could not find it in MARP.\n\n[Academic Appeals, p.3, …/marp/Academic-Appeals.pdf] 1.5 and AA 1.6 must appeal within 15 calendar days ...\n\n" },
    { "role": "user", "content": "How long do I have to appeal after my exam?" }
  ]
}
```
```json
{ "model": "nvidia/nemotron-3.5-super-vl:free", "content": "You normally have **15 calendar days** ... [Academic Appeals, p.3, …/marp/Academic-Appeals.pdf]" }
```

If OpenRouter times out (60 s), returns an error or can't be reached, the proxy logs why and returns `500`.

## Document service (port 8001)

### `POST /documents/ingest`

Ingests the PDFs at a URL: downloads and extracts them, and publishes the events in [events.md](events.md).
It only returns when everything is done.

The body is optional:

```json
{ "url": "https://www.example.ac.uk/policies/" }
```

- A URL that points straight at a PDF ingests that one PDF. Its title comes from the file name.
- A URL of a web page ingests every PDF linked on that page.
- With no body, it uses the MARP page. This is what runs automatically on start-up.

The response has `documents` (every extracted document, same shape as in `DocumentExtracted`) and `failed` (`title`, `url`, `error` for each PDF that couldn't be downloaded or read).
It contains the full text of every PDF, so it can be large.
It returns `400` with a `detail` message if the URL isn't `http(s)://`, can't be opened, or has no PDF links.

### `POST /documents/upload`

Ingests PDFs uploaded from the user's computer, as `multipart/form-data` with one or more `files` fields.
Each file is saved in the `document-uploads` volume and cited with a link to `GET /documents/files/{name}`, so citations still open the PDF.
Same response as `/documents/ingest`. Files that aren't PDFs or are over 50 MB (`MAX_UPLOAD_MB`) are listed in `failed`; if none are usable it returns `400`.

### `GET /documents/added`

The documents users have added through `/documents/ingest` with a URL or through `/documents/upload`, newest first: `[{"title", "url"}]`.
The MARP documents from start-up are not included. The list is kept in `added.json` in the `document-uploads` volume.
Adding the same URL again moves it to the top instead of repeating it.

### `GET /documents/files/{name}`

Returns an uploaded PDF. `404` if it doesn't exist.

## Health checks

| Service | `GET /health` returns |
|---|---|
| llm-proxy | `{"message": "LLM endpoint is healthy", "status": "ok"}` |
| document-service | `{"status": "ok"}` |
| embedding-service | `{"status": "ok", "model": "sentence-transformers/all-MiniLM-L6-v2", "dimension": 384}` |
| retrieval-service | `{"status": "ok"}` |

Docker Compose uses these for the llm-proxy, embedding and retrieval services. The backend has no health endpoint yet.
