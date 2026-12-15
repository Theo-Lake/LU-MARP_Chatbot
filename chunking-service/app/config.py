import os

RABBITMQ_URL = os.getenv("RABBITMQ_URL", "amqp://guest:guest@localhost:5672/")
DOCUMENT_EXTRACTED_QUEUE = "document.extracted"
DOCUMENT_CHUNKED_QUEUE = "document.chunked"

# Each chunk is CHUNK_SIZE words long and shares CHUNK_OVERLAP words with the previous one.
CHUNK_SIZE = int(os.getenv("CHUNK_SIZE", "100"))
CHUNK_OVERLAP = int(os.getenv("CHUNK_OVERLAP", "25"))
