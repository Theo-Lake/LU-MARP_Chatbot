import re
import time

# Search finds chunks whose *meaning* is close to the question. A document's name ("8 frontend") is
# usually not in its text, so "what is the exercise in the 8 frontend file about?" finds nothing from
# that file. So we also check, as plain text, whether the question names a document. If it does,
# search looks inside that document first.

# Titles are read from Qdrant at most once a minute, so new documents show up without a restart.
CACHE_SECONDS = 60
_cache = {"titles": [], "loaded_at": 0.0}


def normalize(text):
    """Lower case, with punctuation, "_" and "-" made into single spaces: "8_Frontend.pdf?" -> "8 frontend pdf"."""
    return " ".join(re.sub(r"[\W_]+", " ", text.lower()).split())


def mentioned_titles(question, titles):
    """The titles that appear in the question, as whole words."""
    padded = f" {normalize(question)} "
    found = []
    for title in titles:
        name = normalize(title)
        # At least 3 characters, so a document called e.g. "A" doesn't match every question.
        if len(name) >= 3 and f" {name} " in padded:
            found.append(title)
    return found


async def known_titles(qdrant, collection):
    """Every document title in Qdrant, cached for a minute."""
    if time.monotonic() - _cache["loaded_at"] < CACHE_SECONDS:
        return _cache["titles"]

    titles, offset = set(), None
    while True:
        # Only the title of each chunk is read, not its text or vector, so this is quick.
        points, offset = await qdrant.scroll(
            collection_name=collection, limit=1000, offset=offset, with_payload=["title"], with_vectors=False
        )
        titles.update(p.payload["title"] for p in points if p.payload.get("title"))
        if offset is None:
            break

    _cache.update(titles=sorted(titles), loaded_at=time.monotonic())
    return _cache["titles"]
