import asyncio
import json
import logging

import aio_pika

from app.chunker import chunk_document
from app.config import (
    COLLECTION_NAME,
    DOCUMENT_EXTRACTED_QUEUE,
    MAX_BATCH_SIZE,
    QDRANT_URL,
    RABBITMQ_URL,
)
from app.vector_store import VectorStore

logger = logging.getLogger(__name__)


async def index_document(document, embedder, store):
    chunks = chunk_document(document)

    for start in range(0, len(chunks), MAX_BATCH_SIZE):
        batch = chunks[start:start + MAX_BATCH_SIZE]
        # The model is CPU work, so it runs in a thread and does not block the server.
        vectors = await asyncio.to_thread(embedder.embed, [chunk["text"] for chunk in batch])
        await store.upsert(batch, vectors)

    logger.info("Indexed %s chunks from %s", len(chunks), document["title"])


async def consume(embedder, store):
    connection = await aio_pika.connect_robust(RABBITMQ_URL)

    async with connection:
        channel = await connection.channel()
        await channel.set_qos(prefetch_count=1)
        queue = await channel.declare_queue(DOCUMENT_EXTRACTED_QUEUE, durable=True)

        async with queue.iterator() as messages:
            async for message in messages:
                try:
                    async with message.process(requeue=False):
                        event = json.loads(message.body)
                        await index_document(event["document"], embedder, store)
                except Exception:
                    logger.exception("Failed to index a document, message skipped")


async def run_indexer(embedder):
    store = VectorStore(QDRANT_URL, COLLECTION_NAME)

    # Retry until RabbitMQ and Qdrant are reachable.
    while True:
        try:
            await store.ensure_collection(embedder.dimension)
            logger.info("Indexer listening on queue %s", DOCUMENT_EXTRACTED_QUEUE)
            await consume(embedder, store)
        except Exception:
            logger.exception("Indexer stopped, retrying in 5 seconds")
            await asyncio.sleep(5)
