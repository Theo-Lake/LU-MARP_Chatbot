import uuid

from qdrant_client import AsyncQdrantClient
from qdrant_client.models import Distance, PointStruct, VectorParams


class VectorStore:
    def __init__(self, url, collection_name):
        self.client = AsyncQdrantClient(url=url)
        self.collection_name = collection_name

    async def ensure_collection(self, dimension):
        if not await self.client.collection_exists(self.collection_name):
            await self.client.create_collection(
                collection_name=self.collection_name,
                vectors_config=VectorParams(size=dimension, distance=Distance.COSINE),
            )

    async def upsert(self, chunks, vectors):
        points = [
            PointStruct(
                id=str(uuid.uuid5(uuid.NAMESPACE_URL, chunk["id"])),
                vector=vector,
                payload={"chunk_id": chunk["id"], "text": chunk["text"], **chunk["metadata"]},
            )
            for chunk, vector in zip(chunks, vectors)
        ]

        await self.client.upsert(collection_name=self.collection_name, points=points)
