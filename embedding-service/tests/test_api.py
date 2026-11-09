import pytest
from fastapi.testclient import TestClient

from app.main import app


@pytest.fixture(scope="module")
def client():
    # "with" runs the lifespan, so the model is loaded once for all tests.
    with TestClient(app) as client:
        yield client


def dot(a, b):
    return sum(x * y for x, y in zip(a, b))


def test_health_reports_dimension(client):
    response = client.get("/health")

    assert response.status_code == 200
    assert response.json()["dimension"] == 384


def test_query_returns_vector(client):
    response = client.post("/embeddings/query", json={"text": "How do I appeal my exam result?"})

    assert response.status_code == 200
    assert len(response.json()["embedding"]) == 384


def test_empty_query_is_rejected(client):
    response = client.post("/embeddings/query", json={"text": "   "})

    assert response.status_code == 422


def test_chunks_keep_ids_and_metadata_in_order(client):
    chunks = [
        {"id": "c1", "text": "Students may appeal an academic decision.", "metadata": {"page_number": 1}},
        {"id": "c2", "text": "Appeals must be submitted within 10 days.", "metadata": {"page_number": 2}},
    ]

    response = client.post("/embeddings/chunks", json={"chunks": chunks})
    embeddings = response.json()["embeddings"]

    assert response.status_code == 200
    assert [e["id"] for e in embeddings] == ["c1", "c2"]
    assert [e["metadata"] for e in embeddings] == [{"page_number": 1}, {"page_number": 2}]


def test_duplicate_ids_are_rejected(client):
    chunks = [{"id": "same", "text": "First chunk."}, {"id": "same", "text": "Second chunk."}]

    response = client.post("/embeddings/chunks", json={"chunks": chunks})

    assert response.status_code == 422


def test_empty_batch_is_rejected(client):
    response = client.post("/embeddings/chunks", json={"chunks": []})

    assert response.status_code == 422


def test_too_big_batch_is_rejected(client):
    chunks = [{"id": str(i), "text": "Some text."} for i in range(257)]

    response = client.post("/embeddings/chunks", json={"chunks": chunks})

    assert response.status_code == 422


def test_similar_texts_are_closer(client):
    texts = [
        "How do I appeal my exam result?",
        "Academic appeals procedure for students",
        "The library cafe opens at 8am",
    ]
    chunks = [{"id": str(i), "text": text} for i, text in enumerate(texts)]

    response = client.post("/embeddings/chunks", json={"chunks": chunks})
    question, related, unrelated = [e["embedding"] for e in response.json()["embeddings"]]

    assert dot(question, related) > dot(question, unrelated)
