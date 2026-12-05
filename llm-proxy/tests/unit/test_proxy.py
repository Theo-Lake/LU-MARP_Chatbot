from fastapi.testclient import TestClient
from unittest.mock import patch
from app.main import app

# Test error handling and requests/responses

client = TestClient(app) # Creates fake mock client to send fake https

@patch("app.main.call_openrouter") # replace the real openrouter call with a fake
def test_generate_validRequest_returnsModelAnswer(mock_call_openrouter):
    
    mock_call_openrouter.return_value = "Up to 5 days."
    
    response = client.post("/llm/generate", json={
        "model": "test-model",
        "messages": [
            {"role": "user", "content": "How late can i submit?"}
        ]
    })
    
    assert response.status_code == 200
    assert response.json() == {"model": "test-model", "content": "Up to 5 days."}
    mock_call_openrouter.assert_called_once() # verifying it was called
    messages, model = mock_call_openrouter.call_args.args # What the endpoint passed to open router
    assert messages[0].role == "user"
    assert messages[0].content == "How late can i submit?"
    assert model == "test-model"
    
    

