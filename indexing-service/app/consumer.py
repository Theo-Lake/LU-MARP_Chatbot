import asyncio
import logging

import aio_pika

from app.config import (
    CHUNKS_EMBEDDED_QUEUE,
    CHUNKS_INDEXED_QUEUE,
    COLLECTION_NAME,
    QDRANT_URL,
    RABBITMQ_URL,
)
from app.schemas import ChunksEmbedded, ChunksIndexed
from app.vector_store import VectorStore

logger = logging.getLogger(__name__)


async def index_event(event, store):
    # A document without text has no chunks, so there is nothing to save.
    if event.chunks:
        # The vector size comes from the embedding service, so the collection
        # can only be created once the first event arrives.
        await store.ensure_collection(event.dimension)

        chunks = [chunk.model_dump(exclude={"embedding"}) for chunk in event.chunks]
        vectors = [chunk.embedding for chunk in event.chunks]
        await store.upsert(chunks, vectors)

    logger.info("Indexed %s chunks from %s", len(event.chunks), event.document.title)
    return len(event.chunks)


async def consume(store):
    connection = await aio_pika.connect_robust(RABBITMQ_URL)

    async with connection:
        channel = await connection.channel()
        await channel.set_qos(prefetch_count=1)
        queue = await channel.declare_queue(CHUNKS_EMBEDDED_QUEUE, durable=True)
        await channel.declare_queue(CHUNKS_INDEXED_QUEUE, durable=True)

        async with queue.iterator() as messages:
            async for message in messages:
                try:
                    async with message.process(requeue=False):
                        event = ChunksEmbedded.model_validate_json(message.body)
                        chunk_count = await index_event(event, store)

                        indexed = ChunksIndexed(
                            title=event.document.title,
                            url=event.document.url,
                            chunk_count=chunk_count,
                            collection=COLLECTION_NAME,
                        )
                        await channel.default_exchange.publish(
                            aio_pika.Message(
                                body=indexed.model_dump_json().encode(),
                                content_type="application/json",
                                delivery_mode=aio_pika.DeliveryMode.PERSISTENT,
                            ),
                            routing_key=CHUNKS_INDEXED_QUEUE,
                        )
                except Exception:
                    logger.exception("Failed to index a document, message skipped")


async def run_consumer():
    store = VectorStore(QDRANT_URL, COLLECTION_NAME)

    # Retry until RabbitMQ and Qdrant are reachable.
    while True:
        try:
            # Check Qdrant first, so no message is read while it cannot be saved.
            await store.client.get_collections()
            logger.info("Indexer listening on queue %s", CHUNKS_EMBEDDED_QUEUE)
            await consume(store)
        except Exception:
            logger.exception("Indexer stopped, retrying in 5 seconds")
            await asyncio.sleep(5)
