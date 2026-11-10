from app.chunker import chunk_document


def make_document(words_per_page):
    return {
        "title": "Academic Appeals",
        "url": "https://www.lancaster.ac.uk/media/Academic-Appeals.pdf",
        "published": "2026-09-07T08:05:07+01:00",
        "pages": [
            {"page_number": number, "text": " ".join(f"w{i}" for i in range(count))}
            for number, count in enumerate(words_per_page, start=1)
        ],
    }


def test_short_page_gives_one_chunk_with_metadata():
    chunks = chunk_document(make_document([50]))

    assert len(chunks) == 1
    assert chunks[0]["id"] == "Academic-Appeals-p1-c0"
    assert chunks[0]["metadata"]["title"] == "Academic Appeals"
    assert chunks[0]["metadata"]["page_number"] == 1


def test_long_page_is_split_with_overlap():
    chunks = chunk_document(make_document([400]), size=150, overlap=30)
    first = chunks[0]["text"].split()
    second = chunks[1]["text"].split()

    assert len(chunks) == 4
    assert all(len(chunk["text"].split()) <= 150 for chunk in chunks)
    assert second[0] == first[120]


def test_empty_page_gives_no_chunks():
    assert chunk_document(make_document([0])) == []


def test_chunk_ids_are_unique():
    chunks = chunk_document(make_document([400, 400]))
    ids = [chunk["id"] for chunk in chunks]

    assert len(ids) == len(set(ids))
