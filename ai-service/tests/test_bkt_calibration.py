import random

import pytest

pd = pytest.importorskip("pandas")
pytest.importorskip("pyBKT")

from app.bkt_calibration import fit_parameters


def test_fit_returns_probabilities_per_skill():
    rng = random.Random(7)
    rows = []
    order = 0
    for student in range(60):
        known = False
        for _ in range(12):
            known = known or rng.random() < 0.2
            correct = rng.random() < (0.9 if known else 0.25)
            rows.append({"order_id": order, "user_id": f"stu_{student:016x}",
                         "skill_name": "2BAC-PC-PHY-RC-03", "correct": int(correct)})
            order += 1

    params = fit_parameters(pd.DataFrame(rows))

    assert len(params) == 1
    fitted = params[0]
    assert fitted.skill_code == "2BAC-PC-PHY-RC-03"
    for value in (fitted.p_init, fitted.p_learn, fitted.p_slip, fitted.p_guess):
        assert 0.0 <= value <= 1.0
