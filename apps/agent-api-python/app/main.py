from fastapi import FastAPI

from app.chat.router import router as chat_router

app = FastAPI(
    title="Claims Agent API",
    description="Python API for the Claims Learning Platform AI features.",
    version="0.2.0",
)

app.include_router(chat_router)

@app.get("/health", tags=["operations"])
def health() -> dict[str, str]:
    return {"status": "ok", "service": "agent-api-python"}
