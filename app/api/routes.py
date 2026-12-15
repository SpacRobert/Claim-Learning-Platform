from fastapi import APIRouter, HTTPException, Request, Response, status

from app.domain.models import (
    ClaimCreate,
    ClaimRecord,
    ClaimStatusUpdate,
    PolicySummary,
)
from app.services.claims import ClaimsService
from app.services.repository import ClaimsRepository

router = APIRouter(prefix="/api")


def get_service(request: Request) -> ClaimsService:
    repository: ClaimsRepository = request.app.state.repository
    return ClaimsService(repository)


@router.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}


@router.get("/policies/{policy_number}", response_model=PolicySummary)
def get_policy(policy_number: str, request: Request) -> PolicySummary:
    policy = get_service(request).repository.get_policy(policy_number)
    if policy is None:
        raise HTTPException(status_code=404, detail="Polița demo nu a fost găsită.")
    return policy


@router.post(
    "/claims",
    response_model=ClaimRecord,
    status_code=status.HTTP_201_CREATED,
)
def notify_claim(payload: ClaimCreate, request: Request, response: Response) -> ClaimRecord:
    claim = get_service(request).notify_claim(payload)
    response.headers["Location"] = f"/api/claims/{claim.claim_id}"
    return claim


@router.get("/claims", response_model=list[ClaimRecord])
def list_claims(request: Request) -> list[ClaimRecord]:
    return get_service(request).repository.list_claims()


@router.get("/claims/{claim_id}", response_model=ClaimRecord)
def get_claim(claim_id: str, request: Request) -> ClaimRecord:
    claim = get_service(request).repository.get_claim(claim_id)
    if claim is None:
        raise HTTPException(status_code=404, detail="Dosarul nu a fost găsit.")
    return claim


@router.patch("/claims/{claim_id}/status", response_model=ClaimRecord)
def update_claim_status(
    claim_id: str, payload: ClaimStatusUpdate, request: Request
) -> ClaimRecord:
    return get_service(request).update_status(claim_id, payload)

