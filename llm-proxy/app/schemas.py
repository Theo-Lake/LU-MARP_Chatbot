from pydantic import BaseModel

class Message(BaseModel):
    role: str
    content: str
    
class GenerateRequest(BaseModel):
    messages: list[Message]
    model: str

class GenerateResponse(BaseModel):
    model: str
    content: str
    

