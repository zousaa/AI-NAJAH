"""Calibrage nocturne des paramètres BKT par compétence avec pyBKT (ADR-013).

Entrée : réponses des élèves (une ligne par réponse, dans l'ordre chronologique).
Sortie : paramètres écrits dans la table bkt_parameters, lus par le module learning du backend.
Nécessite l'extra « calibration » : pip install -e ".[calibration]".
"""

from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True)
class SkillParams:
    skill_code: str
    p_init: float
    p_learn: float
    p_slip: float
    p_guess: float


def fit_parameters(attempts, seed: int = 42) -> list[SkillParams]:
    """Estime les paramètres BKT de chaque compétence.

    ``attempts`` est un DataFrame pandas avec les colonnes :
    ``order_id`` (ordre chronologique), ``user_id`` (pseudonyme), ``skill_name`` (code compétence),
    ``correct`` (0 ou 1).
    """
    from pyBKT.models import Model  # import tardif : dépendance optionnelle

    model = Model(seed=seed, num_fits=5)
    model.fit(data=attempts)
    table = model.params().reset_index()

    results: list[SkillParams] = []
    for skill, rows in table.groupby("skill"):
        values = {param: float(group["value"].iloc[0]) for param, group in rows.groupby("param")}
        results.append(
            SkillParams(
                skill_code=str(skill),
                p_init=values["prior"],
                p_learn=values["learns"],
                p_slip=values["slips"],
                p_guess=values["guesses"],
            )
        )
    return results
