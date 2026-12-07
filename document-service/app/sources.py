import json
import os
import re
import uuid
from pathlib import Path
from urllib.parse import unquote, urlparse

import httpx

from app.discovery import parse_pdf_links
from app.downloader import download_all

# Where uploaded PDFs are kept, so their citation links keep working. Mounted as a Docker volume.
UPLOAD_DIR = Path(os.getenv("UPLOAD_DIR", "/data/uploads"))

# The address the browser uses to reach this service. Uploaded PDFs are cited with links under it.
PUBLIC_URL = os.getenv("PUBLIC_URL", "http://localhost:8001").rstrip("/")

MAX_UPLOAD_BYTES = int(os.getenv("MAX_UPLOAD_MB", "50")) * 1024 * 1024



class SourceError(Exception):
    """A problem with what the user gave us (bad URL, no PDFs found, not a PDF...)."""


def is_pdf(content):
    return content.startswith(b"%PDF")


def title_from_url(url):
    # "https://site/docs/Exam%20Rules.pdf" -> "Exam Rules"
    name = unquote(urlparse(url).path.rstrip("/").rsplit("/", 1)[-1])
    name = re.sub(r"\.pdf$", "", name, flags=re.IGNORECASE)
    return name.replace("_", " ").replace("-", " ").strip() or url


def check_url(url):
    parsed = urlparse(url.strip())
    if parsed.scheme not in ("http", "https") or not parsed.netloc:
        raise SourceError("Enter a full web address starting with http:// or https://")
    return url.strip()


async def collect_from_url(url):
    """Returns (downloaded, failed) for a URL.

    A link straight to a PDF gives that one PDF.
    A web page gives every PDF linked on it, like the MARP page.
    """
    url = check_url(url)

    try:
        async with httpx.AsyncClient(follow_redirects=True, timeout=30.0) as client:
            response = await client.get(url)
            response.raise_for_status()
    except httpx.HTTPStatusError as e:
        raise SourceError(f"The page returned an error ({e.response.status_code})") from e
    except httpx.HTTPError as e:
        raise SourceError("Could not open that URL") from e

    if is_pdf(response.content):
        return [{"title": title_from_url(url), "url": url, "content": response.content}], []

    links = parse_pdf_links(response.text, str(response.url))
    if not links:
        raise SourceError("No PDF links were found on that page")

    return await download_all(links)


def save_upload(filename, content):
    """Saves an uploaded PDF and returns it in the same shape the downloader uses."""
    if len(content) > MAX_UPLOAD_BYTES:
        raise SourceError(f"{filename} is larger than {MAX_UPLOAD_BYTES // (1024 * 1024)} MB")
    if not is_pdf(content):
        raise SourceError(f"{filename} is not a PDF")

    original = Path(filename or "document.pdf").name
    # A short random prefix keeps two uploads with the same name apart. The embedding service builds
    # chunk IDs from the last part of the URL, so the stored name must be unique.
    safe = re.sub(r"[^\w.-]", "_", original)
    stored = f"{uuid.uuid4().hex[:8]}-{safe}"

    UPLOAD_DIR.mkdir(parents=True, exist_ok=True)
    (UPLOAD_DIR / stored).write_bytes(content)

    return {
        "title": title_from_url(original),
        "url": f"{PUBLIC_URL}/documents/files/{stored}",
        "content": content,
    }


def uploaded_file_path(name):
    """Path of a stored upload, or None. Rejects anything that tries to leave the upload folder."""
    if Path(name).name != name:
        return None
    path = UPLOAD_DIR / name
    return path if path.is_file() else None


def added_list_path():
    """The list of documents users have added (not the MARP ones), shown in the frontend's documents panel.
    It is kept next to the uploads, so it survives restarts."""
    return UPLOAD_DIR / "added.json"


def load_added():
    """The documents users have added, newest first: [{"title": ..., "url": ...}]."""
    try:
        return json.loads(added_list_path().read_text(encoding="utf-8"))
    except (FileNotFoundError, ValueError):
        return []


def remember_added(documents):
    """Adds documents to the list. A document added again (same URL) moves to the top instead of repeating."""
    new = [{"title": d.title, "url": d.url} for d in documents]
    new_urls = {d["url"] for d in new}
    kept = [d for d in load_added() if d["url"] not in new_urls]

    UPLOAD_DIR.mkdir(parents=True, exist_ok=True)
    added_list_path().write_text(json.dumps(new + kept, indent=2), encoding="utf-8")
