# System Metrics API Server

A lightweight Flask application that monitors host system metrics (CPU, Memory, Disk) from within a Docker container.

## 📋 Features

- **CPU Usage**: Real-time CPU utilization percentage
- **Memory Usage**: RAM usage with detailed MB stats
- **Disk Usage**: Disk space utilization with GB stats
- **Health Check**: Standard DevOps health endpoint
- **CORS Enabled**: Works with Android/browser clients
- **Production Ready**: Uses Gunicorn with multiple workers

## 🚀 Quick Start

### Prerequisites

- Docker and Docker Compose installed
- Port 8080 available

### Build and Run

```bash
# Navigate to the project directory
cd /path/to/project

# Build and start the container
docker compose up --build -d

# Check if container is running
docker ps

# View logs
docker compose logs -f
```

### Stop the Service

```bash
docker compose down
```

## 🔍 Testing the Endpoints

### Option 1: Using the Test Script

```bash
# Make the test script executable
chmod +x test_endpoints.sh

# Run the tests
./test_endpoints.sh
```

### Option 2: Manual Testing with curl

**Test Health Endpoint:**
```bash
curl http://localhost:8080/health
```

Expected response:
```json
{
  "status": "ok"
}
```

**Test Metrics Endpoint:**
```bash
curl http://localhost:8080/metrics
```

Expected response:
```json
{
  "cpu": "15.2%",
  "memory": "45.8%",
  "disk": "62.3%",
  "status": "Running",
  "detail": {
    "mem_used_mb": 7234.5,
    "mem_total_mb": 15789.2,
    "disk_used_gb": 234.56,
    "disk_total_gb": 376.42
  }
}
```

### Option 3: Browser Testing

Simply open in your browser:
- Health: http://localhost:8080/health
- Metrics: http://localhost:8080/metrics

## 🏗️ Architecture

### Volume Mounts

The container needs special access to read host metrics:

```yaml
volumes:
  - /proc:/host/proc:ro      # CPU and memory stats
  - /:/host:ro               # Disk usage stats
```

### File Structure

```
.
├── app.py                 # Flask application with endpoints
├── metrics.py             # System metrics collection logic
├── Dockerfile             # Container definition
├── docker-compose.yml     # Orchestration configuration
├── requirements.txt       # Python dependencies
├── test_endpoints.sh      # Automated testing script
└── README.md             # This file
```

## 🔧 How It Works

### CPU Monitoring
Reads `/proc/stat` twice with a 100ms interval to calculate CPU usage percentage.

### Memory Monitoring
Reads `/proc/meminfo` to get total and available memory, calculates usage.

### Disk Monitoring
Uses Python's `os.statvfs()` to measure disk space at the `/host` mount point.

## 📊 API Documentation

### GET /health

**Purpose:** Container health check for orchestration tools

**Response:**
- Status Code: 200
- Body: `{"status": "ok"}`

**Use Cases:**
- Kubernetes liveness/readiness probes
- Docker healthchecks
- Load balancer health checks

### GET /metrics

**Purpose:** Retrieve current system metrics

**Response:**
- Status Code: 200 (success) or 500 (error)
- Body: JSON object with metrics

**Fields:**
- `cpu`: CPU usage percentage (string with %)
- `memory`: Memory usage percentage (string with %)
- `disk`: Disk usage percentage (string with %)
- `status`: Service status (typically "Running")
- `detail`: Object with detailed metrics
  - `mem_used_mb`: Memory used in MB
  - `mem_total_mb`: Total memory in MB
  - `disk_used_gb`: Disk used in GB
  - `disk_total_gb`: Total disk in GB

## 🐛 Troubleshooting

### Container won't start

```bash
# Check logs
docker compose logs

# Common issues:
# 1. Port 8080 already in use
# 2. Permission denied on /proc or / mounts
```

### Metrics show 0% or incorrect values

```bash
# Verify volume mounts
docker inspect system-metrics-server | grep -A 10 Mounts

# Should show:
# - /proc:/host/proc:ro
# - /:/host:ro
```

### Health check failing

```bash
# Test manually inside container
docker exec system-metrics-server curl http://localhost:8080/health

# Check if gunicorn is running
docker exec system-metrics-server ps aux | grep gunicorn
```

### Permission Denied Errors

On some systems, you may need to run with elevated privileges:

```bash
sudo docker compose up --build -d
```

## 🔐 Security Considerations

- Volumes are mounted as **read-only** (`:ro`)
- No sensitive data is exposed in the API
- CORS is enabled - restrict in production if needed
- Consider adding authentication for production use

## 📈 Production Deployment

### Recommended Enhancements

1. **Add Authentication:**
   ```python
   # Add API key validation
   @app.before_request
   def check_auth():
       api_key = request.headers.get('X-API-Key')
       if api_key != os.getenv('API_KEY'):
           return jsonify({"error": "Unauthorized"}), 401
   ```

2. **Enable Rate Limiting:**
   ```bash
   pip install flask-limiter
   ```

3. **Add Prometheus Metrics:**
   ```bash
   pip install prometheus-flask-exporter
   ```

4. **Use Environment Variables:**
   ```yaml
   environment:
     - PORT=8080
     - WORKERS=4
     - LOG_LEVEL=info
   ```

## 📝 License

This project is open source and available for modification.

## 🤝 Contributing

Feel free to submit issues and enhancement requests!
