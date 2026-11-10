import os

# The Retrieval Service MUST use the same model, otherwise the vectors
# cannot be compared.
MODEL_NAME = os.getenv("MODEL_NAME", "sentence-transformers/all-MiniLM-L6-v2")

# The maximum number of chunks that can be sent in one request.
# Protects the service from requests that are too big for the memory.
MAX_BATCH_SIZE = int(os.getenv("MAX_BATCH_SIZE", "256"))
