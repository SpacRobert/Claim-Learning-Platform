import sqlite3
from pathlib import Path
from typing import Any

from app.domain.models import ClaimRecord, ClaimStatus, PolicySummary


DEMO_POLICY = PolicySummary(
    policy_number="UNIQA-DEMO-CASCO-001",
    product="CASCO (demo)",
    start_date="2026-01-01",
    end_date="2026-12-31",
    status="ACTIVE",
)


class ClaimsRepository:
    def __init__(self, database_path: str) -> None:
        self.database_path = database_path

    def _connect(self) -> sqlite3.Connection:
        path = Path(self.database_path)
        path.parent.mkdir(parents=True, exist_ok=True)
        connection = sqlite3.connect(path)
        connection.row_factory = sqlite3.Row
        return connection

    def initialize(self) -> None:
        with self._connect() as connection:
            connection.execute(
                """CREATE TABLE IF NOT EXISTS policies (
                    policy_number TEXT PRIMARY KEY,
                    product TEXT NOT NULL,
                    start_date TEXT NOT NULL,
                    end_date TEXT NOT NULL,
                    status TEXT NOT NULL
                )"""
            )
            connection.execute(
                """CREATE TABLE IF NOT EXISTS claims (
                    claim_id TEXT PRIMARY KEY,
                    policy_number TEXT NOT NULL,
                    contact_email TEXT NOT NULL,
                    event_date TEXT NOT NULL,
                    event_description TEXT NOT NULL,
                    event_location TEXT NOT NULL,
                    status TEXT NOT NULL,
                    created_at TEXT NOT NULL,
                    review_note TEXT NOT NULL,
                    FOREIGN KEY (policy_number) REFERENCES policies(policy_number)
                )"""
            )
            connection.execute(
                """INSERT OR IGNORE INTO policies
                   (policy_number, product, start_date, end_date, status)
                   VALUES (?, ?, ?, ?, ?)""",
                (
                    DEMO_POLICY.policy_number,
                    DEMO_POLICY.product,
                    DEMO_POLICY.start_date.isoformat(),
                    DEMO_POLICY.end_date.isoformat(),
                    DEMO_POLICY.status,
                ),
            )

    def get_policy(self, policy_number: str) -> PolicySummary | None:
        with self._connect() as connection:
            row = connection.execute(
                "SELECT * FROM policies WHERE policy_number = ?", (policy_number,)
            ).fetchone()
        return PolicySummary(**dict(row)) if row else None

    def create_claim(self, claim: ClaimRecord) -> ClaimRecord:
        with self._connect() as connection:
            connection.execute(
                """INSERT INTO claims VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                (
                    claim.claim_id,
                    claim.policy_number,
                    claim.contact_email,
                    claim.event_date.isoformat(),
                    claim.event_description,
                    claim.event_location,
                    claim.status.value,
                    claim.created_at.isoformat(),
                    claim.review_note,
                ),
            )
        return claim

    def get_claim(self, claim_id: str) -> ClaimRecord | None:
        with self._connect() as connection:
            row = connection.execute(
                "SELECT * FROM claims WHERE claim_id = ?", (claim_id,)
            ).fetchone()
        return self._claim_from_row(row) if row else None

    def list_claims(self, limit: int = 50) -> list[ClaimRecord]:
        with self._connect() as connection:
            rows = connection.execute(
                "SELECT * FROM claims ORDER BY created_at DESC LIMIT ?", (limit,)
            ).fetchall()
        return [self._claim_from_row(row) for row in rows]

    def update_claim_status(
        self, claim_id: str, status: ClaimStatus, review_note: str
    ) -> ClaimRecord | None:
        with self._connect() as connection:
            cursor = connection.execute(
                "UPDATE claims SET status = ?, review_note = ? WHERE claim_id = ?",
                (status.value, review_note, claim_id),
            )
            if cursor.rowcount == 0:
                return None
        return self.get_claim(claim_id)

    @staticmethod
    def _claim_from_row(row: Any) -> ClaimRecord:
        return ClaimRecord(**dict(row))

