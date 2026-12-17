import httpx

from app.chat.schemas import ChatMessage
from app.core.settings import Settings


class OllamaConnectionError(Exception):
    """Ollama could not be reached."""


class OllamaTimeoutError(Exception):
    """Ollama did not respond before the configured timeout."""


class OllamaResponseError(Exception):
    """Ollama returned an unsuccessful or unexpected response."""


class OllamaClient:
    def __init__(self, settings: Settings) -> None:
        self._settings = settings

    async def chat(self, messages: list[ChatMessage]) -> str:
        url = f"{self._settings.ollama_base_url}/api/chat"
        payload = {
            "model": self._settings.ollama_model,
            "messages": [message.model_dump() for message in messages],
            "stream": False,
        }

        try:
            async with httpx.AsyncClient(timeout=self._settings.ollama_timeout_seconds) as client:
                response = await client.post(url, json=payload)
                response.raise_for_status()
        except httpx.TimeoutException as error:
            raise OllamaTimeoutError from error
        except httpx.ConnectError as error:
            raise OllamaConnectionError from error
        except httpx.HTTPStatusError as error:
            raise OllamaResponseError from error
        except httpx.RequestError as error:
            raise OllamaConnectionError from error

        try:
            data = response.json()
            content = data["message"]["content"]
        except (ValueError, KeyError, TypeError) as error:
            raise OllamaResponseError from error

        if not isinstance(content, str) or not content.strip():
            raise OllamaResponseError

        return content.strip()
