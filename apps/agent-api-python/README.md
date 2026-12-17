# Python Agent API

FastAPI service that will host the claims assistant orchestration. The first AI milestone accepts a message and calls a local Ollama chat model. The API now keeps conversation history in process memory and sends it with each follow-up message. History is lost when the Python service restarts. Prompts, tools, LangChain, LangGraph, MCP, and RAG are not implemented yet.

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
OLLAMA_MODEL=qwen2.5-coder:14b uvicorn app.main:app --reload --port 8000
```

## API

`GET /health` checks that the Python service is running. It does not check Ollama.

`POST /api/v1/chat` accepts a message and an optional conversation ID. Omit the ID to start a conversation:

```bash
curl -X POST http://localhost:8000/api/v1/chat \
  -H 'Content-Type: application/json' \
  -d '{"message":"I had a car accident yesterday."}'
```

Example response:

```json
{
  "conversation_id": "8c327cb9-2cb1-4d85-bb9b-dd6fd07e6c6",
  "response": "I can help you organize the information about the incident.",
  "model": "llama3:latest"
}
```

To continue the conversation, send the returned ID with the next message:

```bash
curl -X POST http://localhost:8000/api/v1/chat \
  -H 'Content-Type: application/json' \
  -d '{"conversation_id":"8c327cb9-2cb1-4d85-bb9b-dd6fd07e6c6","message":"What details should I provide about the accident?"}'
```

The server, not the client, loads and appends the conversation history. An unknown conversation ID returns `404`. The current store is in process memory: history is lost when the Python process restarts and is not shared across multiple workers. The endpoint has no authentication yet, so use synthetic questions and do not send personal data. The assistant is not grounded in insurance documents; treat its response as unverified.

## Request flow

1. FastAPI validates `conversation_id` and `message` in `ChatRequest`.
2. The route creates a conversation ID or loads the existing ordered history from `InMemoryConversationStore`.
3. The route appends the new user message to a request-local copy of the history and calls `OllamaClient`.
4. The adapter sends all those messages to Ollama using the configured model and timeout.
5. After a successful model response, the store appends the user and assistant messages as one turn.
6. FastAPI returns the conversation ID, answer, and model in `ChatResponse`.

The Ollama adapter remains separate from the API and conversation store. This keeps the HTTP contract, conversation state, and model-specific call in distinct places. History is currently unbounded and in-memory; durable storage and context-window management are later tasks.
