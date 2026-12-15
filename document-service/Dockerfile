# ----- EXPLANATION -----
# This Dockerfile creates the container for the Document Service.
#
# The Document Service is a Python FastAPI microservice responsible for:
#   - discovering MARP PDF documents from the Lancaster University website
#   - downloading the PDF documents
#   - extracting text and metadata from them
#   - passing the extracted data further into the RAG pipeline
#
#
# Unlike the Java orchestrator, this Dockerfile does NOT need separate BUILD and PROD stages.
#
#
# The Java orchestrator needs to compile the Java source code into an app.jar.
# Python does not require this build step.
#
# In order for the Document Service to run it requires:
#   - Python
#   - Python dependencies from requirements.txt
#   - the application source code
#
#
# ----- HOW TO RUN IT -----
#   1. Make sure you are in the root directory of the project
#
#   2. Build the Docker image:
#       docker build -t document-service ./document-service
#
#   3. Run the container:
#       docker run --rm -p 8001:8001 document-service
#
#       NOTE: make sure to use --rm so the container is deleted
#       when it is stopped.
#
#   4. Test the service:
#       http://localhost:8001/health
#
#   Expected response:
#       {"status":"ok"}
#
#
# ----- FOR QUESTIONS -----
# If you have questions about this Dockerfile, please ask me or read online.


FROM python:3.13-slim

WORKDIR /app


# INSTALL DEPENDENCIES
COPY requirements.txt .

RUN pip install --no-cache-dir -r requirements.txt


# COPY SOURCE CODE
COPY app ./app
COPY tests ./tests



# DOCUMENT SERVICE PORT
EXPOSE 8001


# START FASTAPI
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8001"]