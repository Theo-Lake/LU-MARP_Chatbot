# ----- EXPLANATION -----
# This Dockerfile creates the container for the Embedding Service.
#
# The Embedding Service is a Python FastAPI microservice that turns text
# into embeddings (vectors of 384 numbers) using the all-MiniLM-L6-v2 model.
#
#
# ----- HOW TO RUN IT -----
#   1. Make sure you are in the root directory of the project
#
#   2. Build the Docker image:
#       docker build -t embedding-service ./embedding-service
#
#   3. Run the container:
#       docker run --rm -p 8002:8002 embedding-service
#
#   4. Test the service:
#       http://localhost:8002/health


FROM python:3.13-slim

WORKDIR /app


# INSTALL PYTORCH (CPU ONLY)
# Installed before requirements.txt, so pip does not download the much
# larger GPU version when it installs sentence-transformers.
RUN pip install --no-cache-dir torch --index-url https://download.pytorch.org/whl/cpu


# INSTALL DEPENDENCIES
COPY requirements.txt .

RUN pip install --no-cache-dir -r requirements.txt


# DOWNLOAD THE MODEL AT BUILD TIME
# The model is stored inside the image, so the container does not need
# the internet to start and does not download it again on every restart.
RUN python -c "from sentence_transformers import SentenceTransformer; SentenceTransformer('sentence-transformers/all-MiniLM-L6-v2')"

# Tell the Hugging Face libraries to only use the model stored in the image.
ENV HF_HUB_OFFLINE=1


# COPY SOURCE CODE
COPY app ./app
COPY tests ./tests


# EMBEDDING SERVICE PORT
EXPOSE 8002


# START FASTAPI
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8002"]
