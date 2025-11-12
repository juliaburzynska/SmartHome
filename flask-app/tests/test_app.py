import json
from unittest.mock import patch

import pytest
from sqlalchemy import create_engine

from app import app
import app as app_module
import models

@pytest.fixture
def client():
    app.config['TESTING'] = True

    test_engine = create_engine('sqlite:///:memory:', echo=False)

    original_engine = models.engine
    models.engine = test_engine

    models.Base.metadata.create_all(bind=test_engine)

    original_device_types = app_module.DEVICE_TYPES

    with app.test_client() as client:
        yield client

    models.Base.metadata.drop_all(bind=test_engine)
    models.engine = original_engine
    app_module.DEVICE_TYPES = original_device_types


@pytest.fixture
def sample_device_types():
    return {
        "light": {"default_state": {"type": "light", "isOn": False}},
        "thermostat": {
            "default_state": {"type": "thermostat", "isOn": False, "targetTemperature": 21, "isHeating": False}}
    }


def test_add_new_device_success(client, sample_device_types):
    app_module.DEVICE_TYPES = sample_device_types

    payload = {
        "name": "Light",
        "room": "Kitchen",
        "type": "light"
    }

    response = client.post("/addnewdevice", json=payload)
    assert response.status_code == 201
    data = json.loads(response.data)
    assert data["name"] == "Light"
    assert data["room"] == "Kitchen"
    assert data["type"] == "light"
    assert data["state"]["isOn"] is False


def test_add_new_device_missing_field(client, sample_device_types):
    app_module.DEVICE_TYPES = sample_device_types

    payload = {"name": "Bedroom Light", "room": "Bedroom"}
    response = client.post("/addnewdevice", json=payload)
    assert response.status_code == 400
    assert "Missing" in json.loads(response.data)["error"]


def test_add_new_device_unsupported_device_type(client, sample_device_types):
    app_module.DEVICE_TYPES = sample_device_types

    payload = {
        "name": "Fake Device",
        "room": "Hall",
        "type": "nonexistent"
    }
    response = client.post("/addnewdevice", json=payload)
    assert response.status_code == 400
    assert "Unsupported device type" in json.loads(response.data)["error"]


def test_add_duplicate_device(client, sample_device_types):
    app_module.DEVICE_TYPES = sample_device_types

    payload = {"name": "Lamp", "room": "Living Room", "type": "light"}
    resp1 = client.post("/addnewdevice", json=payload)
    assert resp1.status_code == 201

    resp2 = client.post("/addnewdevice", json=payload)
    assert resp2.status_code == 409
    assert "already exists" in json.loads(resp2.data)["error"]


def test_get_actual_states_empty(client):
    response = client.get("/actualstates")
    assert response.status_code == 200
    assert json.loads(response.data) == []


def test_get_actual_states_with_devices(client, sample_device_types):
    app_module.DEVICE_TYPES = sample_device_types

    client.post("/addnewdevice", json={"name": "AC", "room": "Bedroom", "type": "thermostat"})
    client.post("/addnewdevice", json={"name": "Desk Lamp", "room": "Office", "type": "light"})

    response = client.get("/actualstates")
    assert response.status_code == 200
    devices = json.loads(response.data)
    assert len(devices) == 2
    names = {d["name"] for d in devices}
    assert names == {"AC", "Desk Lamp"}
    ac = next(d for d in devices if d["name"] == "AC")
    assert ac["state"]["targetTemperature"] == 21
    assert ac["state"]["isHeating"] == False

@patch("app.get_all_devices", side_effect=Exception("DB error"))
def test_get_actual_states_exception(mock_get, client):
    resp = client.get("/actualstates")
    data = json.loads(resp.data)
    assert resp.status_code == 500
    assert "DB error" in data["error"]

def add_test_device(client, sample_device_types):
    app_module.DEVICE_TYPES = sample_device_types
    client.post("/addnewdevice", json={"name": "TV", "room": "Living Room", "type": "light"})

