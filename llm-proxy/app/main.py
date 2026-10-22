from fastapi import FastAPI
from app.openrouter import call_openrouter
from app.schemas import GenerateRequest, GenerateResponse
import logging

logger = logging.getLogger(__name__)

app = FastAPI()

@app.get("/llm/health")
def health():
    return {"message": "LLM endpoint is healthy", "status": "ok"}  

#TODO council will call this multiple times with different models. all responses will then be judged and ranked (extension)

@app.post("/llm/generate")
async def generate(request: GenerateRequest):
    content = await call_openrouter(request.messages, request.model) #call openrouter
    return GenerateResponse(model=request.model,content=content)


    