import asyncio
import io

from pypdf import PdfReader

from app.discovery import URL, fetch_html, parse_pdf_links
from app.downloader import download_all
from app.models import Document, Page


def extract_pdf(document):
    reader = PdfReader(io.BytesIO(document["content"]))

    published = None
    if reader.metadata and reader.metadata.modification_date:
        published = reader.metadata.modification_date.isoformat()

    pages = []
    for page_number, page in enumerate(reader.pages, start=1):
        pages.append(Page(page_number=page_number, text=page.extract_text()))

    return Document(
        title=document["title"],
        url=document["url"],
        published=published,
        pages=pages,
    )


async def main():
    html = await fetch_html(URL)
    links = parse_pdf_links(html, URL)
    downloaded, failed = await download_all(links)

    documents = [extract_pdf(document) for document in downloaded]

    for document in documents:
        print(document.title, "-", len(document.pages), "pages -", document.published)

    print(documents[0].pages[0].text[:200])


if __name__ == "__main__":
    asyncio.run(main())
