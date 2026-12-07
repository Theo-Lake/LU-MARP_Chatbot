import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, File, HTTPException, UploadFile
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse

from app.discovery import URL
from app.events import DOCUMENT_DISCOVERED_QUEUE, DOCUMENT_EXTRACTED_QUEUE, publish_events
from app.extractor import extract_pdf
from app.models import AddedDocument, DocumentDiscovered, DocumentExtracted, IngestRequest, IngestResponse
from app.sources import SourceError, collect_from_url, load_added, remember_added, save_upload, uploaded_file_path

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

# The frontend calls this service directly to add documents.
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:4200"],
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)


@app.get("/health")
def health():
    return {"status": "ok"}


async def process(downloaded, failed):
    """Extracts the downloaded PDFs and publishes the events the embedding service listens to."""
    await publish_events(
        DOCUMENT_DISCOVERED_QUEUE,
        [DocumentDiscovered(title=d["title"], url=d["url"]) for d in downloaded + failed],
    )

    documents = []
    for document in downloaded:
        try:
            # Reading a PDF is slow CPU work. Running it in a thread keeps the service answering other
            # requests (e.g. a user adding a document while the MARP start-up ingestion is running).
            documents.append(await asyncio.to_thread(extract_pdf, document))
        except Exception as e:
            logger.warning("Could not read %s: %s", document["url"], e)
            failed.append({"title": document["title"], "url": document["url"], "error": f"Could not read the PDF: {e}"})

    await publish_events(
        DOCUMENT_EXTRACTED_QUEUE,
        [DocumentExtracted(document=document) for document in documents],
    )
    logger.info("Published %s DocumentExtracted events, %s failed", len(documents), len(failed))

    return IngestResponse(documents=documents, failed=failed)


@app.post("/documents/ingest", response_model=IngestResponse)
async def ingest_documents(request: IngestRequest | None = None):
    """Ingests the PDFs at a URL: a direct PDF link, or every PDF linked on a page.

    With no body it uses the MARP page, which is what runs on start-up.
    """
    url = request.url if request and request.url else URL

    try:
        downloaded, failed = await collect_from_url(url)
    except SourceError as e:
        raise HTTPException(status_code=400, detail=str(e))

    logger.info("From %s: downloaded %s PDFs, %s failed", url, len(downloaded), len(failed))
    result = await process(downloaded, failed)
    if request and request.url:  # added by a user, not the MARP start-up ingestion
        remember_added(result.documents)
    return result


@app.post("/documents/upload", response_model=IngestResponse)
async def upload_documents(files: list[UploadFile] = File(...)):
    """Ingests PDFs uploaded from the user's computer."""
    downloaded, failed = [], []

    for file in files:
        try:
            downloaded.append(save_upload(file.filename, await file.read()))
        except SourceError as e:
            failed.append({"title": file.filename or "file", "url": "", "error": str(e)})

    if not downloaded:
        raise HTTPException(status_code=400, detail="; ".join(f["error"] for f in failed) or "No files")

    logger.info("Uploaded %s PDFs, %s rejected", len(downloaded), len(failed))
    result = await process(downloaded, failed)
    remember_added(result.documents)
    return result


@app.get("/documents/added", response_model=list[AddedDocument])
def list_added_documents():
    """The documents users have added through a URL or an upload, newest first."""
    return load_added()


@app.get("/documents/files/{name}")
def get_uploaded_file(name: str):
    """Serves an uploaded PDF, so citations of uploaded documents have a working link."""
    path = uploaded_file_path(name)
    if path is None:
        raise HTTPException(status_code=404, detail="File not found")
    return FileResponse(path, media_type="application/pdf")
