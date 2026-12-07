from pydantic import BaseModel


class Page(BaseModel):
    page_number: int
    text: str


class Document(BaseModel):
    title: str
    url: str
    published: str | None
    pages: list[Page]

class FailedDownload(BaseModel):
    title: str
    url: str
    error: str


class AddedDocument(BaseModel):
    title: str
    url: str


class IngestRequest(BaseModel):
    # A link to a PDF, or a web page with PDF links on it. Leave out to use the MARP page.
    url: str | None = None


class IngestResponse(BaseModel):
    documents: list[Document]
    failed: list[FailedDownload]


class DocumentDiscovered(BaseModel):
    title: str
    url: str


class DocumentExtracted(BaseModel):
    document: Document
