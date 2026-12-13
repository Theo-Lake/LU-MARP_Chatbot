import os

OPENROUTER_API_KEY = os.getenv("OPENROUTER_API_KEY")
if not OPENROUTER_API_KEY:
    raise RuntimeError("OPENROUTER_API_KEY not found.")

# Where request should be sent to
OPENROUTER_URL = os.getenv("OPENROUTER_URL", "https://openrouter.ai/api/v1/chat/completions")
# How long request should wait
REQUEST_TIMEOUT = 60

JUDGE_MODEL = "mistralai/mistral-nemo"
