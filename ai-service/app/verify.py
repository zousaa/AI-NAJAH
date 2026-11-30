"""Vérification symbolique des réponses et des calculs produits par le LLM (SymPy).

Les expressions viennent d'élèves ou du modèle : elles sont filtrées par une liste blanche
de caractères avant tout analyse, car le parseur SymPy évalue du code Python.
"""

from __future__ import annotations

import re

import sympy
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field
from sympy.parsing.sympy_parser import (
    convert_xor,
    implicit_multiplication_application,
    parse_expr,
    standard_transformations,
)

MAX_LENGTH = 200
# Lettres, chiffres, espaces, opérateurs et parenthèses ; pas de « _ » ni de « . » isolé hors nombres,
# ce qui bloque l'accès aux attributs Python (__class__, etc.).
ALLOWED = re.compile(r"^[0-9a-zA-Z\s+\-*/^().,=]+$")
FORBIDDEN_WORDS = re.compile(r"\b(lambda|import|exec|eval|open|os|sys)\b", re.IGNORECASE)
TRANSFORMATIONS = standard_transformations + (implicit_multiplication_application, convert_xor)
SAFE_NAMES = {name: getattr(sympy, name) for name in ("sqrt", "exp", "ln", "log", "sin", "cos", "tan", "pi", "E")}

router = APIRouter(prefix="/v1/verify", tags=["verify"])


class UnsafeExpression(ValueError):
    pass


def parse_safely(text: str) -> sympy.Expr:
    text = text.strip().replace(",", ".")
    if not text or len(text) > MAX_LENGTH or not ALLOWED.match(text) or FORBIDDEN_WORDS.search(text):
        raise UnsafeExpression(f"Expression refusée : {text!r}")
    if ".." in text or re.search(r"[a-zA-Z]\.", text):
        raise UnsafeExpression(f"Expression refusée : {text!r}")
    return parse_expr(text, local_dict=dict(SAFE_NAMES), transformations=TRANSFORMATIONS, evaluate=True)


def equivalent(expected: str, candidate: str) -> bool:
    """Vrai si les deux expressions sont mathématiquement égales (simplification symbolique)."""
    difference = sympy.simplify(parse_safely(expected) - parse_safely(candidate))
    return difference == 0


class EquivalenceRequest(BaseModel):
    expected: str = Field(max_length=MAX_LENGTH)
    candidate: str = Field(max_length=MAX_LENGTH)


class EquivalenceResult(BaseModel):
    equivalent: bool


@router.post("/equivalence", response_model=EquivalenceResult)
def check_equivalence(request: EquivalenceRequest) -> EquivalenceResult:
    try:
        return EquivalenceResult(equivalent=equivalent(request.expected, request.candidate))
    except (UnsafeExpression, sympy.SympifyError, SyntaxError, TypeError) as error:
        raise HTTPException(status_code=422, detail=str(error)) from error
