from fastapi import FastAPI

app = FastAPI(
    title="Claims Agent API",
    description="Application shell for future AI orchestration features.",
    version="0.1.0",
)


@app.get("/health", tags=["operations"])
def health() -> dict[str, str]:
    return {"status": "ok", "service": "agent-api-python"}
