# Claims Learning Platform

An educational, interview-focused project for learning how insurance claims workflows work and how to build a secure, agent-enabled application around them.

The project is inspired by publicly available information about the customer-facing claims process at UNIQA Romania. It is an independent learning project, is not affiliated with UNIQA, and uses synthetic data only. It does not reproduce UNIQA's internal systems or claim-handling procedures.

> **Project status:** Java claim intake, PostgreSQL persistence, and local document intake are implemented. Requests currently run without authentication so we can build and learn the AI flow first. Keycloak and API security are deferred until after the AI/MCP implementation.

## What the application will do

The first use case is a guided notification and tracking workflow for a fictional CASCO claim. A customer will be able to describe an incident, submit a claim notification, see the status, and ask questions about the next steps. An adjuster will be able to review the claim, request missing documents, and update its workflow status.

The AI assistant will help collect and organize information, retrieve relevant passages from approved reference documents, and prepare a draft for review. It will not decide whether a claim is covered, determine fault, calculate or approve compensation, or close a claim without an authorized human.

The project is designed to teach both the insurance domain and the engineering foundations behind an enterprise AI platform: domain APIs, identity, authorization, orchestration, RAG, MCP, evaluation, and operational concerns.

## Insurance process in scope

The initial learning scope is the customer-facing part of a CASCO claim:

1. The insured reports an incident and identifies the relevant policy.
2. The application collects the incident details and contact information.
3. The application records a claim notification and returns a reference number.
4. The customer is guided to provide documents or information needed for the next step.
5. An adjuster reviews the information, requests more documents, or moves the claim through the review process.
6. The customer can check the current status and receive explanations grounded in the selected documents.

