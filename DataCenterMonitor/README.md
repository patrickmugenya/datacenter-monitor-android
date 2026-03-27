# Data Center Monitor — Android App

Android application that connects to a REST API to display server infrastructure metrics in real time.

## Features
- REST API integration via Retrofit
- JSON parsing with Gson
- Displays CPU, Memory, and Disk usage
- Error handling for failed connections

## Tech Stack
- Kotlin
- Android Studio
- Retrofit 2 + OkHttp
- Gson

## Setup
1. Clone the repository
2. Open in Android Studio
3. Replace BASE_URL in RetrofitClient.kt with your API endpoint
4. Run on emulator or physical device

## Purpose
Demonstrates mobile-to-infrastructure connectivity — a core pattern in DevOps monitoring tooling.