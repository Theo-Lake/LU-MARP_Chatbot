import asyncio
import json
import logging

import aio_pika

from app.chunker import chunk_document
from app.config import DOCUMENT_CHUNKED_QUEUE, DOCUMENT_EXTRACTED_QUEUE, RABBITMQ_URL
from app.schemas import DocumentChunked

logger = logging.getLogger(__name__)


async def consume():
    connection = await aio_pika.connect_robust(RABBITMQ_URL)

    async with connection:
        channel = await connection.channel()
        await channel.set_qos(prefetch_count=1)
        queue = await channel.declare_queue(DOCUMENT_EXTRACTED_QUEUE, durable=True)
        await channel.declare_queue(DOCUMENT_CHUNKED_QUEUE, durable=True)

        async with queue.iterator() as messages:
            async for message in messages:
                try:
                    async with message.process(requeue=False):
                        event = json.loads(message.body)
                        document = event["document"]
                        chunks = chunk_document(document)

                        chunked = DocumentChunked(
                            document={
                                "title": document["title"],
                                "url": document["url"],
                                "published": document["published"],
                            },
                            chunks=chunks,
                        )
                        await channel.default_exchange.publish(
                            aio_pika.Message(
                                body=chunked.model_dump_json().encode(),
                                content_type="application/json",
                                delivery_mode=aio_pika.DeliveryMode.PERSISTENT,
                            ),
                            routing_key=DOCUMENT_CHUNKED_QUEUE,
                        )

                        logger.info("Chunked %s into %s chunks", document["title"], len(chunks))
                except Exception:
                    logger.exception("Failed to chunk a document, message skipped")


async def run_consumer():
    # Retry until RabbitMQ is reachable.
    while True:
        try:
            logger.info("Chunker listening on queue %s", DOCUMENT_EXTRACTED_QUEUE)
            await consume()
        except Exception:
            logger.exception("Chunker stopped, retrying in 5 seconds")
            await asyncio.sleep(5)
