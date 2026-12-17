from uuid import UUID, uuid4

from app.chat.schemas import ChatMessage


class InMemoryConversationStore:
    """Stores ordered chat messages for the lifetime of this Python process."""

    def __init__(self) -> None:
        self._conversations: dict[UUID, list[ChatMessage]] = {}

    def create_conversation(self) -> UUID:
        conversation_id = uuid4()
        self._conversations[conversation_id] = []
        return conversation_id

    def get_messages(self, conversation_id: UUID) -> list[ChatMessage] | None:
        messages = self._conversations.get(conversation_id)
        if messages is None:
            return None
        return list(messages)

    def append_turn(
        self,
        conversation_id: UUID,
        user_message: ChatMessage,
        assistant_message: ChatMessage,
    ) -> None:
        self._conversations[conversation_id].extend([user_message, assistant_message])