@patch("app.ollama_client.chat")
def test_recognize_llm_markdown_json(mock_chat, client, sample_device_types):
    add_test_device(client, sample_device_types)

    llm_output = """```json
{
  "action": "update_state",
  "device": {"name": "TV", "room": "Living Room"},
  "new_state": {"isOn": true}
}
```"""

    mock_chat.return_value = {"message": {"content": llm_output}}

    resp = client.post("/recognize", json={"command": "Włącz TV"})
    data = json.loads(resp.data)

    assert resp.status_code == 200
    assert data["state"]["isOn"] is True



@patch("app.ollama_client.chat")
def test_recognize_unknown_action(mock_chat, client):
    mock_chat.return_value = {
        "message": {"content": json.dumps({"action": "unknown", "reason": "nie rozpoznano"})}
    }

    resp = client.post("/recognize", json={"command": "coś niezrozumiałego"})
    data = json.loads(resp.data)

    assert resp.status_code == 200
    assert data["action"] == "unknown"
    assert "reason" in data


@patch("app.ollama_client.chat")
def test_recognize_empty_command(mock_chat, client):
    resp = client.post("/recognize", json={"command": " "})
    assert resp.status_code == 400
    assert "Empty command" in json.loads(resp.data)["error"]
    mock_chat.assert_not_called()


@patch("app.ollama_client.chat")
def test_recognize_invalid_json_from_llm(mock_chat, client, sample_device_types):
    add_test_device(client, sample_device_types)

    mock_chat.return_value = {"message": {"content": "niepoprawny_json"}}

    resp = client.post("/recognize", json={"command": "Włącz światło"})
    assert resp.status_code == 500
    assert "Invalid JSON" in json.loads(resp.data)["error"]


@patch("app.ollama_client.chat")
def test_recognize_invalid_structure(mock_chat, client, sample_device_types):
    add_test_device(client, sample_device_types)

    mock_chat.return_value = {"message": {"content": json.dumps({"action": "update_state"})}}

    resp = client.post("/recognize", json={"command": "Włącz coś"})
    data = json.loads(resp.data)
    assert resp.status_code == 500
    assert "Invalid structure" in data["error"]


@patch("app.ollama_client.chat")
def test_recognize_invalid_state_key(mock_chat, client, sample_device_types):
    add_test_device(client, sample_device_types)

    mock_chat.return_value = {
        "message": {
            "content": json.dumps({
                "action": "update_state",
                "device": {"name": "TV", "room": "Living Room"},
                "new_state": {"invalidKey": 123}
            })
        }
    }

    resp = client.post("/recognize", json={"command": "Zmień kolor TV"})
    data = json.loads(resp.data)

    assert resp.status_code == 400
    assert "Invalid state keys" in data["error"]


@patch("app.ollama_client.chat")
def test_recognize_change_stateType(mock_chat, client, sample_device_types):
    add_test_device(client, sample_device_types)

    mock_chat.return_value = {
        "message": {
            "content": json.dumps({
                "action": "update_state",
                "device": {"name": "TV", "room": "Living Room"},
                "new_state": {"stateType": "thermostat"}
            })
        }
    }

    resp = client.post("/recognize", json={"command": "Zmień typ TV"})
    data = json.loads(resp.data)

    assert resp.status_code == 400
    assert "not allowed" in data["error"]


@patch("app.ollama_client.chat")
def test_recognize_device_not_found(mock_chat, client):
    mock_chat.return_value = {
        "message": {
            "content": json.dumps({
                "action": "update_state",
                "device": {"name": "TV", "room": "Kitchen"},
                "new_state": {"isOn": True}
            })
        }
    }

    resp = client.post("/recognize", json={"command": "Włącz TV w kuchni"})
    data = json.loads(resp.data)

    assert resp.status_code == 400
    assert "not found" in data["error"]

@patch("app.ollama_client.chat", side_effect=Exception("connection error"))
def test_recognize_llm_request_fails(mock_chat, client):
    resp = client.post("/recognize", json={"command": "Włącz TV"})
    data = json.loads(resp.data)

    assert resp.status_code == 500
    assert "LLM request failed" in data["error"]



