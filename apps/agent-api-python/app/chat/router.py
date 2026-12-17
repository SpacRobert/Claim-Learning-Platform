from fastapi import APIRouter, HTTPException, status

from app.chat.ollama_client import (
    OllamaClient,
    OllamaConnectionError,
    OllamaResponseError,
    OllamaTimeoutError,
)
from app.chat.schemas import ChatRequest, ChatResponse
from app.core.settings import settings

router = APIRouter(prefix="/api/v1/chat", tags=["chat"])
ollama_client = OllamaClient(settings)


@router.post("", response_model=ChatResponse)
async def chat(request: ChatRequest) -> ChatResponse:
    try:
        answer = await ollama_client.chat(request.message)
    except OllamaConnectionError as error:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="The local language model is unavailable.",
        ) from error
    except OllamaTimeoutError as error:
        raise HTTPException(
            status_code=status.HTTP_504_GATEWAY_TIMEOUT,
            detail="The local language model did not respond in time.",
        ) from error
    except OllamaResponseError as error:
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail="The local language model returned an invalid response.",
        ) from error

    return ChatResponse(response=answer, model=settings.ollama_model)
