# DataCenter Monitor: Full-Stack Infrastructure Dashboard

A professional monitoring solution that bridges local system infrastructure with mobile accessibility. This project tracks real-time metrics (CPU, Memory, Disk) from a WSL2 environment via a Dockerized Python backend and displays them on a modern Android dashboard.

## 📂 Project Architecture
* **DataCenterMonitor (Android):** A Kotlin-based mobile application utilizing Retrofit for API consumption and Material Design 3 for data visualization.
* **datacenter-backend (Docker/Python):** A lightweight Flask API containerized with Docker, performing low-level system calls to `/proc` to extract host metrics.
* **Documentation:** Includes full **HLD** (High-Level Design) and **PRS** (Product Requirements) to demonstrate professional SDLC standards.

## 🛠 Tech Stack
* **Mobile:** Kotlin, Android SDK, Retrofit, ViewBinding, CardView.
* **Backend:** Python 3.12, Flask, Docker, Docker Compose.
* **DevOps:** WSL2 (Ubuntu), GitHub, Version Catalog (Gradle).

## 🚀 Quick Start
1. **Backend:** Navigate to `datacenter-backend/` and run `docker compose up -d`.
2. **Mobile:** Open `DataCenterMonitor/` in Android Studio and run on emulator (configured for `10.0.2.2`).