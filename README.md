## Architecture

```text
LU-MARP_Chatbot/
├── frontend/               # Angular UI
├── backend/                # Spring Boot API and orchestration
├── document-service/       # Downloads MARP PDFs and extracts text + metadata
├── embedding-service/      # Chunks documents, creates embeddings and stores them
├── retrieval-service/      # Embeds questions and retrieves the most relevant chunks
├── llm-proxy/              # Sends retrieved context to two LLMs through OpenRouter
├── docs/                   # Project documentation
├── README.md
└── .gitignore
```

### Services

**Frontend — Angular**  
  User interface for asking questions, viewing citations, chat history and comparing the two LLM responses.
  - **Rendering**
    - The project is using SPA (Single Page Application)
    - SPA means that the browser is only loading one main HTML and then Angular manages the other pages in the browser. 
    - The alternative to that approach will be SRR (Server Site Rendering), where the initial page is rendered on the server before being sent to the browser. 
    - The reason to use SPA over SSR is that this application does not require it, hence it will only introduce complexity when containerising the frontend.

**Backend — Spring Boot**  
Main API and orchestrator. Receives requests from the frontend and coordinates the other services.


**Document Service — Python**  
Finds and downloads MARP PDFs, extracts their text and preserves metadata such as title, page and URL.


**Embedding Service — Python**  
Splits extracted text into chunks, converts the chunks into vectors using an embedding model and stores them in the vector database.


**Retrieval Service — Python**  
Converts the user's question into a vector using the same embedding model and retrieves the most relevant MARP chunks.


**LLM Proxy — Python**  
Sends the question and retrieved MARP context to two LLMs through OpenRouter and returns their generated answers.