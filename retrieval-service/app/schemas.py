from pydantic import BaseModel, Field


class SearchRequest(BaseModel):
    query: str = Field(min_length=1)
    k: int = Field(default=5, ge=1, le=20)


class SearchResult(BaseModel):
    text: str
    title: str
    url: str
    page_number: int
    score: float
    published: str | None = None


class SearchResponse(BaseModel):
    results: list[SearchResult]
