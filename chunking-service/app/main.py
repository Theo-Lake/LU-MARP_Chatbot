import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.consumer import run_consumer

logging.basicConfig(level=logging.INFO)


@asynccontextmanager
async def lifespan(app: FastAPI):
    # Runs in the background next to the API.
    consumer_task = asyncio.create_task(run_consumer())

    yield

    consumer_task.cancel()


app = FastAPI(lifespan=lifespan)


@app.get("/health")
def health():
    return {"status": "ok"}
