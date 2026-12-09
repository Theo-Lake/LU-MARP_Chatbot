from app.chunker import chunk_document

URL = "https://www.lancaster.ac.uk/media/Academic-Appeals.pdf"
PUBLISHED = "2026-09-07T08:05:07+01:00"


def make_document(words_per_page):
    return {
        "title": "Academic Appeals",
        "url": URL,
        "published": PUBLISHED,
        "pages": [
            {"page_number": number, "text": " ".join(f"w{i}" for i in range(count))}
            for number, count in enumerate(words_per_page, start=1)
        ],
    }


def test_long_page_is_split_with_overlap():
    chunks = chunk_document(make_document([400]), size=150, overlap=30)
    first = chunks[0]["text"].split()
    second = chunks[1]["text"].split()

    assert len(chunks) == 4
    assert all(len(chunk["text"].split()) <= 150 for chunk in chunks)
    assert second[0] == first[120]


def test_chunks_keep_page_and_citation_metadata():
    chunks = chunk_document(make_document([50, 50]))

    assert [chunk["id"] for chunk in chunks] == ["Academic-Appeals-p1-c0", "Academic-Appeals-p2-c0"]
    assert [chunk["metadata"]["page_number"] for chunk in chunks] == [1, 2]

    for chunk in chunks:
        assert chunk["metadata"]["title"] == "Academic Appeals"
        assert chunk["metadata"]["url"] == URL
        assert chunk["metadata"]["published"] == PUBLISHED
