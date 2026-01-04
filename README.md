# MediCare

An Android (Kotlin) healthcare app that collects patient data through **FHIR Structured Data Capture (SDC)** forms, with user sign-up/login against a REST backend and a real-time WebSocket channel. An AI chat assistant built on the **Model Context Protocol (MCP)** Kotlin SDK is in progress.

## Overview

MediCare is aimed at healthcare workflows where patient information needs to be captured in a standard, interoperable format. Users register and sign in, then fill out a patient registration questionnaire rendered by the Google Android FHIR Data Capture library. The dashboard also keeps a WebSocket connection open to exchange messages in real time.

## Features

- **Sign up and log in**: the signup screen collects patient details (name, email, password, mobile, date of birth, address, city, sex) and posts them to the backend; login exchanges email/password for an access token.
- **Persistent session**: the login state and access token are stored in `SharedPreferences`, so logged-in users go straight to the dashboard on launch.
- **FHIR SDC questionnaire**: a FHIR `Questionnaire` (`res/raw/patient_form.json`, "Patient Registration Form" with full name, age and gender) is rendered with `QuestionnaireFragment`, and submitting it produces a FHIR `QuestionnaireResponse`.
- **Real-time WebSocket messaging**: OkHttp WebSocket client with keep-alive pings, connect timeout and automatic reconnect on timeouts; incoming plain-text or JSON messages are shown on the dashboard.
- **Logout**: calls the backend logout endpoint with the bearer token and clears the local session.
- **Notifications helper**: a notification channel and helper for WebSocket notifications (Android 8.0+).

## Project status

This project is a work in progress:

- `ChatActivity` (MCP AI chat) is scaffolded with the MCP Kotlin SDK client but is not wired up yet, and it is not registered in `AndroidManifest.xml`.
- "Fetch Data" currently shows simulated data; submitted questionnaire responses are not yet persisted to a FHIR store.
- The WebSocket URL in `Constants.kt` points to a public echo server for testing.

## Tech stack

| Area | Details |
| --- | --- |
| Language | Kotlin 2.0.21 (JVM target 18) |
| Build | Android Gradle Plugin 8.9.0, Gradle 8.11.1 |
| SDK levels | `minSdk 24`, `targetSdk 35`, `compileSdk 35` |
| FHIR | `com.google.android.fhir:data-capture:1.1.0`, `com.google.android.fhir:engine:1.0.0` |
| AI chat | `io.modelcontextprotocol:kotlin-sdk:0.3.0` |
| Networking | OkHttp 4.12.0 (+ logging interceptor), WebSockets |
| Async / JSON | Kotlin Coroutines 1.6.4, kotlinx-serialization-json 1.5.1, Gson 2.8.9 |
| UI | AndroidX AppCompat, Material Components, ConstraintLayout, XML layouts |

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/patientapp/
│   ├── MainActivity.kt         # Entry point: routes to Dashboard if logged in, else Login/Signup
│   ├── SignupActivity.kt       # Patient registration form posted to the backend
│   ├── LoginActivity.kt        # Login, stores access token in SharedPreferences
│   ├── DashboardActivity.kt    # FHIR SDC questionnaire, WebSocket messages, logout
│   ├── ChatActivity.kt         # MCP chat screen (in progress)
│   ├── WebSocketServices.kt    # OkHttp WebSocket client with reconnect logic
│   ├── NotificationHelper.kt   # Notification channel and helper
│   └── Constants.kt            # WebSocket URL
└── res/
    ├── layout/                 # activity_main, signup, login, dashboard, chat
    └── raw/patient_form.json   # FHIR Questionnaire definition
```

## Getting started

### Prerequisites

- Android Studio (a version that supports AGP 8.9)
- JDK 18 or newer
- An Android device or emulator running Android 7.0 (API 24) or higher

### Run the app

1. Clone the repository:
   ```bash
   git clone https://github.com/riyanachwani/MediCare.git
   cd MediCare
   ```
2. Open the project in Android Studio and let Gradle sync.
3. Configure the backend:
   - The signup, login and logout endpoints are set in `SignupActivity.kt`, `LoginActivity.kt` and `DashboardActivity.kt`. Point them to your own backend. Login expects a JSON response containing an `access_token`.
   - Set `WEBSOCKET_URL` in `Constants.kt` to your WebSocket server.
4. Run the `app` configuration on a device or emulator.

## Usage

1. Launch the app and sign up or log in.
2. On the dashboard, fill out the patient registration questionnaire and tap **Submit**.
3. Tap **Send Message** to push a test message over the WebSocket; received messages appear on the dashboard.
4. Tap **Logout** to end the session.

## Author

**Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
