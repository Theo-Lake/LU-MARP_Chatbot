# ----- EXPLANATION -----
# This Dockerfile creates the container for the Indexing Service.
#
# The Indexing Service is a Python FastAPI microservice that reads the
# chunks.embedded events from RabbitMQ, saves the chunks and their vectors
# in Qdrant and sends a chunks.indexed event for every document.
#
#
# ----- HOW TO RUN IT -----
#   1. Make sure you are in the root directory of the project
#
#   2. Build the Docker image:
#       docker build -t indexing-service ./indexing-service
#
#   3. Run the container:
#       docker run --rm -p 8005:8005 indexing-service
#
#   4. Test the service:
#       http://localhost:8005/health


FROM python:3.13-slim

WORKDIR /app


# INSTALL DEPENDENCIES
COPY requirements.txt .

RUN pip install --no-cache-dir -r requirements.txt


# COPY SOURCE CODE
COPY app ./app


# INDEXING SERVICE PORT
EXPOSE 8005


# START FASTAPI
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8005"]
