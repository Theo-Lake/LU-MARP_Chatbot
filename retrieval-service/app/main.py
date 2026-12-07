import logging

import httpx
from fastapi import FastAPI, HTTPException
from qdrant_client import AsyncQdrantClient
from qdrant_client.models import FieldCondition, Filter, MatchAny

from app.config import COLLECTION_NAME, EMBEDDING_SERVICE_URL, QDRANT_URL
from app.schemas import SearchRequest, SearchResponse, SearchResult
from app.titles import known_titles, mentioned_titles

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI()
qdrant = AsyncQdrantClient(url=QDRANT_URL)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/search", response_model=SearchResponse)
async def search(req: SearchRequest):
    try:
        # 1. Turn the question into a vector (same model as indexing).
        async with httpx.AsyncClient(timeout=10.0) as client:
            response = await client.post(
                f"{EMBEDDING_SERVICE_URL}/embeddings/query",
                json={"text": req.query},
            )
            response.raise_for_status()
        vector = response.json()["embedding"]

        # 2. If the question names a document ("the 8 frontend file"), take the closest chunks from
        #    that document first. Its name usually isn't in its text, so step 3 alone would miss it.
        named = mentioned_titles(req.query, await known_titles(qdrant, COLLECTION_NAME))
        points = []
        if named:
            logger.info("Question names %s, searching it first", named)
            hits = await qdrant.query_points(
                collection_name=COLLECTION_NAME,
                query=vector,
                query_filter=Filter(must=[FieldCondition(key="title", match=MatchAny(any=named))]),
                limit=req.k,
                with_payload=True,
            )
            points = list(hits.points)

        # 3. Fill the rest with the closest chunks from all documents, as before.
        if len(points) < req.k:
            hits = await qdrant.query_points(
                collection_name=COLLECTION_NAME,
                query=vector,
                limit=req.k,
                with_payload=True,
            )
            seen = {point.id for point in points}
            points += [point for point in hits.points if point.id not in seen][: req.k - len(points)]
    except Exception:
        logger.exception("Search failed")
        raise HTTPException(status_code=503, detail="Search is not available")

    # 4. Return the text and metadata the indexer stored.
    return SearchResponse(
        results=[
            SearchResult(
                text=point.payload["text"],
                title=point.payload["title"],
                url=point.payload["url"],
                page_number=point.payload["page_number"],
                score=point.score,
                published=point.payload.get("published"),
            )
            for point in points
        ]
    )
