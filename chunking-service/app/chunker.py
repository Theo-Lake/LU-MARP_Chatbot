from app.config import CHUNK_OVERLAP, CHUNK_SIZE


def chunk_document(document, size=CHUNK_SIZE, overlap=CHUNK_OVERLAP):
    name = document["url"].rsplit("/", 1)[-1].removesuffix(".pdf")

    chunks = []
    for page in document["pages"]:
        words = page["text"].split()

        for index, start in enumerate(range(0, len(words), size - overlap)):
            chunks.append(
                {
                    "id": f"{name}-p{page['page_number']}-c{index}",
                    "text": " ".join(words[start : start + size]),
                    "metadata": {
                        "title": document["title"],
                        "url": document["url"],
                        "published": document["published"],
                        "page_number": page["page_number"],
                        "chunk_index": index,
                    },
                }
            )

            if start + size >= len(words):
                break

    return chunks
