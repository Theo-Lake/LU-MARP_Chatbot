from typing import Any

from pydantic import BaseModel


class EmbeddedDocument(BaseModel):
    title: str
    url: str


class EmbeddedChunk(BaseModel):
    id: str
    text: str
    metadata: dict[str, Any]
    embedding: list[float]


class ChunksEmbedded(BaseModel):
    document: EmbeddedDocument
    model: str
    dimension: int
    chunks: list[EmbeddedChunk]


class ChunksIndexed(BaseModel):
    title: str
    url: str
    chunk_count: int
    collection: str
