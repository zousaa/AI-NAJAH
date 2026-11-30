from fastapi.testclient import TestClient

from app.main import app
from app.tutor import TutorTurn, build_messages, effective_hint_level

client = TestClient(app)

VALID = {
    "student_ref": "stu_0123456789abcdef",
    "level": "2BAC-PC",
    "skill_code": "2BAC-PC-PHY-RC-03",
    "attempts": 1,
    "hint_level": 0,
    "message": "Je ne sais pas par où commencer",
}


def test_health():
    assert client.get("/health").json() == {"status": "ok"}


def test_turn_streams_server_sent_events():
    response = client.post("/v1/tutor/turn", json=VALID)
    assert response.status_code == 200
    assert response.headers["content-type"].startswith("text/event-stream")
    assert "event: meta" in response.text
    assert "event: done" in response.text


def test_rejects_real_student_identity():
    response = client.post("/v1/tutor/turn", json={**VALID, "student_ref": "Yasmine Bennani"})
    assert response.status_code == 422


def test_full_solution_is_held_back_before_three_attempts():
    early = TutorTurn(**{**VALID, "hint_level": 3, "attempts": 2})
    late = TutorTurn(**{**VALID, "hint_level": 3, "attempts": 3})
    assert effective_hint_level(early) == 2
    assert effective_hint_level(late) == 3


def test_system_prompt_carries_skill_and_rules():
    system = build_messages(TutorTurn(**VALID))[0].content
    assert "2BAC-PC-PHY-RC-03" in system
    assert "3 tentatives" in system
