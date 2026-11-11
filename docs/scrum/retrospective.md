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
