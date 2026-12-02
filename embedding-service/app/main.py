import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, HTTPException

from app.config import INDEXING_ENABLED, MODEL_NAME
from app.embedder import Embedder
from app.consumer import run_consumer
from app.schemas import (
    ChunkEmbedding,
    ChunksRequest,
    ChunksResponse,
    QueryRequest,
    QueryResponse,
)

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


@asynccontextmanager
async def lifespan(app: FastAPI):
    app.state.embedder = Embedder(MODEL_NAME)

    indexer_task = None
    if INDEXING_ENABLED:
        # Runs in the background next to the API.
        indexer_task = asyncio.create_task(run_consumer(app.state.embedder))

    yield

    if indexer_task:
        indexer_task.cancel()


app = FastAPI(lifespan=lifespan)


@app.get("/health")
def health():
    embedder = app.state.embedder

    return {
        "status": "ok",
        "model": embedder.model_name,
        "dimension": embedder.dimension,
    }


@app.post("/embeddings/query", response_model=QueryResponse)
def embed_query(request: QueryRequest):
    embedder = app.state.embedder

    try:
        vector = embedder.embed([request.text])[0]
    except Exception:
        logger.exception("Failed to embed query")
        raise HTTPException(
            status_code=500,
            detail="Failed to generate embedding",
        )

    return QueryResponse(
        model=embedder.model_name,
        dimension=embedder.dimension,
        embedding=vector,
    )


@app.post("/embeddings/chunks", response_model=ChunksResponse)
def embed_chunks(request: ChunksRequest):
    embedder = app.state.embedder

    texts = [chunk.text for chunk in request.chunks]

    try:
        vectors = embedder.embed(texts)
    except Exception:
        logger.exception("Failed to embed chunks")
        raise HTTPException(
            status_code=500,
            detail="Failed to generate embeddings",
        )

    embeddings = []

    for chunk, vector in zip(request.chunks, vectors):
        embeddings.append(
            ChunkEmbedding(
                id=chunk.id,
                embedding=vector,
                metadata=chunk.metadata,
            )
        )

    return ChunksResponse(
        model=embedder.model_name,
        dimension=embedder.dimension,
        embeddings=embeddings,
    )
