import os

# The Retrieval Service MUST use the same model, otherwise the vectors cannot be compared.
MODEL_NAME = os.getenv("MODEL_NAME", "sentence-transformers/all-MiniLM-L6-v2")


MAX_BATCH_SIZE = int(os.getenv("MAX_BATCH_SIZE", "256"))


INDEXING_ENABLED = os.getenv("INDEXING_ENABLED", "false").lower() == "true"

RABBITMQ_URL = os.getenv("RABBITMQ_URL", "amqp://guest:guest@localhost:5672/")
DOCUMENT_EXTRACTED_QUEUE = "document.extracted"
CHUNKS_INDEXED_QUEUE = "chunks.indexed"

QDRANT_URL = os.getenv("QDRANT_URL", "http://localhost:6333")
COLLECTION_NAME = os.getenv("COLLECTION_NAME", "marp_chunks")


CHUNK_SIZE = int(os.getenv("CHUNK_SIZE", "150"))
CHUNK_OVERLAP = int(os.getenv("CHUNK_OVERLAP", "30"))
