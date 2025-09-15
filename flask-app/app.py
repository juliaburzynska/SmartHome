from flask import Flask, request, jsonify
import sqlite3
import json

# MK: Już na tym etapie wydzieliłbym osobną klasę do obsługi bazy danych. Po tej stronie uruchomiony ma być również model. Wydzielenie bazy ułatwi implementację potem

app = Flask(__name__)
DATABASE = 'data/smarthome.db'

with open('device_types.json', 'r') as f:
    DEVICE_TYPES = json.load(f)


def init_db():
    with sqlite3.connect(DATABASE) as conn:
        conn.execute('''
            CREATE TABLE IF NOT EXISTS devices (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                room TEXT NOT NULL,
                type TEXT NOT NULL,
                state_json TEXT NOT NULL,
                UNIQUE(name, room)
            )
        ''')
        conn.commit()


@app.route('/recognize', methods=['POST'])
def recognize():
    data = request.get_json()
    print("Received voice command:", data.get('command', ''))
    return '', 200


@app.route('/addnewdevice', methods=['POST'])
def add_new_device():
    data = request.get_json()

    if not all(k in data for k in ("name", "room", "type")):
        return jsonify({"error": "Missing name, room or type"}), 400

    name = data["name"]
    room = data["room"]
    device_type = data["type"]

    if device_type not in DEVICE_TYPES:
        return jsonify({"error": f"Unsupported device type: {device_type}"}), 400

    default_state = DEVICE_TYPES[device_type]["default_state"]

    try:
        with sqlite3.connect(DATABASE) as conn:
            cursor = conn.execute(
                'SELECT 1 FROM devices WHERE name = ? AND room = ?',
                (name, room)
            )
            if cursor.fetchone() is not None:
                return jsonify({"error": "Device with this name and room already exists"}), 409
            conn.execute(
                'INSERT INTO devices (name, room, type, state_json) VALUES (?, ?, ?, ?)',
                (name, room, device_type, json.dumps(default_state))
            )
            conn.commit()
    except sqlite3.IntegrityError:
        return jsonify({"error": "Invalid data"}), 400

    return jsonify({
        "name": name,
        "room": room,
        "type": device_type,
        "state": default_state
    }), 201


@app.route('/actualstates', methods=['GET'])
def get_actual_states():
    devices = []
    try:
        with sqlite3.connect(DATABASE) as conn:
            cursor = conn.execute('SELECT name, room, type, state_json FROM devices')
            for row in cursor:
                devices.append({
                    "name": row[0],
                    "room": row[1],
                    "type": row[2],
                    "state": json.loads(row[3])
                })
    except Exception as e:
        return jsonify({"error": str(e)}), 500

    return jsonify(devices)


if __name__ == '__main__':
    init_db()
    app.run(host='0.0.0.0', port=5000)
