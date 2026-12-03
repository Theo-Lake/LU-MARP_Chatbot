# ----- EXPLANATION -----
# This Dockerfile creates the container for the Chunking Service.
#
# The Chunking Service is a Python FastAPI microservice that reads the
# document.extracted events from RabbitMQ, splits every page into chunks of
# 150 words (30 words overlap) and sends them on as document.chunked events.
#
#
# ----- HOW TO RUN IT -----
#   1. Make sure you are in the root directory of the project
#
#   2. Build the Docker image:
#       docker build -t chunking-service ./chunking-service
#
#   3. Run the container:
#       docker run --rm -p 8004:8004 chunking-service
#
#   4. Test the service:
#       http://localhost:8004/health


FROM python:3.13-slim

WORKDIR /app


# INSTALL DEPENDENCIES
COPY requirements.txt .

RUN pip install --no-cache-dir -r requirements.txt


# COPY SOURCE CODE
COPY app ./app


# CHUNKING SERVICE PORT
EXPOSE 8004


# START FASTAPI
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8004"]
