# How the chatbot answers (RAG)

The chatbot doesn't answer from what the AI model already knows. It first searches MARP, then gives the model the passages it found and asks it to answer only from them.

```mermaid
flowchart TD
    Q[Question] --> F{6 words or fewer?}
    F -- yes --> P[Add the previous question to the search]
    F -- no --> S
    P --> S[Search for the 10 closest passages]
    S --> M[Drop passages that score below 0.57]
    M --> A{Any left?}
    A -- no --> N[Fixed answer, no AI call]
    A -- yes --> L[AI answers with the 9 rules and the numbered passages]
    L --> C[Orchestrator turns passage numbers into citations]
```

The steps are in [MessageService.java](../orchestrator/src/main/java/com/example/orchestrator/service/MessageService.java). Normal questions and the AI Council both use them. The four changes below were added in PR #97.

## 1. System prompt

The model gets 9 rules:

| # | Rule | Why |
|---|---|---|
| 1 | Use only facts from the passages | The model shouldn't guess what universities "usually" do |
| 2 | Never change numbers, dates or names | A wrong deadline can harm a student |
| 3 | Cite every fact with the number of its passage, such as `[2]`, and cite at least two different passages if two support the answer | Students can check the source in more than one place. The orchestrator replaces the number with the title, page and link |
| 4 | If only part of the question is covered, say which part isn't | A half answer shouldn't look complete |
| 5 | If the passages don't answer it, say "I could not find this in MARP." | Better no answer than a made-up one |
| 6 | Politely refuse questions that aren't about the regulations | The chatbot is only for MARP |
| 7 | Don't mix regulations for different degrees or years | Undergraduate and postgraduate rules are often different |
| 8 | Don't trust earlier answers in the chat | One wrong answer shouldn't lead to more |
| 9 | Keep it short and clear | Easier to read |

## 2. Minimum score

The search always returns the closest passages, even when none of them fit the question. Each one has a score, and a higher score means a closer match. Passages below **0.57** are dropped. The aim is to keep text that has nothing to do with the question away from the model. The value can be changed with `RETRIEVAL_MIN_SCORE`.

## 3. No AI call without passages

If no passage is left, or the search is down, we don't call the model. The user gets a fixed answer, signed "MARP Assistant":

> I couldn't find anything about this in the MARP regulations. Try rephrasing your question or using more specific terms.

Before this, the model got the question without any passages and could make up an answer. It is also faster, and it doesn't cost anything.

With the AI Council, neither of the two models nor the judge is called.

## 4. Follow-up questions

A question like "What about postgrads?" says very little on its own, so the search found the wrong passages.

If a question has **6 words or fewer**, we search for it together with the previous question:

| | |
|---|---|
| Previous question | What is the penalty for late coursework? |
| New question | What about postgrads? |
| We search for | What is the penalty for late coursework? What about postgrads? |

This only changes the search. The model still sees the question as it was typed.

## Known limits

- **The minimum score doesn't stop every unrelated question.** With `bge-small-en-v1.5`, most questions that had nothing to do with MARP scored below 0.57, but some about university life, such as accommodation or library opening times, scored 0.61 to 0.67. For these we rely on rules 5 and 6 of the prompt. A higher minimum would also drop real questions in everyday wording: "my nan died and I missed my exam" scored only 0.58.
- **A short question on a new topic is treated as a follow-up**, so the previous question can affect the search.
