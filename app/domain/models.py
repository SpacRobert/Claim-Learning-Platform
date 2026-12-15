from datetime import date, datetime, timezone
from enum import StrEnum
from uuid import uuid4

from pydantic import BaseModel, ConfigDict, Field


class ClaimStatus(StrEnum):
    RECEIVED = "RECEIVED"
    NEEDS_DOCUMENTS = "NEEDS_DOCUMENTS"
    UNDER_REVIEW = "UNDER_REVIEW"
    AWAITING_HUMAN_REVIEW = "AWAITING_HUMAN_REVIEW"
    CLOSED = "CLOSED"


class ClaimCreate(BaseModel):
    policy_number: str = Field(min_length=5, max_length=40, pattern=r"^[A-Za-z0-9-]+$")
    contact_email: str = Field(min_length=5, max_length=254)
    event_date: date
    event_description: str = Field(min_length=20, max_length=3000)
    event_location: str = Field(min_length=3, max_length=200)


class ClaimRecord(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    claim_id: str = Field(default_factory=lambda: f"CLM-{uuid4().hex[:12].upper()}")
    policy_number: str
    contact_email: str
    event_date: date
    event_description: str
    event_location: str
    status: ClaimStatus = ClaimStatus.AWAITING_HUMAN_REVIEW
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    review_note: str = "Dosarul este în așteptarea verificării de către un operator."


class ClaimStatusUpdate(BaseModel):
    status: ClaimStatus
    review_note: str = Field(min_length=3, max_length=1000)


class PolicySummary(BaseModel):
    policy_number: str
    product: str
    start_date: date
    end_date: date
    status: str


class ErrorResponse(BaseModel):
    detail: str

