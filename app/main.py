from contextlib import asynccontextmanager
from pathlib import Path

from fastapi import FastAPI
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles

from app.api.routes import router
from app.services.repository import ClaimsRepository
from app.settings import settings


@asynccontextmanager
async def lifespan(app: FastAPI):
    repository = ClaimsRepository(settings.database_path)
    repository.initialize()
    app.state.repository = repository
    yield


app = FastAPI(
    title="Claims Learning Platform",
    summary="Demonstrație educațională a unui flux de notificare a daunelor.",
    version="0.1.0",
    lifespan=lifespan,
)
app.include_router(router)
app.mount("/static", StaticFiles(directory=Path(__file__).parent / "static"), name="static")


@app.get("/", include_in_schema=False)
def home() -> FileResponse:
    return FileResponse(Path(__file__).parent / "static" / "index.html")

