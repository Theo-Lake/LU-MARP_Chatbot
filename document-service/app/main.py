import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.discovery import URL, fetch_html, parse_pdf_links
from app.downloader import download_all
from app.events import DOCUMENT_DISCOVERED_QUEUE, DOCUMENT_EXTRACTED_QUEUE, publish_events
from app.extractor import extract_pdf
from app.models import DocumentDiscovered, DocumentExtracted, IngestResponse

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


async def ingest_on_startup():
    try:
        await ingest_documents()
    except Exception:
        logger.exception("Startup ingestion failed")


@asynccontextmanager
async def lifespan(app):
    task = asyncio.create_task(ingest_on_startup())
    yield
    task.cancel()


app = FastAPI(lifespan=lifespan)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/documents/ingest", response_model=IngestResponse)
async def ingest_documents():
    html = await fetch_html(URL)
    links = parse_pdf_links(html, URL)
    logger.info("Discovered %s PDFs", len(links))

    await publish_events(
        DOCUMENT_DISCOVERED_QUEUE,
        [DocumentDiscovered(title=link["title"], url=link["url"]) for link in links],
    )

    downloaded, failed = await download_all(links)
    logger.info("Downloaded %s PDFs, %s failed", len(downloaded), len(failed))
    documents = [extract_pdf(document) for document in downloaded]

    await publish_events(
        DOCUMENT_EXTRACTED_QUEUE,
        [DocumentExtracted(document=document) for document in documents],
    )
    logger.info(
        "Published %s DocumentDiscovered and %s DocumentExtracted events",
        len(links),
        len(documents),
    )

    return IngestResponse(documents=documents, failed=failed)
