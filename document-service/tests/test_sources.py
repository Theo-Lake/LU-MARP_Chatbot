import io

import pytest
from fastapi.testclient import TestClient
from pypdf import PdfWriter

import app.main as main
import app.sources as sources
from app.sources import SourceError, check_url, title_from_url


def make_pdf():
    writer = PdfWriter()
    writer.add_blank_page(width=200, height=200)
    buffer = io.BytesIO()
    writer.write(buffer)
    return buffer.getvalue()


@pytest.fixture
def client(tmp_path, monkeypatch):
    # Keep uploads in a temp folder and capture events instead of sending them to RabbitMQ.
    monkeypatch.setattr(sources, "UPLOAD_DIR", tmp_path)
    published = []

    async def fake_publish(queue, events):
        published.append((queue, events))

    monkeypatch.setattr(main, "publish_events", fake_publish)
    # Not using "with", so the start-up ingestion of the MARP page doesn't run.
    test_client = TestClient(main.app)
    test_client.published = published
    return test_client


def test_title_comes_from_the_file_name():
    assert title_from_url("https://site.ac.uk/docs/Exam%20Rules.PDF") == "Exam Rules"
    assert title_from_url("https://site.ac.uk/docs/late_submission-policy.pdf") == "late submission policy"


def test_only_http_and_https_urls_are_allowed():
    assert check_url("  https://site.ac.uk/page ") == "https://site.ac.uk/page"
    for bad in ["file:///etc/passwd", "site.ac.uk/page", "ftp://site.ac.uk/a.pdf", ""]:
        with pytest.raises(SourceError):
            check_url(bad)


def test_bad_url_returns_400(client):
    response = client.post("/documents/ingest", json={"url": "not a url"})

    assert response.status_code == 400


def test_upload_is_extracted_published_and_served(client):
    response = client.post(
        "/documents/upload",
        files=[("files", ("My Policy.pdf", make_pdf(), "application/pdf"))],
    )

    assert response.status_code == 200
    document = response.json()["documents"][0]
    assert document["title"] == "My Policy"
    assert len(document["pages"]) == 1
    assert document["url"].startswith("http://localhost:8001/documents/files/")

    queues = [queue for queue, _ in client.published]
    assert queues == ["document.discovered", "document.extracted"]

    name = document["url"].rsplit("/", 1)[-1]
    served = client.get(f"/documents/files/{name}")
    assert served.status_code == 200
    assert served.content.startswith(b"%PDF")


def test_same_file_name_twice_gets_two_different_links(client):
    urls = [
        client.post("/documents/upload", files=[("files", ("a.pdf", make_pdf(), "application/pdf"))])
        .json()["documents"][0]["url"]
        for _ in range(2)
    ]

    assert urls[0] != urls[1]


def test_non_pdf_upload_is_rejected(client):
    response = client.post("/documents/upload", files=[("files", ("notes.pdf", b"hello", "application/pdf"))])

    assert response.status_code == 400
    assert "not a PDF" in response.json()["detail"]


def test_files_outside_the_upload_folder_cannot_be_read(client):
    assert client.get("/documents/files/..%2Fmain.py").status_code == 404
    assert client.get("/documents/files/missing.pdf").status_code == 404


def test_added_documents_are_listed_newest_first(client):
    assert client.get("/documents/added").json() == []

    for name in ("first.pdf", "second.pdf"):
        client.post("/documents/upload", files=[("files", (name, make_pdf(), "application/pdf"))])

    added = client.get("/documents/added").json()
    assert [d["title"] for d in added] == ["second", "first"]
    assert all(d["url"].startswith("http://localhost:8001/documents/files/") for d in added)


def test_rejected_upload_is_not_listed(client):
    client.post("/documents/upload", files=[("files", ("notes.pdf", b"hello", "application/pdf"))])
    assert client.get("/documents/added").json() == []
