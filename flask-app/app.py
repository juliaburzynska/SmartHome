from flask import Flask, request, jsonify
import json
from models import init_db, add_device, get_all_devices

app = Flask(__name__)

with open("device_types.json", "r") as f:
    DEVICE_TYPES = json.load(f)

@app.route('/recognize', methods=['POST'])
def recognize():
    data = request.get_json()
    print("Received voice command:", data.get('command', ''))
    return '', 200

@app.route("/addnewdevice", methods=["POST"])
def add_new_device():
    data = request.get_json()

    if not all(k in data for k in ("name", "room", "type")):
        return jsonify({"error": "Missing name, room or type"}), 400

    name, room, device_type = data["name"], data["room"], data["type"]

    if device_type not in DEVICE_TYPES:
        return jsonify({"error": f"Unsupported device type: {device_type}"}), 400

    default_state = DEVICE_TYPES[device_type]["default_state"]

    try:
        device = add_device(name, room, device_type, default_state)
        if device is None:
            return jsonify({"error": "Device with this name and room already exists"}), 409
    except Exception as e:
        return jsonify({"error": "Invalid data"}), 400

    return jsonify(device), 201


@app.route("/actualstates", methods=["GET"])
def get_actual_states():
    try:
        devices = get_all_devices()
        return jsonify(devices)
    except Exception as e:
        return jsonify({"error": str(e)}), 500


if __name__ == "__main__":
    init_db()
    app.run(host="0.0.0.0", port=5000)

