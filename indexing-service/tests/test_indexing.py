import asyncio
from unittest.mock import AsyncMock

from app.consumer import index_event
from app.schemas import ChunksEmbedded
from app.vector_store import VectorStore

URL = "https://www.lancaster.ac.uk/media/Academic-Appeals.pdf"


def make_event(chunk_count):
    # A chunks.embedded event with one chunk per page and tiny 3-number vectors.
    return ChunksEmbedded(
        document={"title": "Academic Appeals", "url": URL},
        model="sentence-transformers/all-MiniLM-L6-v2",
        dimension=3,
        chunks=[
            {
                "id": f"Academic-Appeals-p{page}-c0",
                "text": f"Text from page {page}.",
                "metadata": {"title": "Academic Appeals", "url": URL, "page_number": page},
                "embedding": [0.1, 0.2, 0.3],
            }
            for page in range(1, chunk_count + 1)
        ],
    )


def make_store():
    # The real VectorStore, but Qdrant is replaced by a mock that records every call.
    store = VectorStore("http://qdrant:6333", "marp_chunks")
    store.client = AsyncMock()
    store.client.collection_exists.return_value = False
    return store


# IDX-1 (Unit): every chunk is saved in Qdrant with its vector and the data
# needed for a citation [Title, p.N, URL].
def test_chunks_are_saved_with_citation_data():
    store = make_store()

    count = asyncio.run(index_event(make_event(2), store))

    assert count == 2
    assert store.client.create_collection.await_args.kwargs["vectors_config"].size == 3

    points = store.client.upsert.await_args.kwargs["points"]
    assert len(points) == 2
    assert points[0].vector == [0.1, 0.2, 0.3]
    assert points[0].payload == {
        "chunk_id": "Academic-Appeals-p1-c0",
        "text": "Text from page 1.",
        "title": "Academic Appeals",
        "url": URL,
        "page_number": 1,
    }


# IDX-2 (Unit): a document without text has no chunks, so nothing is sent to Qdrant.
def test_document_without_chunks_saves_nothing():
    store = make_store()

    count = asyncio.run(index_event(make_event(0), store))

    assert count == 0
    store.client.create_collection.assert_not_awaited()
    store.client.upsert.assert_not_awaited()
