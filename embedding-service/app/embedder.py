import logging

from sentence_transformers import SentenceTransformer

logger = logging.getLogger(__name__)


class Embedder:
    def __init__(self, model_name):
        logger.info("Loading embedding model %s", model_name)

        self.model_name = model_name
        self.model = SentenceTransformer(model_name, device="cpu")
        self.dimension = self.model.get_embedding_dimension()

        logger.info("Model loaded, dimension=%s", self.dimension)

    def embed(self, texts):
        vectors = self.model.encode(texts, normalize_embeddings=True)
        return vectors.tolist()
    
    
