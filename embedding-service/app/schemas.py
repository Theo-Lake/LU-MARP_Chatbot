from typing import Annotated, Any

from pydantic import BaseModel, Field, StringConstraints, field_validator

from app.config import MAX_BATCH_SIZE

# Text that is not allowed to be empty or only spaces.
# The spaces at the start and the end are removed first.
NonEmptyText = Annotated[str, StringConstraints(strip_whitespace=True, min_length=1)]


class QueryRequest(BaseModel):
    text: NonEmptyText


class QueryResponse(BaseModel):
    model: str
    dimension: int
    embedding: list[float]


class Chunk(BaseModel):
    id: NonEmptyText
    text: NonEmptyText
    metadata: dict[str, Any] = {}


class ChunksRequest(BaseModel):
    chunks: list[Chunk] = Field(min_length=1, max_length=MAX_BATCH_SIZE)

    @field_validator("chunks")
    @classmethod
    def ids_must_be_unique(cls, chunks):
        ids = [chunk.id for chunk in chunks]
        if len(ids) != len(set(ids)):
            raise ValueError("chunk ids must be unique")
        return chunks


class ChunkEmbedding(BaseModel):
    id: str
    embedding: list[float]
    metadata: dict[str, Any]


class ChunksResponse(BaseModel):
    model: str
    dimension: int
    embeddings: list[ChunkEmbedding]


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
