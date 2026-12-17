# Python Agent API

FastAPI service that will host the claims assistant orchestration. The first AI milestone is deliberately small: accept one message, call a local Ollama chat model, and return its answer. It does not yet have conversation history, prompts, tools, LangChain, LangGraph, MCP, or RAG.

## Requirements

- Python 3.11 or later
- Ollama installed and running locally
- The local `llama3:latest` model (already installed in the current development environment)

## Install and run

From this directory:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -e '.[dev]'
uvicorn app.main:app --reload --port 8000
```

The API listens at `http://localhost:8000`. Interactive docs are available at `http://localhost:8000/docs`.

### Run from PyCharm

Open the repository root (`Claims_Learning_Platform`) in PyCharm and select **Agent API Python** from the Run configuration selector. The shared configuration in `.run/Agent API Python.run.xml` uses `apps/agent-api-python/.venv/bin/python`, runs Uvicorn from the Python service directory, and sets the Ollama URL, model, and timeout. If PyCharm asks to configure a Python interpreter, add the existing interpreter at `apps/agent-api-python/.venv/bin/python`.

## Configuration

| Environment variable | Default | Purpose |
| --- | --- | --- |
| `OLLAMA_BASE_URL` | `http://localhost:11434` | Base URL of the Ollama HTTP API. |
| `OLLAMA_MODEL` | `llama3:latest` | Local chat model name already available in Ollama. |
| `OLLAMA_TIMEOUT_SECONDS` | `60` | Maximum wait for a model response; must be positive. |

The current Ollama installation also has `qwen2.5-coder:14b` and `nomic-embed-text:latest`. The chat endpoint defaults to `llama3:latest`; `nomic-embed-text:latest` is intended for the upcoming embeddings/RAG milestone. You can select the coding model for experiments by setting `OLLAMA_MODEL=qwen2.5-coder:14b`.

For example, set a different model before starting the API:

```bash
OLLAMA_MODEL=mistral uvicorn app.main:app --reload --port 8000
```

## API

`GET /health` checks that the Python service is running. It does not check Ollama.

`POST /api/v1/chat` accepts one message and returns the model response:

```bash
curl -X POST http://localhost:8000/api/v1/chat \
  -H 'Content-Type: application/json' \
  -d '{"message":"What information is usually needed to report a car insurance claim?"}'
```

Example response:

```json
{
  "response": "The insurer may ask for details about the incident, the vehicle, and supporting documents. Check the applicable policy instructions.",
  "model": "llama3:latest"
}
```

The assistant is not grounded in insurance documents yet. Treat its answer as an unverified model response. This endpoint uses synthetic learning questions only and must not be used for real claim decisions or personal data.

## Request flow

1. FastAPI validates the JSON body using `ChatRequest`.
2. The chat route calls the small `OllamaClient` adapter.
3. The adapter sends a non-streaming `POST /api/chat` request to Ollama using the configured model and timeout.
4. The route maps connection, timeout, and invalid-response errors to HTTP `503`, `504`, and `502` respectively.
5. FastAPI serializes the `ChatResponse` DTO as JSON.

The Ollama adapter is kept behind a small boundary so that a later milestone can replace the direct call with LangChain without changing the HTTP request contract. This first step intentionally has no LangChain or LangGraph so the HTTP integration and error paths are understandable on their own.
