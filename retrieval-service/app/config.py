import os

EMBEDDING_SERVICE_URL=os.getenv("EMBEDDING_SERVICE_URL")
if not EMBEDDING_SERVICE_URL:
    raise RuntimeError("EMBEDDING_SERVICE_URL not found")
QDRANT_URL= os.getenv("QDRANT_URL")
if not QDRANT_URL:
    raise RuntimeError("QDRANT_URL not found")
COLLECTION_NAME="marp_chunks"

