from unittest.mock import Mock

import pytest
from fastapi.testclient import TestClient

from app.main import app


@pytest.fixture
def embedder():
    embedder = Mock()
    embedder.model_name = "stub-model"
    embedder.dimension = 384
    embedder.embed.side_effect = lambda texts: [[0.1] * 384 for _ in texts]
    return embedder


@pytest.fixture
def client(embedder):
    app.state.embedder = embedder
    return TestClient(app)


@pytest.fixture(scope="module")
def real_client():
    with TestClient(app) as client:
        yield client


def dot(a, b):
    # The vectors are normalised, so the dot product is the cosine similarity.
    return sum(x * y for x, y in zip(a, b))


# EMB-1 (Unit, stub): the service is up and reports the size of its vectors.
def test_health_reports_dimension(client):
    response = client.get("/health")

    assert response.status_code == 200
    assert response.json()["dimension"] == 384


# EMB-2 (Unit, stub): a question is turned into one vector of 384 numbers.
def test_query_returns_vector(client):
    response = client.post("/embeddings/query", json={"text": "How do I appeal my exam result?"})

    assert response.status_code == 200
    assert len(response.json()["embedding"]) == 384


# EMB-3 (Unit, stub): a question with only spaces is rejected.
def test_empty_query_is_rejected(client):
    response = client.post("/embeddings/query", json={"text": "   "})

    assert response.status_code == 422


# EMB-4 (Unit, mock): every vector comes back with the id and metadata of its chunk, in the same order,
# and the model is called once with all the texts (one batch, not one call per chunk).
def test_chunks_keep_ids_and_metadata_in_order(client, embedder):
    chunks = [
        {
            "id": "c1",
            "text": "Students may appeal an academic decision.",
            "metadata": {"page_number": 1},
        },
        {
            "id": "c2",
            "text": "Appeals must be submitted within 10 days.",
            "metadata": {"page_number": 2},
        },
    ]

    response = client.post("/embeddings/chunks", json={"chunks": chunks})
    embeddings = response.json()["embeddings"]

    assert response.status_code == 200
    assert [e["id"] for e in embeddings] == ["c1", "c2"]
    assert [e["metadata"] for e in embeddings] == [{"page_number": 1}, {"page_number": 2}]
    embedder.embed.assert_called_once_with(
        [
            "Students may appeal an academic decision.",
            "Appeals must be submitted within 10 days.",
        ]
    )


# EMB-5 (Unit, mock): two chunks with the same id are rejected before the model is used.
def test_duplicate_ids_are_rejected(client, embedder):
    chunks = [{"id": "same", "text": "First chunk."}, {"id": "same", "text": "Second chunk."}]

    response = client.post("/embeddings/chunks", json={"chunks": chunks})

    assert response.status_code == 422
    embedder.embed.assert_not_called()


# EMB-6 (Unit, mock): a request without chunks is rejected before the model is used.
def test_empty_batch_is_rejected(client, embedder):
    response = client.post("/embeddings/chunks", json={"chunks": []})

    assert response.status_code == 422
    embedder.embed.assert_not_called()


# EMB-7 (Unit, mock): more than 256 chunks in one request is rejected before the model is used.
def test_too_big_batch_is_rejected(client, embedder):
    chunks = [{"id": str(i), "text": "Some text."} for i in range(257)]

    response = client.post("/embeddings/chunks", json={"chunks": chunks})

    assert response.status_code == 422
    embedder.embed.assert_not_called()


# ----- EMBEDDING QUALITY (real model) -----


# EMB-8 (Integration): a question is closer to a related text than to an unrelated one,
# so the retrieval service can find the right MARP passages.
def test_similar_texts_are_closer(real_client):
    texts = [
        "How do I appeal my exam result?",
        "Academic appeals procedure for students",
        "The library cafe opens at 8am",
    ]
    chunks = [{"id": str(i), "text": text} for i, text in enumerate(texts)]

    response = real_client.post("/embeddings/chunks", json={"chunks": chunks})
    question, related, unrelated = [e["embedding"] for e in response.json()["embeddings"]]

    assert dot(question, related) > dot(question, unrelated)
