# MARP-Guide Architecture Overview

## Overview
MARP-Guide is a Retrieval-Augmented Generation (RAG) chat application for answering questions about Lancaster University's Manual of Academic Regulations and Procedures (MARP).

The system is planned as a microservice architecture with an Angular frontend, Spring Boot backend and separate Python services for document processing, embeddings, retrieval and LLM communication.

## Repository Structure
```text
MARP-Guide/
├── frontend/               # Angular frontend
├── backend/                # Spring Boot backend
├── document-service/       # Planned: document processing
├── embedding-service/      # Planned: embeddings and indexing
├── retrieval-service/      # Planned: semantic retrieval
├── llm-proxy/              # Planned: LLM communication
├── docs/                   # Project documentation
├── docker-compose.yml
└── README.md
```

## Frontend
### Technology
Angular

### Responsibilities
- User interaction and chat interface
- Sending requests to the backend
- Displaying generated answers and citations
- Displaying two LLM responses side-by-side
- Accessing previous chats

The frontend runs as a Docker container and communicates with the Spring Boot backend through HTTP/REST.

## Backend
### Technology
Java / Spring Boot

### Responsibilities
- Exposing the REST API
- Processing requests from the frontend
- Coordinating other services
- Managing chat history
- Returning generated answers and citations

### Backend Structure
```text
backend/
└── src/main/java/com/example/backend/
    ├── controller/
    ├── service/
    ├── repository/
    ├── model/
    ├── dto/
    └── exception/
```

- `controller/` - REST endpoints and HTTP request handling
- `service/` - Application business logic
- `repository/` - Database access
- `model/` - Application data models and entities
- `dto/` - API request and response objects
- `exception/` - Custom exceptions and error handling

### Backend Flow
```text
Controller → Service → Repository → Database
```

## Planned Services
- `document-service/` - MARP document processing
- `embedding-service/` - Chunking, embeddings and vector indexing
- `retrieval-service/` - Semantic search and retrieval
- `llm-proxy/` - Communication with the generative LLMs

## Additional Features
### Chat History Persistence
Save and retrieve previous conversations.

### Multi-Model Comparison
Generate and display answers from two different LLMs side-by-side.

## Deployment
The frontend and backend are currently containerized and can be started together using Docker Compose:
```bash
docker compose up --build
```