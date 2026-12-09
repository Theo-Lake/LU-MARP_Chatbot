import os

# config.py stops if these are missing, so fake addresses are set before the app is imported.
os.environ["EMBEDDING_SERVICE_URL"] = "http://embedding-service:8002"
os.environ["QDRANT_URL"] = "http://qdrant:6333"
