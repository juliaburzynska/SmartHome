from flask import Flask, request, jsonify
import json
from models import init_db, add_device, get_all_devices, update_device_state
from ollama import Client

app = Flask(__name__)

ollama_client = Client(host='http://192.168.2.101:11434')

with open("../device_types.json", "r") as f:
    DEVICE_TYPES = json.load(f)

@app.route("/recognize", methods=["POST"])
def recognize():
    data = request.get_json()
    command_text = data.get("command", "").strip()

    if not command_text:
        return jsonify({"error": "Empty command"}), 400

    devices = get_all_devices()

    llm_prompt = f"""
Jesteś asystentem systemu Smart Home. Otrzymujesz komendy głosowe po polsku lub angielsku i masz określić,
które urządzenie należy zmienić oraz jakie pole stanu ma być zmodyfikowane.

Oto wszystkie urządzenia w domu i ich aktualne stany:
{json.dumps(devices, ensure_ascii=False, indent=2)}

Polecenie użytkownika: "{command_text}"

Zwróć wyłącznie poprawny JSON w formacie:
{{
  "action": "update_state",
  "device": {{
    "name": "<nazwa urządzenia>",
    "room": "<pokój>"
  }},
  "new_state": {{
    "<istniejący_klucz_stanu>": <nowa_wartość>
  }}
}}

Zasady:
- Nie wolno zmieniać ani usuwać klucza "stateType".
- Można zmieniać wartość dla więcej niż jednego klucza stanu jednocześnie.
- Zawsze zwracaj uwagę na aktualny stan urządzenia, podany razem z listą urządzeń, nie ustawiaj takiego stanu, jaki już był.
- Można zmieniać tylko klucze, które już istnieją w stanie danego urządzenia, nie zmieniaj nazw kluczy.
- Jednocześnie możesz zmieniać stan tylko jednego urządzenia.
- Możesz zmieniać stan tylko i wyłącznie urządzeń z listy.
- Jeśli nie da się rozpoznać polecenia, zwróć:
{{ "action": "unknown", "reason": "opis dlaczego" }}
"""

    try:
        response = ollama_client.chat(model='gemma3', stream=False, messages=[
            {"role": "user", "content": llm_prompt}
        ])
        llm_output = response['message']['content'].strip()
        print("🔹 LLM response:", llm_output)
    except Exception as e:
        return jsonify({"error": f"LLM request failed: {e}"}), 500

    try:
        cleaned_output = llm_output.strip()
        if cleaned_output.startswith("```"):
            cleaned_output = cleaned_output.strip("`")
            cleaned_output = cleaned_output.replace("json", "", 1).strip()
        parsed = json.loads(cleaned_output)
    except json.JSONDecodeError as e:
        return jsonify({
            "error": f"Invalid JSON from LLM: {e}",
            "raw_output": llm_output
        }), 500

    if parsed.get("action") == "unknown":
        return jsonify(parsed), 200

    device_info = parsed.get("device")
    new_state = parsed.get("new_state", {})

    if not device_info or not new_state:
        return jsonify({"error": "Invalid structure from LLM"}), 500

    updated_device, error = update_device_state(
        device_info["name"], device_info["room"], new_state
    )
    if error:
        return jsonify({"error": error}), 400
    return jsonify(updated_device), 200


@app.route("/addnewdevice", methods=["POST"])
def add_new_device():
    data = request.get_json()
    print(data)

    if not all(k in data for k in ("name", "room", "type")):
        return jsonify({"error": "Missing name, room or type"}), 400

    name, room, device_type = data["name"], data["room"], data["type"]

    if device_type not in DEVICE_TYPES:
        return jsonify({"error": f"Unsupported device type: {device_type}"}), 400

    default_state = DEVICE_TYPES[device_type]["default_state"]

    device = add_device(name, room, device_type, default_state)
    if device is None:
        return jsonify({"error": "Device with this name and room already exists"}), 409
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

