ALTER TABLE claims ADD COLUMN owner_subject VARCHAR(255);
UPDATE claims SET owner_subject = 'legacy-unassigned' WHERE owner_subject IS NULL;
ALTER TABLE claims ALTER COLUMN owner_subject SET NOT NULL;
CREATE INDEX idx_claims_owner_subject ON claims (owner_subject);
