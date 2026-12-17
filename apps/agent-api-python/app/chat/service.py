from dataclasses import dataclass
from uuid import UUID

from app.chat.conversation_store import InMemoryConversationStore
from app.chat.ollama_client import OllamaClient
from app.chat.schemas import ChatMessage


class ConversationNotFoundError(Exception):
    """The requested conversation does not exist in the current process."""


@dataclass(frozen=True)
class ChatResult:
    conversation_id: UUID
    response: str
    model: str


class ChatService:
    """Coordinates conversation state and calls to the language model."""

    def __init__(
        self,
        conversation_store: InMemoryConversationStore,
        ollama_client: OllamaClient,
        model_name: str,
    ) -> None:
        self._conversation_store = conversation_store
        self._ollama_client = ollama_client
        self._model_name = model_name

    async def send_message(
        self,
        conversation_id: UUID | None,
        message: str,
    ) -> ChatResult:
        if conversation_id is None:
            conversation_id = self._conversation_store.create_conversation()
            history: list[ChatMessage] = []
        else:
            stored_messages = self._conversation_store.get_messages(conversation_id)
            if stored_messages is None:
                raise ConversationNotFoundError
            history = stored_messages

        user_message = ChatMessage(role="user", content=message)
        messages = [*history, user_message]
        answer = await self._ollama_client.chat(messages)

        assistant_message = ChatMessage(role="assistant", content=answer)
        self._conversation_store.append_turn(
            conversation_id,
            user_message,
            assistant_message,
        )

        return ChatResult(
            conversation_id=conversation_id,
            response=answer,
            model=self._model_name,
        )
