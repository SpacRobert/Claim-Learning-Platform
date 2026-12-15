CREATE TABLE claims (
    id UUID PRIMARY KEY,
    claim_reference VARCHAR(20) NOT NULL UNIQUE,
    policy_number VARCHAR(50) NOT NULL,
    claimant_name VARCHAR(150) NOT NULL,
    claim_type VARCHAR(30) NOT NULL,
    incident_date DATE NOT NULL,
    incident_description VARCHAR(2000) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_claims_policy_number ON claims (policy_number);
CREATE INDEX idx_claims_created_at ON claims (created_at DESC);
CREATE TABLE claim_documents (
    id UUID PRIMARY KEY,
    claim_id UUID NOT NULL REFERENCES claims (id) ON DELETE CASCADE,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL CHECK (size_bytes > 0 AND size_bytes <= 10485760),
    sha256 CHAR(64) NOT NULL,
    storage_key VARCHAR(100) NOT NULL UNIQUE,
    uploaded_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_claim_documents_claim_id ON claim_documents (claim_id);
