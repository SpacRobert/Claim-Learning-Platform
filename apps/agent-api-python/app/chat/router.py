from fastapi import APIRouter, HTTPException, status

from app.chat.conversation_store import InMemoryConversationStore
from app.chat.ollama_client import (
    OllamaClient,
    OllamaConnectionError,
    OllamaResponseError,
    OllamaTimeoutError,
)
from app.chat.schemas import ChatMessage, ChatRequest, ChatResponse
from app.core.settings import settings

router = APIRouter(prefix="/api/v1/chat", tags=["chat"])
ollama_client = OllamaClient(settings)
conversation_store = InMemoryConversationStore()


@router.post("", response_model=ChatResponse)
async def chat(request: ChatRequest) -> ChatResponse:
    if request.conversation_id is None:
        conversation_id = conversation_store.create_conversation()
        history: list[ChatMessage] = []
    else:
        conversation_id = request.conversation_id
        stored_messages = conversation_store.get_messages(conversation_id)
        if stored_messages is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="Conversation not found.",
            )
        history = stored_messages

    user_message = ChatMessage(role="user", content=request.message)
    messages = [*history, user_message]

    try:
        answer = await ollama_client.chat(messages)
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

    assistant_message = ChatMessage(role="assistant", content=answer)
    conversation_store.append_turn(conversation_id, user_message, assistant_message)

    return ChatResponse(
        conversation_id=conversation_id,
        response=answer,
        model=settings.ollama_model,
    )
