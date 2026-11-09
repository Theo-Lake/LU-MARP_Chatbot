from pydantic import BaseModel

class SearchRequest(BaseModel):
    query: str
    k: int = 5
    
class SearchResult(BaseModel):
    text: str
    title: str
    url: str
    page_number: int
    score: float
    published: str | None = None
class SearchResponse(BaseModel):
    results: list[SearchResult]
    
    