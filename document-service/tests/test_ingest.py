from unittest.mock import AsyncMock, patch

from fastapi.testclient import TestClient

from app.main import app
from app.models import Document, Page

RPL_URL = "https://www.lancaster.ac.uk/media/RPL.pdf"
APPEALS_URL = "https://www.lancaster.ac.uk/media/Appeals.pdf"

MARP_PAGE = """
    <a href="/media/RPL.pdf">Recognition of Prior Learning</a>
    <a href="/media/Appeals.pdf">Academic Appeals</a>
"""


# DOC-2 (Integration): POST /documents/ingest publishes a document.discovered event
# for every PDF found and a document.extracted event for every PDF that was read.
# The MARP site, the download and the PDF reading are stubs, RabbitMQ is a mock.
def test_ingest_publishes_events():
    downloaded = [{"title": "Recognition of Prior Learning", "url": RPL_URL, "content": b"%PDF-fake"}]
    failed = [{"title": "Academic Appeals", "url": APPEALS_URL, "error": "404 Not Found"}]

    document = Document(
        title="Recognition of Prior Learning",
        url=RPL_URL,
        published=None,
        pages=[Page(page_number=1, text="Students may apply for recognition of prior learning.")],
    )

    with (
        patch("app.main.fetch_html", AsyncMock(return_value=MARP_PAGE)),
        patch("app.main.download_all", AsyncMock(return_value=(downloaded, failed))),
        patch("app.main.extract_pdf", return_value=document),
        patch("app.main.publish_events", AsyncMock()) as publish_events,
    ):
        response = TestClient(app).post("/documents/ingest")

    assert response.status_code == 200
    assert [d["title"] for d in response.json()["documents"]] == ["Recognition of Prior Learning"]
    assert [f["url"] for f in response.json()["failed"]] == [APPEALS_URL]

    assert publish_events.await_count == 2
    discovered_call, extracted_call = publish_events.await_args_list

    queue, events = discovered_call.args
    assert queue == "document.discovered"
    assert [(e.title, e.url) for e in events] == [
        ("Recognition of Prior Learning", RPL_URL),
        ("Academic Appeals", APPEALS_URL),
    ]

    queue, events = extracted_call.args
    assert queue == "document.extracted"
    assert [e.document for e in events] == [document]
