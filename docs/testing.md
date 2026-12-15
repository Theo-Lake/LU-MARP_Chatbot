# Testing

We have 63 tests. They check each service on its own, the backend with a database, the whole app in a browser, and how often the chatbot cites the right source.

| Part | Tests | Tool | Runs in CI |
|---|---|---|---|
| Backend | 25 | JUnit, Mockito | ✅ |
| Python services | 17 | pytest | ✅ |
| Frontend, unit | 17 | Vitest | ✅ |
| End-to-end | 3 | Playwright | ✅ |
| Test catalogue | 1 (15 questions) | Playwright | ❌ run by hand |

## Backend (25)

The tests use an in-memory H2 database. The LLM proxy and the retrieval service are always replaced by fakes.

| Tests | What they check |
|---|---|
| `ChatControllerTest` (5) | Listing, opening, creating, renaming and deleting a chat |
| `MessageControllerTest` (3) | Asking a question returns `201`, a missing chat returns `404`, and the AI Council returns the judge's choice first |
| `ChatServiceTest` (2) | Saving and deleting a chat |
| `MessageServiceTest` (7) | A missing chat gives `404`, the MARP passages are sent to the LLM, and passage numbers in an answer become full citations |
| `ChatRepositoryTest` (1) | Deleting a chat also deletes its messages |
| `MessageRepositoryTest` (1) | A chat only returns its own messages, oldest first |
| `LLmProxyClientTest`, `RetrievalClientTest` (2) | Replies from the other two services are read correctly |
| `MessageIntegrationTest` (1) | A question and its answer are saved, from the endpoint down to the database |
| `ApplicationSmokeTest` (3) | The app starts, connects to the database and answers a request |

## Python services (17)

| Service | What the tests check |
|---|---|
| document-service (2) | Every PDF link on the MARP page is found once, and ingesting sends both document events |
| chunking-service (2) | Long pages are split with an overlap, and chunks keep their page and citation data |
| embedding-service (8) | Vectors come back with the right ID and in the right order, invalid requests are rejected, and similar texts are closer to each other |
| indexing-service (2) | Chunks are saved with their citation data, and a document without text saves nothing |
| retrieval-service (2) | A search returns everything needed for a citation, and gives `503` if the embedding service is down |
| llm-proxy (1) | A question is passed to OpenRouter and the answer is returned |

RabbitMQ, Qdrant, OpenRouter and the MARP website are replaced by fakes. Only one embedding test loads the real model.

## Frontend (17 unit, 3 end-to-end)

| Tests | What they check |
|---|---|
| `markdown.spec.ts` (14) | Citations become links that open the PDF on the right page, and Markdown is shown correctly |
| `textBubble.spec.ts` (3) | Answers are formatted, unsafe HTML is removed, and questions are shown as typed |
| `e2e/chat.spec.ts` (3) | Creating a chat, getting an answer from the real AI, and deleting a chat |

## Test catalogue

The catalogue has 15 questions from 10 MARP documents. Each one has the PDF and page that the answer must cite. It checks only the **citation**, not whether the answer itself is right.

| File | What it is |
|---|---|
| [questions.ts](../frontend/e2e/questions.ts) | The questions, with the expected answer, PDF and page |
| [accuracy.spec.ts](../frontend/e2e/accuracy.spec.ts) | Asks every question once and fails if fewer than 90% cite the right page |
| [accuracy-average.sh](../accuracy-average.sh) | Runs the test several times and shows the average, because the AI doesn't always answer the same way |

The expected answers and pages were checked against the PDFs. They must be checked again when MARP is updated.

It doesn't run in CI, because it makes paid AI calls and needs all PDFs to be indexed.

## How to run them

| What | Command | Needs |
|---|---|---|
| Backend | `cd backend && ./mvnw test` | Java 21 |
| A Python service | `cd <service> && pip install -r requirements.txt pytest && python -m pytest` | Python |
| Frontend, unit | `cd frontend && npm ci && npm test` | Node 22 |
| End-to-end | `cd frontend && npx playwright test chat.spec` | The whole app running, and an OpenRouter key with credit |
| Test catalogue | `./accuracy-average.sh` (10 runs) or `./accuracy-average.sh 3` | The same, and all PDFs indexed |

The first time, install the browser for the end-to-end tests with `npx playwright install chromium`.

`docker compose up` also runs the backend tests. The backend only starts if they pass.

## CI

[CI.yml](../.github/workflows/CI.yml) runs on every pull request, and on every push to `dev` and `main`. It has 6 jobs:

| Job | What it does |
|---|---|
| `lint` | Checks the Python code with ruff |
| `backend` | Checks the Java formatting and runs the backend tests |
| `python-services` | Runs the tests of the six Python services, each on its own |
| `coverage-badges` | Turns the test coverage of the backend and the Python services into two badges |
| `frontend` | Checks the formatting, runs the unit tests and builds the app |
| `docker-build` | Starts the whole app with Docker Compose and runs the end-to-end tests |

## Formatting

CI fails if the code isn't formatted.

| Code | Tool | Check | Fix |
|---|---|---|---|
| Python | ruff, 100 characters per line | `ruff check .` and `ruff format --check .` | `ruff check --fix .` and `ruff format .` |
| Java | Spotless with google-java-format | `./mvnw spotless:check` | `./mvnw spotless:apply` |
| Frontend (`src/`) | Prettier, 100 characters per line, single quotes | `npm run format:check` | `npm run format` |

Ruff also finds unused imports and sorts the imports.
