from fastapi import APIRouter, HTTPException, status

from app.chat.conversation_store import InMemoryConversationStore
from app.chat.ollama_client import (
    OllamaClient,
    OllamaConnectionError,
    OllamaResponseError,
    OllamaTimeoutError,
)
from app.chat.schemas import ChatRequest, ChatResponse
from app.chat.service import ChatService, ConversationNotFoundError
from app.core.settings import settings

router = APIRouter(prefix="/api/v1/chat", tags=["chat"])
conversation_store = InMemoryConversationStore()
ollama_client = OllamaClient(settings)
chat_service = ChatService(
    conversation_store=conversation_store,
    ollama_client=ollama_client,
    model_name=settings.ollama_model,
)


@router.post("", response_model=ChatResponse)
async def chat(request: ChatRequest) -> ChatResponse:
    try:
        result = await chat_service.send_message(
            conversation_id=request.conversation_id,
            message=request.message,
        )
    except ConversationNotFoundError as error:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Conversation not found.",
        ) from error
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

    return ChatResponse(
        conversation_id=result.conversation_id,
        response=result.response,
        model=result.model,
    )
