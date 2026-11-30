"""Passerelle vers le LLM (ADR-002, ADR-007).

Le reste du service ne parle qu'à l'interface ``LlmGateway``. Un fournisseur réel est branché par
configuration ; en développement, ``ScriptedGateway`` répond sans appel réseau.
Règle : aucun nom, téléphone ou identifiant réel d'élève ne doit atteindre la passerelle.
"""

from __future__ import annotations

from collections.abc import Iterator
from dataclasses import dataclass
from typing import Literal, Protocol

Role = Literal["system", "user", "assistant"]


@dataclass(frozen=True)
class Message:
    role: Role
    content: str


class LlmGateway(Protocol):
    def stream(self, messages: list[Message]) -> Iterator[str]:
        """Renvoie la réponse du modèle morceau par morceau."""
        ...


class ScriptedGateway:
    """Passerelle de développement : renvoie une relance socratique générique, sans réseau."""

    def stream(self, messages: list[Message]) -> Iterator[str]:
        reply = (
            "Avant de calculer, quelle loi ou quelle définition du cours s'applique ici ? "
            "Écris-la, puis dis-moi ce que tu cherches exactement."
        )
        for word in reply.split(" "):
            yield word + " "


def get_gateway() -> LlmGateway:
    # TODO : lire la configuration et instancier le fournisseur réel (clé dans le coffre de secrets).
    return ScriptedGateway()
