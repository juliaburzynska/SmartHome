from flask import Flask, request, jsonify

app = Flask(__name__)

@app.route('/recognize', methods=['POST'])
def recognize():
    data = request.get_json()
    print("Received voice command:", data['command'])
    return '', 200

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000)