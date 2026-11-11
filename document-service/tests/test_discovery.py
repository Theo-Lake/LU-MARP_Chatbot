from app.discovery import parse_pdf_links

BASE_URL = "https://www.lancaster.ac.uk/marp/"


def test_relative_link_becomes_absolute():
    html = '<a href="/media/RPL.pdf">RPL</a>'

    links = parse_pdf_links(html, BASE_URL)

    assert links[0]["url"] == "https://www.lancaster.ac.uk/media/RPL.pdf"


def test_non_pdf_links_are_ignored():
    html = '<a href="/about/">About</a> <a href="/media/RPL.pdf">RPL</a>'

    links = parse_pdf_links(html, BASE_URL)

    assert len(links) == 1


def test_uppercase_pdf_extension_is_found():
    html = '<a href="/media/RPL.PDF">RPL</a>'

    links = parse_pdf_links(html, BASE_URL)

    assert len(links) == 1


def test_duplicate_links_are_removed():
    html = '<a href="/media/RPL.pdf">First</a> <a href="/media/RPL.pdf">Second</a>'

    links = parse_pdf_links(html, BASE_URL)

    assert len(links) == 1
    assert links[0]["title"] == "First"


def test_title_whitespace_is_removed():
    html = '<a href="/media/RPL.pdf">\n   Recognition of Prior Learning\n  </a>'

    links = parse_pdf_links(html, BASE_URL)

    assert links[0]["title"] == "Recognition of Prior Learning"
