from app.discovery import parse_pdf_links

BASE_URL = "https://www.lancaster.ac.uk/marp/"


# DOC-1 (Unit): the listing parser finds every PDF on the MARP page once,
# with a full URL and a clean title, and ignores links that are not PDFs.
def test_listing_parser_finds_pdf_links():
    html = """
        <a href="/media/RPL.pdf">
            Recognition of Prior Learning
        </a>
        <a href="/media/RPL.pdf">Duplicate link</a>
        <a href="/media/Appeals.PDF">Academic Appeals</a>
        <a href="/about/">About</a>
    """

    links = parse_pdf_links(html, BASE_URL)

    assert links == [
        {
            "title": "Recognition of Prior Learning",
            "url": "https://www.lancaster.ac.uk/media/RPL.pdf",
        },
        {"title": "Academic Appeals", "url": "https://www.lancaster.ac.uk/media/Appeals.PDF"},
    ]
