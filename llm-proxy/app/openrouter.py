import logging

import httpx

from app.config import OPENROUTER_API_KEY, OPENROUTER_URL, REQUEST_TIMEOUT

logger = logging.getLogger(__name__)


async def call_openrouter(messages, model) -> str:
    headers = {"Authorization": f"Bearer {OPENROUTER_API_KEY}", "Content-Type": "application/json"}

    body = {"model": model, "messages": [m.model_dump(exclude_none=True) for m in messages]}

    try:
        async with httpx.AsyncClient(timeout=REQUEST_TIMEOUT) as client:
            response = await client.post(OPENROUTER_URL, headers=headers, json=body)
            response.raise_for_status()  # Raises an exception if its an error (status code in 4xx or 5xx range)

    # debugging for timeout, status erro and request error cases
    except httpx.TimeoutException as e:
        logger.error("OpenRouter timed out after %ss model=%s", REQUEST_TIMEOUT, model)
        raise Exception("LLM timed out") from e
    except httpx.HTTPStatusError as e:
        logger.error(
            "OpenRouter returned %s for model=%s: %s",
            e.response.status_code,
            model,
            e.response.text[:300],
        )
        raise Exception("LLM returned an error") from e
    except httpx.RequestError as e:
        logger.error("Could not reach OpenRouter: %s", e)
        raise Exception("LLM could not be reached") from e

    data = response.json()

    return data["choices"][0]["message"]["content"]  # returning the content of the LLM's response
