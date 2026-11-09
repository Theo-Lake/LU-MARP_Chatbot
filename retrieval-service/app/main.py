from fastapi import FastAPI
from app.schemas import SearchResponse, SearchRequest
import logging
import httpx

logger = logging.getLogger(__name__)

app = FastAPI()

@app.get("/health")
def health():
    return {"message": "LLM endpoint is healthy", "status": "ok"}  

@app.post("/search", response_model=SearchResponse)
async def search(req: SearchRequest):
    return SearchResponse(results=[]) #TODO call qdrant


