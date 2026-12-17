from pydantic import BaseModel, Field, field_validator


class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=4_000)

    @field_validator("message")
    @classmethod
    def message_must_contain_text(cls, value: str) -> str:
        message = value.strip()
        if not message:
            raise ValueError("message must contain non-whitespace characters")
        return message


class ChatResponse(BaseModel):
    response: str
    model: str
