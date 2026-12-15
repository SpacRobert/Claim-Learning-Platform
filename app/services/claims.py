from datetime import date

from fastapi import HTTPException

from app.domain.models import ClaimCreate, ClaimRecord, ClaimStatus, ClaimStatusUpdate
from app.services.repository import ClaimsRepository


class ClaimsService:
    def __init__(self, repository: ClaimsRepository) -> None:
        self.repository = repository

    def notify_claim(self, payload: ClaimCreate) -> ClaimRecord:
        policy = self.repository.get_policy(payload.policy_number)
        if policy is None:
            raise HTTPException(status_code=404, detail="Polița demo nu a fost găsită.")

        if payload.event_date > date.today():
            raise HTTPException(status_code=422, detail="Data evenimentului nu poate fi în viitor.")

        # This is an intake consistency check only. It does not determine coverage or eligibility.
        if not (policy.start_date <= payload.event_date <= policy.end_date):
            raise HTTPException(
                status_code=422,
                detail="Data evenimentului este în afara perioadei poliței demo.",
            )

        claim = ClaimRecord(
            policy_number=payload.policy_number,
            contact_email=payload.contact_email,
            event_date=payload.event_date,
            event_description=payload.event_description,
            event_location=payload.event_location,
        )
        return self.repository.create_claim(claim)

    def update_status(self, claim_id: str, update: ClaimStatusUpdate) -> ClaimRecord:
        current = self.repository.get_claim(claim_id)
        if current is None:
            raise HTTPException(status_code=404, detail="Dosarul nu a fost găsit.")
        if current.status == ClaimStatus.CLOSED:
            raise HTTPException(status_code=409, detail="Dosarul închis nu mai poate fi actualizat.")
        result = self.repository.update_claim_status(claim_id, update.status, update.review_note)
        assert result is not None
        return result

