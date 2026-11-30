from fastapi import FastAPI

from app.tutor import router as tutor_router
from app.verify import router as verify_router

app = FastAPI(
    title="Najah AI service",
    version="0.1.0",
    description="Tuteur socratique, vérification des calculs, calibrage BKT. Appelé uniquement par le backend.",
)

app.include_router(tutor_router)
app.include_router(verify_router)


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}
