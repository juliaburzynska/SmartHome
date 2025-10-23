import json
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
    print("Response status:", response.status_code)
    print("Response data:", response.data)  # 👈 to pokaże błąd!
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


def test_recognize_endpoint(client):
    response = client.post("/recognize", json={"command": "Turn on the light"})
    assert response.status_code == 200
