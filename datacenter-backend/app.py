from flask import Flask, jsonify
from flask_cors import CORS
from metrics import get_all_metrics

app = Flask(__name__)
CORS(app)  # Allow requests from Android / browser clients

@app.route("/metrics", methods=["GET"])
def metrics():
    try:
        data = get_all_metrics()
        return jsonify(data), 200
    except Exception as e:
        return jsonify({"error": str(e), "status": "Error"}), 500

@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ok"}), 200

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=8080)
    
def history():
    from metrics import get_history
    return jsonify(get_history())