"""Tour de tuteur socratique, renvoyé en streaming (Server-Sent Events).

Le backend Java (module tutoring) fournit le contexte : compétence, étape d'indice, nombre de tentatives,
référence pseudonyme de l'élève. Ce service applique les garde-fous et appelle le LLM.
"""

from __future__ import annotations

import re
from collections.abc import Iterator
from functools import lru_cache
from importlib import resources
from typing import Annotated

import yaml
from fastapi import APIRouter, Depends
from fastapi.responses import StreamingResponse
from pydantic import BaseModel, Field, field_validator

from app.llm_gateway import LlmGateway, Message, get_gateway

MIN_ATTEMPTS_BEFORE_SOLUTION = 3
PSEUDONYM = re.compile(r"^stu_[0-9a-f]{16}$")

router = APIRouter(prefix="/v1/tutor", tags=["tutor"])


class TutorTurn(BaseModel):
    student_ref: str = Field(description="Identifiant pseudonyme, jamais le nom de l'élève")
    level: str = Field(examples=["2BAC-PC"])
    skill_code: str
    language: str = "fr"
    attempts: int = Field(ge=0)
    hint_level: int = Field(ge=0, le=3)
    context: str = Field(default="", description="Extraits du cours retrouvés par le RAG")
    message: str = Field(min_length=1, max_length=4000)

    @field_validator("student_ref")
    @classmethod
    def must_be_pseudonymous(cls, value: str) -> str:
        if not PSEUDONYM.match(value):
            raise ValueError("student_ref doit être un identifiant pseudonyme stu_<16 hex>")
        return value


@lru_cache
def load_prompt(language: str) -> dict:
    name = "socratic_fr.yaml"  # TODO : ajouter socratic_ar.yaml
    text = resources.files("app.prompts").joinpath(name).read_text(encoding="utf-8")
    return yaml.safe_load(text)


def effective_hint_level(turn: TutorTurn) -> int:
    """La solution complète (niveau 3) n'est accessible qu'après le nombre minimal de tentatives."""
    if turn.hint_level >= 3 and turn.attempts < MIN_ATTEMPTS_BEFORE_SOLUTION:
        return 2
    return turn.hint_level


def build_messages(turn: TutorTurn) -> list[Message]:
    prompt = load_prompt(turn.language)
    level = effective_hint_level(turn)
    system = prompt["system"].format(
        level=turn.level, skill_code=turn.skill_code, min_attempts=MIN_ATTEMPTS_BEFORE_SOLUTION
    )
    system += f"\nConsigne pour ce tour : {prompt['hint_levels'][level]}"
    if turn.context:
        system += f"\nExtraits du cours :\n{turn.context}"
    return [Message("system", system), Message("user", turn.message)]


def sse(chunks: Iterator[str], prompt_version: str) -> Iterator[str]:
    yield f"event: meta\ndata: {prompt_version}\n\n"
    for chunk in chunks:
        yield f"data: {chunk}\n\n"
    yield "event: done\ndata: \n\n"


@router.post("/turn")
def tutor_turn(turn: TutorTurn, gateway: Annotated[LlmGateway, Depends(get_gateway)]) -> StreamingResponse:
    messages = build_messages(turn)
    version = load_prompt(turn.language)["version"]
    return StreamingResponse(sse(gateway.stream(messages), version), media_type="text/event-stream")
