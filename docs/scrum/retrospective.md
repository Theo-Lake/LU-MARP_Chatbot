# Sprint 1 Retrospective

**Team:** Theo Scarton Lago, Velislav Karabelyov, Abdel Rahman Moustafa
**Sprint:** 15.10.2026 – 11.11.2026

Overall, we were very optimistic in this sprint.
We built a lot more than Assessment 1 asked for, which was both our biggest strength and our biggest problem.

## What went well

- **We delivered more than the sprint goal.** On top of the required pipeline (ingestion, indexing, `/search`, `/chat` with citations, 3 events), we also built:
  - a full Angular chat UI, which was only planned for week 7
  - chat history saved in PostgreSQL, with create, rename and delete endpoints, which is most of our Tier 1 feature
  - a model picker with three OpenRouter models
  - a separate LLM proxy service that keeps the API key away from the other services
  - a `backend-tests` container that runs the backend tests before the backend starts
- **The whole system runs with one command.** Docker Compose was set up in week 1 (#2), and every new service was added to it straight away. Health checks control the start-up order.
- **The pipeline works end to end.**
  - The 18 MARP PDFs are indexed into 1,148 chunks.
  - Answers come back with `[Title, p.N, URL]` citations.
- **We used branches and pull requests.** 17 PRs were opened, and almost all work reached `dev` through a PR.

## What didn't go well

- **The core RAG pipeline came last.** Because we put effort into extras first, the parts Assessment 1 actually requires were merged in the final three days:
  - document and embedding services: PR #27, 09.11
  - Qdrant storage: PR #29, 10.11
  - citations with URL: PR #32, 11.11
  - `ChunksIndexed` event: PR #33, 11.11

  The retrieval service was finished on 09.11 but had to wait for Qdrant ("waiting for qdrant implementation").
- **The work was uneven over time.**
  - Commits per week were 14, 13, 9 and 20.
  - There were no commits at all from 01.11 to 04.11.
  - 14 of our 56 commits were made in the last three days.
- **The work was uneven across the team.** Commits by person were 33 (Theo), 19 (Velislav) and 4 (Abdel Rahman).
- **The board didn't show all the work.**
  - The document service, embedding service, Qdrant and events work (PRs #27, #29, #33) had no GitHub issues.
  - Every estimate on the board is 0.
  - Most issues have no assignee.
  - Issue #4 is an open duplicate of #5.
- **Secrets in the repository.** The `.env` file with the OpenRouter key was committed (30.10), changed and committed again (10.11, 11.11).
- **PR targets were inconsistent.** Most PRs went into `dev`, but some went straight into `main` (#1, #16, #20).

## What we will change in Sprint 2

**Add more features:**
- Implement the additional feature: the multi-model council (Tier 2).
- Finish what Assessment 2 requires: at least 2 citations, at least 5 events, tests, a CI pipeline and the test catalogue.
- Add an extra feature to make the PDF and URL inputs dynamic. 
- Add projects so the user can connect chats together.

**Be more organised:**
- Every piece of work gets a GitHub issue with an assignee and an estimate before it starts.
- Required features come before extras, and we integrate them early instead of in the last days.
- Everyone commits small changes regularly, so the work is spread over the whole sprint and across the team.
- All PRs go into `dev`; only `dev` is merged into `main`.
- No secrets in the repository; each person keeps their own `.env`.

# Sprint 2 Retrospective

**Team:** Theo Scarton Lago, Velislav Karabelyov, Abdel Rahman Moustafa
**Sprint:** 12.11.2026 – 15.12.2026

This sprint we followed most of what we said we would change after Sprint 1.
The work was better organised and better shared, but it still started late.

## What went well

- **We finished what Assessment 2 requires.**
  - A GitHub Actions CI pipeline with five jobs: lint, orchestrator, Python services, frontend and Docker build.
  - 65 tests across the orchestrator, all six Python services and the frontend, including Playwright end-to-end tests. CI runs 64 of them on every pull request (see [testing.md](../testing.md)).
  - A test catalogue of 15 MARP questions with expected PDF and page, checked by an accuracy test that needs at least 90 % correct citations (PR #102).
  - Five events: `DocumentDiscovered`, `DocumentExtracted`, `DocumentChunked`, `ChunksEmbedded` and `ChunksIndexed`, with the event flow in `docs/events.md`.
  - The embedding service was split into chunking, embedding and indexing services (PR #43).
  - Linting and formatting checks for the whole project, run in CI (#54, PR #87).
- **We built the Tier 2 feature.** The multi-model council asks two models and a judge model picks the better answer, in the orchestrator and LLM proxy (PRs #75, #94) and the frontend (PRs #78, #95).
- **Answers and the chat got better.**
  - A stricter prompt, a minimum search score, a clear "nothing found" answer and support for follow-up questions (PR #97).
  - Chats can be renamed, answers are shown as Markdown, and citations open the PDF on the right page (PR #83).
- **We finished the Sprint 1 leftovers and the planned fixes.**
  - The logs PR #34 was merged, and issues #26 and #28 were closed.
  - The Assessment 1 feedback was addressed (#68).
  - PR #100 returns 404 for a missing chat, removes a question when the model fails to answer it, and limits how much chat history is sent to the model.
- **Every piece of work had an issue.** 34 issues were created, and 32 of them had an assignee.
- **The work was shared more evenly.** Commits by person were 58 (Theo), 29 (Velislav) and 19 (Abdel Rahman), compared with 33, 19 and 4 in Sprint 1.
- **PRs went into `dev`.** 33 of 37 PRs targeted `dev`. The three that targeted `main` by mistake (#59, #72, #98) were closed and opened again against `dev`, and only `dev` was merged into `main` (#88).
- **No one merged their own PR.** All 30 merged Sprint 2 PRs were merged by a different team member from the author.
- **The API key is out of the repository.** `.env` is no longer tracked (PR #73), and CI creates it from a GitHub secret (PR #82).

## What didn't go well

- **The sprint started late.** The first week had no commits, issues or PRs. The first issues were created on 19.11, but there were no commits until 02.12, so almost three of the five weeks had no code. All 107 commits were made between 02.12 and 15.12.
- **Some planned work wasn't done.**
  - Projects, to connect chats together, was planned in the Sprint 1 retrospective but not started. It has no issue or branch.
  - The document service still only reads the MARP page (`MARP_URL`); making the PDF and URL inputs dynamic is still a TODO.
  - Four issues are still open: #89, #91, #92 and #93.
- **The board still had no estimates.** We planned to estimate every issue, but none of the 27 items on the Sprint 2 board has an estimate, size or priority. 9 of the 34 Sprint 2 issues (#37, #44, #49, #51, #68, #69, #70, #89, #91) were never added to the board.
- **CI came late and failed often.** The workflow was added on 05.12 and first ran on 07.12, nine days before the deadline. 16 of the 56 CI runs up to 15.12 failed.
- **We found problems late, when we ran the whole system.** On 15.12 the chat failed for several reasons that our tests didn't catch:
  - the OpenRouter API key in `.env` had a typo (an extra `s` at the start), so OpenRouter rejected every request
  - after the key was fixed, the OpenRouter account had no credit left, so every paid model returned an error
  - the embedding service was killed for using too much memory on a 2 GB Docker VM, so search stopped working
  - `orchestrator-tests` downloads all Maven dependencies every time it starts, so a short network drop stopped the orchestrator and frontend from starting
  - the orchestrator health check worked, but its requests didn't appear in the `docker compose` logs like the Python services' do, so it looked like it was missing (PR #103 logs them)
- **Our error messages hid the real cause.** When the model call failed, the chat said the model "may be rate-limited". When search failed, it said "I couldn't find anything about this in the MARP regulations". In both cases the real error was only in the container logs.
- **Branch protection couldn't be set up.** Issue #56 was closed, but GitHub only offers branch protection for private repositories on a paid plan.

## What we would do differently

- Start the sprint with a small, working piece of work in the first week, instead of after a long gap.
- Add every issue to the board with an estimate when it is created.
- Set up CI at the start of the sprint, so every change is tested from the beginning.
- Run the full system with `docker compose up` regularly during the sprint, not only at the end.
- Show a different message for each kind of failure (model error, search error, no matching passages), so problems are visible in the app.
- Check external accounts and limits, like OpenRouter credit, before a demo.
- Cache dependencies in the Docker images, so the stack starts without downloading everything again.
