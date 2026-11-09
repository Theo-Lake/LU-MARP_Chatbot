import os

import aio_pika

RABBITMQ_URL = os.getenv("RABBITMQ_URL", "amqp://guest:guest@localhost:5672/")

DOCUMENT_DISCOVERED_QUEUE = "document.discovered"
DOCUMENT_EXTRACTED_QUEUE = "document.extracted"


async def publish_events(queue_name, events):
    conection = await aio_pika.connect(RABBITMQ_URL)
    async with conection:
        channel = await conection.channel()
        await channel.declare_queue(queue_name, durable=True)

        for event in events:
            message = aio_pika.Message(
                body=event.model_dump_json().encode(),
                content_type="application/json",
                delivery_mode=aio_pika.DeliveryMode.PERSISTENT,
            )
            await channel.default_exchange.publish(message, routing_key=queue_name)
