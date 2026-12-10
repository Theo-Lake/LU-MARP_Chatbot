import os

# The Retrieval Service MUST use the same model, otherwise the vectors cannot be compared.
MODEL_NAME = os.getenv("MODEL_NAME", "sentence-transformers/all-MiniLM-L6-v2")


MAX_BATCH_SIZE = int(os.getenv("MAX_BATCH_SIZE", "256"))


INDEXING_ENABLED = os.getenv("INDEXING_ENABLED", "false").lower() == "true"

RABBITMQ_URL = os.getenv("RABBITMQ_URL", "amqp://guest:guest@localhost:5672/")
DOCUMENT_CHUNKED_QUEUE = "document.chunked"
CHUNKS_EMBEDDED_QUEUE = "chunks.embedded"