This is a simplified educational workflow. Public UNIQA material describes customer notification channels, document examples, and inspection steps; exact requirements depend on the product, policy wording, and circumstances. The application will keep source-backed facts separate from demo assumptions. [UNIQA Romania: what to do in case of a claim](https://www.uniqa.ro/daune)

## Example request flow

1. The customer signs in through Keycloak using OpenID Connect.
2. The frontend calls the Java Claims API for normal claim and policy screens, using a user access token intended for `claims-api`.
3. For an AI-assisted conversation, the frontend calls the Python Agent API using a user access token intended for `agent-api`.
4. Python validates the user token and runs a LangGraph workflow. LangChain integrations connect the workflow to Ollama, retrieval, and typed tool adapters.
5. When the workflow needs a Java business operation, Python asks Keycloak for a token exchange. The exchanged token is targeted to `claims-mcp` and requests only the scopes required by that MCP tool.
6. Python calls the Java MCP endpoint over Streamable HTTP. Java validates the exchanged token and independently enforces user permissions and claim ownership.
7. Java routes both REST and MCP requests through the same domain services and writes operational policy and claim data to PostgreSQL.
8. The workflow can pause for an adjuster to review a draft or make a decision. The model never receives credentials or authorization secrets.

For user-triggered operations, the exchanged token must retain the authenticated user's authorization context. Background jobs without a user use a separate, least-privilege service account. Token exchange narrows the target audience and requested scopes; Java still performs resource-level authorization for every operation.

## Architecture

![Claims Learning Platform architecture](claims-platform-architecture.svg)

### Service responsibilities

| Component | Responsibility |
| --- | --- |
| Angular frontend | Customer claim-intake and status screens; adjuster review screens; sends identity tokens only to the API they are intended for. |
| Keycloak | Local identity provider; OIDC login, roles, service clients, and scoped token exchange. |
| Java Claims API | Source of truth for policies, claim records, workflow rules, authorization, and audit events. Exposes REST endpoints and an MCP server over the same application services. |
| Python Agent API | Authenticated entry point for AI features; runs LangGraph workflows and invokes only registered, validated tools. |
| LangGraph | Stateful orchestration, workflow branching, retries, and human-review pauses. |
| LangChain | Integrations for chat models, embeddings, retrieval, and typed tool adapters. |
| Ollama | Runs the selected local language and embedding models. Model names are configuration, so they can be evaluated independently. |
| PostgreSQL | Stores synthetic operational policy and claim data. Java owns access to these tables. |
| pgvector | Planned store for a separate, versioned knowledge index; Python retrieval access will use a separate schema/database role from operational data. |

The MCP server is an adapter to existing Java domain services. It will not contain a second implementation of business rules or provide direct database access to the model. REST remains the application API for the frontend and other conventional clients; MCP provides a model-facing contract for selected tools.

## Technology choices

| Area | Planned technology | Why it is included |
| --- | --- | --- |
| Frontend | Angular, TypeScript | Build customer and adjuster workflows as a typed single-page application. |
| Domain backend | Java 21+, Spring Boot, Spring Security | Build a maintainable REST API, domain services, authorization, persistence, and Java MCP server. |
| AI/orchestration backend | Python 3.11+, FastAPI, LangGraph, LangChain | Keep model integrations and stateful AI workflow separate from insurance business rules. |
| Local models | Ollama | Run chat and embedding models locally without an Azure dependency. |
| Operational database | PostgreSQL, Flyway | Persist policies, claims, review events, and schema migrations. |
| Knowledge retrieval | PostgreSQL with pgvector | Keep the first RAG index local and use vector search without adding a separate database product. |
| Tool protocol | MCP Java server and Python MCP client | Define and exercise versioned, validated model-facing tool contracts. |
| Identity | Keycloak | Practice OIDC, roles, service accounts, and audience/scope-aware token exchange. |
| Local environment | Docker Compose | Start application services, PostgreSQL, and Keycloak reproducibly. Ollama may run on the host if that is more practical for local hardware. |
| Quality and telemetry | JUnit, pytest, integration tests, OpenTelemetry | Verify API behavior, authorization, workflow outcomes, and operational traces. |

We will pin compatible library versions when implementing each milestone. The MCP and Spring AI integration evolves quickly, so the exact Spring MCP starter and protocol mode will be chosen against the current official documentation at that point. [Spring AI MCP reference](https://docs.spring.io/spring-ai-mcp/reference/overview.html)

## Security principles

- Keycloak is the identity provider. Frontend login uses OIDC Authorization Code with PKCE.
- Java and Python validate issuer, signature, expiration, audience, and relevant scopes or roles.
- Python exchanges a validated user token for a narrowly scoped token addressed to Java MCP when it invokes a user-authorized tool. It does not substitute a generic service account for the user's identity.
- Java is the final authority for claim ownership and all business authorization. A prompt, a model-generated argument, and an MCP tool description are not security controls.
- The model never receives access tokens, client secrets, database credentials, or other secrets.
- Tokens and sensitive personal data are excluded from prompts, persisted graph state, and routine logs.
- Retrieved documents are treated as untrusted input. Tool names are allow-listed, arguments are schema-validated, and consequential steps require an authorized human.
- Docker databases stay on internal networks. Local secrets are kept out of Git; committed configuration contains placeholders only.
- All customer, policy, and claim records are fictional. The initial prototype is not suitable for real customer data or production claim decisions.

Keycloak supports standard token exchange for issuing an internal token targeted at another client. The exchange requester must be configured as a confidential client, and the subject token must be valid for that requester. We will avoid the deprecated legacy token-exchange flow. [Keycloak token exchange](https://www.keycloak.org/securing-apps/token-exchange) · [OAuth 2.0 Token Exchange, RFC 8693](https://www.rfc-editor.org/rfc/rfc8693.html)

## Repository layout

```text
Claims_Learning_Platform/
├── apps/
│   ├── claims-api-java/          # Spring Boot domain API shell
│   ├── agent-api-python/         # FastAPI AI service shell
│   └── frontend-angular/         # Angular and TypeScript UI shell
├── docs/
│   ├── domain/                   # Process map, glossary, assumptions
│   ├── architecture/             # Decisions and security model
│   └── diagrams/                 # Architecture source and SVG
├── infra/                        # Local infrastructure added in later tasks
├── .gitignore
└── README.md
```

## Run the project shells

### Java API

Copy `.env.example` to `.env` in the repository root and set `DB_PASSWORD`. Start PostgreSQL:

```bash
docker compose --env-file .env -f apps/claims-api-java/compose.yml up -d
```

Start the API from IntelliJ after setting `DB_PASSWORD` in the run configuration, or from a terminal:

```bash
cd apps/claims-api-java
export DB_PASSWORD="$(grep '^DB_PASSWORD=' ../../.env | cut -d= -f2-)"
mvn spring-boot:run
```

The Java API listens on `http://localhost:8081`. Its claim and document endpoints currently accept requests without an Authorization header. All callers share the local demo data; there is no user-level access isolation in this stage. Use synthetic data only.

### Python API

```bash
cd apps/agent-api-python
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -e '.[dev]'
uvicorn app.main:app --reload --port 8000
```

The Python service exposes `GET /health` and `POST /api/v1/chat`. The chat endpoint calls a local Ollama model directly; configure it with `OLLAMA_BASE_URL`, `OLLAMA_MODEL`, and `OLLAMA_TIMEOUT_SECONDS`. Authentication is not enabled in this learning stage.

### Angular frontend

```bash
cd apps/frontend-angular
npm ci
npm start
```

The Angular development server starts on port `4200`.

PostgreSQL runs locally in Docker. Keycloak, MCP, RAG, and authentication are introduced in later steps. Ollama must be running locally for the chat endpoint.

## Learning roadmap

1. **Insurance domain:** map the customer-facing CASCO claim process, actors, terms, documents, and known unknowns.
2. **Requirements and architecture:** document user stories, domain model, claim lifecycle, API contracts, and trust boundaries.
3. **Java backend:** initial claim intake, validation, PostgreSQL persistence, migrations, and local document upload are implemented; expand the workflow and add tests in follow-up tasks.
4. **Identity and security:** configure Keycloak, secure Java endpoints, and validate tokens in Python after the AI/MCP flow is in place.
5. **MCP:** expose a small set of Java tools through shared domain services and test authorization on every tool call.
6. **Python workflow:** connect FastAPI to Ollama and implement a deterministic LangGraph workflow before adding model decisions.
7. **RAG:** ingest selected public reference documents, version them, retrieve relevant passages, and return source citations.
8. **Human review and resilience:** persist workflow state, pause for review, handle retries and errors, and audit transitions.
9. **Frontend and operations:** build customer and adjuster screens, Docker Compose, evaluation datasets, tracing, and a portfolio walkthrough.

## Public references

- [UNIQA Romania claims information](https://www.uniqa.ro/daune)
- [UNIQA UNICASA policy terms](https://www.uniqa.ro/sites/default/files/2025-06/Conditii_specifice_de_asigurare_UNICASA_V6_05.2025.pdf)
- [Keycloak: OpenID Connect and securing applications](https://www.keycloak.org/securing-apps/overview)
- [Keycloak: token exchange](https://www.keycloak.org/securing-apps/token-exchange)
- [Spring AI MCP reference](https://docs.spring.io/spring-ai-mcp/reference/overview.html)
- [LangGraph persistence](https://langchain-ai.github.io/langgraph/concepts/persistence/)
- [OAuth 2.0 Token Exchange, RFC 8693](https://www.rfc-editor.org/rfc/rfc8693.html)
- [Model Context Protocol](https://modelcontextprotocol.io/)

## Run from IntelliJ IDEA

Open the repository root (`Claims_Learning_Platform`) in IntelliJ IDEA. The shared run configurations in `.run/` provide three entries in the Run selector:

- **Claims API Java** — runs `spring-boot:run` from `apps/claims-api-java` using the Maven project and a configured JDK 21+.
- **Agent API Python** — runs Uvicorn from `apps/agent-api-python` on port `8000`. Create the app's `.venv` and install its dependencies first, following the Python steps above. If IntelliJ asks for a Python interpreter, select `apps/agent-api-python/.venv/bin/python`.
- **Frontend Angular** — runs the `start` npm script from `apps/frontend-angular` on port `4200`. Install dependencies there with `npm ci` first.

The Java and Angular configurations are shared with Git. The Python configuration points to the local virtual environment, which remains ignored by Git; after cloning, create it using the documented Python setup steps before running it.
