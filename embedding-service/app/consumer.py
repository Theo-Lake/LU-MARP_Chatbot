import asyncio
import json
import logging

import aio_pika

from app.config import CHUNKS_EMBEDDED_QUEUE, DOCUMENT_CHUNKED_QUEUE, RABBITMQ_URL
from app.schemas import ChunksEmbedded

logger = logging.getLogger(__name__)


async def consume(embedder):
    # 1. Connect to RabbitMQ and open the two queues.
    connection = await aio_pika.connect_robust(RABBITMQ_URL)

    async with connection:
        channel = await connection.channel()
        await channel.set_qos(prefetch_count=1)
        queue = await channel.declare_queue(DOCUMENT_CHUNKED_QUEUE, durable=True)
        await channel.declare_queue(CHUNKS_EMBEDDED_QUEUE, durable=True)

        # 2. Handle the messages one by one.
        async with queue.iterator() as messages:
            async for message in messages:
                try:
                    async with message.process(requeue=False):
                        event = json.loads(message.body)
                        chunks = event["chunks"]

                        # The title is only added to the vector, so a search also matches the document.
                        title = event["document"]["title"]
                        texts = [f"{title}. {chunk['text']}" for chunk in chunks]
                        vectors = await asyncio.to_thread(embedder.embed, texts) if texts else []

                        for chunk, vector in zip(chunks, vectors):
                            chunk["embedding"] = vector

                        # 3. Send the result to the indexing service.
                        embedded = ChunksEmbedded(
                            document=event["document"],
                            model=embedder.model_name,
                            dimension=embedder.dimension,
                            chunks=chunks,
                        )
                        await channel.default_exchange.publish(
                            aio_pika.Message(
                                body=embedded.model_dump_json().encode(),
                                content_type="application/json",
                                delivery_mode=aio_pika.DeliveryMode.PERSISTENT,
                            ),
                            routing_key=CHUNKS_EMBEDDED_QUEUE,
                        )

                        logger.info(
                            "Embedded %s chunks from %s", len(chunks), event["document"]["title"]
                        )
                except Exception:
                    logger.exception("Failed to embed a document, message skipped")


async def run_consumer(embedder):
    # Keep trying until RabbitMQ is reachable.
    while True:
        try:
            logger.info("Embedder listening on queue %s", DOCUMENT_CHUNKED_QUEUE)
            await consume(embedder)
        except Exception:
            logger.exception("Embedder stopped, retrying in 5 seconds")
            await asyncio.sleep(5)
