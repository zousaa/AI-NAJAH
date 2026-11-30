import pytest
from fastapi.testclient import TestClient

from app.main import app
from app.verify import UnsafeExpression, equivalent, parse_safely

client = TestClient(app)


def test_equivalent_forms_are_accepted():
    assert equivalent("2*(x+1)", "2x+2")
    assert equivalent("(x+1)^2", "x^2 + 2x + 1")
    assert equivalent("1/2", "0,5")


def test_different_answers_are_rejected():
    assert not equivalent("2x+2", "2x+1")


@pytest.mark.parametrize("payload", ["__import__('os')", "x.__class__", "lambda: 1", "open(1)"])
def test_unsafe_input_is_refused(payload):
    with pytest.raises(UnsafeExpression):
        parse_safely(payload)


def test_endpoint():
    response = client.post("/v1/verify/equivalence", json={"expected": "R*C", "candidate": "C*R"})
    assert response.json() == {"equivalent": True}
    bad = client.post("/v1/verify/equivalence", json={"expected": "x", "candidate": "__import__('os')"})
    assert bad.status_code == 422
