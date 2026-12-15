# Python Agent API

FastAPI application shell for the future AI orchestration service. Ollama, LangChain, LangGraph, MCP, and RAG are added in later tasks.

## Requirements

- Python 3.11 or later

## Install and run

From this directory:

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -e '.[dev]'
uvicorn app.main:app --reload --port 8000
```

The health endpoint is `http://localhost:8000/health`; interactive API docs are at `http://localhost:8000/docs`.

## Verify

```bash
python -m pytest
```
