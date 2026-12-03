from typing import Any

from pydantic import BaseModel


class ChunkedDocument(BaseModel):
    title: str
    url: str
    published: str | None = None


class Chunk(BaseModel):
    id: str
    text: str
    metadata: dict[str, Any]


class DocumentChunked(BaseModel):
    document: ChunkedDocument
    chunks: list[Chunk]
