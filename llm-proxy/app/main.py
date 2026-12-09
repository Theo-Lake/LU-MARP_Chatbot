from fastapi import FastAPI, HTTPException
from app.openrouter import call_openrouter
from app.schemas import GenerateRequest, GenerateResponse, CouncilRequest
import logging
import time
import asyncio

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

@app.post("/llm/council")
async def generate_council(council_request: CouncilRequest):
    start = time.perf_counter()
    
    calls = []
    for model in council_request.models:
        calls.append(call_openrouter(council_request.messages, model))
        
    answers = await asyncio.gather(*calls, return_exceptions=True)
    logger.info("Council of %d models answered in %.1fs", len(calls), time.perf_counter() - start)
    
    responses = []
    for model, content in zip(council_request.models, answers):
        if isinstance(content, Exception):  
            logger.warning("Model %s failed: %s", model, content)
            continue
        responses.append(GenerateResponse(model=model, content=content))

    if not responses: 
        raise HTTPException(status_code=502, detail="All council models failed")
    return responses


