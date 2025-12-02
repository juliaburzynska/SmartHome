# run_llm_tests.py
import json
import sys
import pandas as pd
from datetime import datetime
from ollama import Client

MODEL = 'deepseek-r1:1.5b'
OLLAMA_HOST = "http://192.168.0.196:11434"

# ===========================
# STAŁA LISTA URZĄDZEŃ
# ===========================
DEVICES = [
    {"name": "żarówka salon", "room": "salon", "type": "light", "state": {"stateType": "light", "isOn": False}},
    {"name": "lampa salon", "room": "salon", "type": "lamp", "state": {"stateType": "lamp", "isOn": True, "brightness": 100}},
    {"name": "żarówka sypialnia", "room": "sypialnia", "type": "light", "state": {"stateType": "light", "isOn": True}},
    {"name": "lampa nocna", "room": "sypialnia", "type": "lamp", "state": {"stateType": "lamp", "isOn": False, "brightness": 10}},
    {"name": "grzejnik salon", "room": "salon", "type": "heater", "state": {"stateType": "heater", "isOn": False, "temperature": 22}},
    {"name": "grzejnik sypialnia", "room": "sypialnia", "type": "heater", "state": {"stateType": "heater", "isOn": True, "temperature": 20}},
    {"name": "klimatyzacja salon", "room": "salon", "type": "air_conditioner", "state": {"stateType": "air_conditioner", "isOn": False, "temperature": 24, "powerLevel": 2}},
    {"name": "klimatyzacja kuchnia", "room": "kuchnia", "type": "air_conditioner", "state": {"stateType": "air_conditioner", "isOn": True, "temperature": 24, "powerLevel": 2}},
    {"name": "lodówka", "room": "kuchnia", "type": "fridge", "state": {"stateType": "fridge", "isOn": True, "temperature": 4}},
    {"name": "telewizor", "room": "salon", "type": "tv", "state": {"stateType": "tv", "isOn": False, "volume": 10, "channel": 1}},
    {"name": "tv sypialnia", "room": "sypialnia", "type": "tv", "state": {"stateType": "tv", "isOn": True, "volume": 10, "channel": 1}},
    {"name": "głośnik", "room": "salon", "type": "speaker", "state": {"stateType": "speaker", "isOn": True, "volume": 50}},
    {"name": "drzwi wejściowe", "room": "hol", "type": "door_lock", "state": {"stateType": "door_lock", "isLocked": False}},
    {"name": "kamera taras", "room": "taras", "type": "camera", "state": {"stateType": "camera", "isRecording": False}},
    {"name": "kamera ogródek", "room": "ogródek", "type": "camera", "state": {"stateType": "camera", "isRecording": True}},
    {"name": "mikrofalówka", "room": "kuchnia", "type": "microwave", "state": {"stateType": "microwave", "isRunning": False, "timeLeft": 0}},
    {"name": "pralka", "room": "łazienka", "type": "washing_machine", "state": {"stateType": "washing_machine", "isRunning": False, "remainingMinutes": 0}},
    {"name": "wtyczka kawa", "room": "kuchnia", "type": "smart_plug", "state": {"stateType": "smart_plug", "isOn": False}},
    {"name": "termostat", "room": "salon", "type": "thermostat", "state": {"stateType": "thermostat", "isOn": True, "targetTemperature": 21, "isHeating": False}}
]


def get_device_state(name, room):
    for d in DEVICES:
        if d["name"] == name and d["room"] == room:
            return d["state"]
    return None


def check_value(expected_val, actual_val, current_val):
    if isinstance(expected_val, str):
        if expected_val == "increase":
            return isinstance(actual_val, (int, float)) and actual_val > current_val
        elif expected_val == "decrease":
            return isinstance(actual_val, (int, float)) and actual_val < current_val
        else:
            return str(actual_val).lower() == expected_val.lower()
    else:
        return actual_val == expected_val


