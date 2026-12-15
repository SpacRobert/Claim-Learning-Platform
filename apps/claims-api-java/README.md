# Java Claims API

Spring Boot API for the educational claims intake workflow. This milestone adds PostgreSQL persistence, database migrations, claim registration, and local document intake. Authentication is intentionally not configured; use synthetic learning data only.

## Start PostgreSQL

From the repository root:

```bash
docker compose -f apps/claims-api-java/compose.yml up -d
```

The local database listens on localhost:5432. The Compose credentials are for local development only.

## Start the API

From the repository root, select Claims API Java in IntelliJ and press Run, or run:

```bash
cd apps/claims-api-java
mvn spring-boot:run
```

Flyway applies versioned schema migrations at startup. Hibernate validates the resulting schema and does not create or alter tables. Uploaded file bytes are stored under apps/claims-api-java/.local-data/documents by default; claim and document metadata are stored in PostgreSQL.

Override database settings with DB_URL, DB_USERNAME, and DB_PASSWORD. Change local file storage with CLAIM_DOCUMENTS_STORAGE_PATH.

## API

Create a claim with POST /api/v1/claims:

```http
POST /api/v1/claims
Content-Type: application/json
```

```json
{
  "policyNumber": "POLICY-DEMO-001",
  "claimantName": "Alex Example",
  "claimType": "CASCO",
  "incidentDate": "2026-12-01",
  "incidentDescription": "Synthetic example: damage to the front bumper."
}
```

The response is 201 Created with an ID, a claim reference, and status RECEIVED. This records a notification; it does not make a coverage or payment decision. Retrieve a claim with GET /api/v1/claims/{claimId}.

Upload one PDF, JPEG, or PNG file (maximum 10 MB):

```bash
curl -F "file=@damage-photo.jpg;type=image/jpeg" http://localhost:8081/api/v1/claims/{claimId}/documents
```

Read one document's metadata with GET /api/v1/claims/{claimId}/documents/{documentId}. List all document metadata with GET /api/v1/claims/{claimId}/documents. Each upload stores the file outside the database and persists its original filename, media type, byte size, SHA-256 checksum, storage key, and upload time. Raw file bytes and local storage paths are not returned by the API.

## Local data lifecycle

Stop PostgreSQL but keep data:

```bash
docker compose -f apps/claims-api-java/compose.yml down
```

Remove the local database volume only when you intentionally want to reset the learning database:

```bash
docker compose -f apps/claims-api-java/compose.yml down -v
```
