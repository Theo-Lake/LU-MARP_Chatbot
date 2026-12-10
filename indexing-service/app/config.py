import os

RABBITMQ_URL = os.getenv("RABBITMQ_URL", "amqp://guest:guest@localhost:5672/")
CHUNKS_EMBEDDED_QUEUE = "chunks.embedded"
CHUNKS_INDEXED_QUEUE = "chunks.indexed"

QDRANT_URL = os.getenv("QDRANT_URL", "http://localhost:6333")
COLLECTION_NAME = os.getenv("COLLECTION_NAME", "marp_chunks")