def run_test(test_case, llm_output):
    if isinstance(llm_output, list):
        return False

    if test_case.get("expected_unknown"):
        return llm_output.get("action") == "unknown"

    if llm_output.get("action") != "update_state":
        return False

    device = llm_output.get("device", {})
    new_state = llm_output.get("new_state", {})
    candidate_name = device.get("name")
    candidate_room = device.get("room")

    if not candidate_name or not candidate_room:
        return False

    current_state = get_device_state(candidate_name, candidate_room)
    if current_state is None:
        return False

    for expected in test_case["expected_actions"]:
        exp_device = expected["device"]
        if candidate_name != exp_device["name"] or candidate_room != exp_device["room"]:
            continue

        match = True
        for key, expected_val in expected["state_change"].items():
            if key not in new_state:
                match = False
                break
            actual_val = new_state[key]
            current_val = current_state.get(key)
            if current_val is None:
                match = False
                break
            if not check_value(expected_val, actual_val, current_val):
                match = False
                break
        if match:
            return True

    return False


def build_prompt(devices, command):
    return f"""Jesteś asystentem systemu Smart Home. Otrzymujesz komendy głosowe po polsku lub angielsku i masz określić,
które urządzenie należy zmienić oraz jakie pole stanu ma być zmodyfikowane.

Oto wszystkie urządzenia w domu i ich aktualne stany:
{json.dumps(devices, ensure_ascii=False, indent=2)}

Polecenie użytkownika: "{command}"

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


def main(model=MODEL, ollama_host=OLLAMA_HOST):

    try:
        ollama = Client(host=ollama_host)
        ollama.list()
    except Exception as e:
        print(f"❌ Nie można połączyć z Ollama ({ollama_host}): {e}")
        sys.exit(1)

    try:
        with open("llm_test_cases.json", "r", encoding="utf-8") as f:
            test_cases = json.load(f)
    except Exception as e:
        print(f"❌ Błąd ładowania testów: {e}")
        sys.exit(1)

    passed = 0
    results = []

    print(f"▶️  Uruchamiam {len(test_cases)} testów (model: {model})...\n")

    for case in test_cases:
        print(f"🧪 [{case['id']}] {case['input']}")
        prompt = build_prompt(DEVICES, case["input"])

        try:
            resp = ollama.chat(model=model, messages=[{"role": "user", "content": prompt}], stream=False)
            output = resp['message']['content'].strip()

            if output.startswith("```"):
                if output.startswith("```json"):
                    output = output[7:]
                else:
                    output = output[3:]
                output = output.strip("` \n")

            parsed = json.loads(output)
            error = None
        except Exception as e:
            parsed = {"action": "error", "reason": str(e)}
            output = str(e)
            error = str(e)

        is_passed = run_test(case, parsed)
        if is_passed:
            passed += 1

        results.append({
            "test_id": case["id"],
            "input": case["input"],
            "expected": json.dumps(case.get("expected_actions", []) if not case.get("expected_unknown") else "unknown", ensure_ascii=False),
            "llm_output_raw": output[:1000],
            "llm_output_parsed": json.dumps(parsed, ensure_ascii=False),
            "passed": is_passed,
            "error": error
        })

    df = pd.DataFrame(results)
    success_rate = passed / len(test_cases) * 100
    timestamp = datetime.now().strftime("%Y%m%d_%H%M")
    filename = f"llm_test_report_{model.replace(':','_')}_{int(success_rate)}pct_{timestamp}.xlsx"

    with pd.ExcelWriter(filename, engine="openpyxl") as writer:
        df.to_excel(writer, sheet_name="Results", index=False)
        summary = pd.DataFrame([{
            "model": model,
            "total_tests": len(test_cases),
            "passed": passed,
            "failed": len(test_cases) - passed,
            "success_rate_%": round(success_rate, 1),
            "timestamp": datetime.now().isoformat()
        }])
        summary.to_excel(writer, sheet_name="Summary", index=False)

    print("\n" + "="*70)
    print(f"✅ WYNIK: {passed} / {len(test_cases)} ({success_rate:.1f}%)")
    print(f"📦 Raport Excel zapisano: {filename}")
    print("="*70)



if __name__ == "__main__":

    args = sys.argv[1:]

    if len(args)==2:
        main(args[0], args[1])
    elif len(args)==1:
        main(args[0])
    else:
        main()



   