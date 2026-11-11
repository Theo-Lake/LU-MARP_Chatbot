from fastapi import FastAPI
from app.openrouter import call_openrouter
from app.schemas import GenerateRequest, GenerateResponse
import logging
import time

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI()

@app.get("/health")
def health():
    return {"message": "LLM endpoint is healthy", "status": "ok"}  

#TODO council will call this multiple times with different models. all responses will then be judged and ranked (extension)

@app.post("/llm/generate")
async def generate(request: GenerateRequest):
    start = time.perf_counter()
    content = await call_openrouter(request.messages, request.model) #call openrouter
    logger.info("Model %s answered in %.1fs", request.model, time.perf_counter() - start)
    return GenerateResponse(model=request.model,content=content)


    