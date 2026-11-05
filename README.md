# MediCare

MediCare is an Android app, written in Kotlin, for collecting patient information in a standard, shareable format. Patients sign up and sign in against a REST backend, fill in an intake questionnaire built on **FHIR Structured Data Capture (SDC)**, review what they saved, and chat in real time over a WebSocket channel.

## Features

- **Sign up and sign in.** Every field is checked before anything is sent: email format, password strength, name, a 10 to 15 digit mobile number, a date of birth that is real and not in the future, and a start time. Errors show on the field itself and clear as you type. Dates and times use Material pickers, so they can't be typed in the wrong format.
- **Clear network errors.** Requests run off the main thread with timeouts. The app turns server errors, offline states and non-JSON responses into readable messages instead of crashing.
- **Persistent session.** The access token is kept in `SharedPreferences` and is excluded from cloud backup and device transfer. Logging out always clears the session on the device, even when the server can't be reached.
- **FHIR intake questionnaire.** `res/raw/patient_form.json` is a FHIR `Questionnaire` in two sections, *About you* and *Health details* (blood group, reason for visit, allergies, current medications). It is rendered with `QuestionnaireFragment`. On submit, the app lists any required answers still missing. Otherwise it encodes the `QuestionnaireResponse` with the HAPI FHIR JSON parser, saves it on the device and shows a summary.
- **View saved answers.** "View saved" reopens the last submission with the time it was saved.
- **Live chat.** A chat screen with message bubbles, a "Not sent" marker when a message can't go out, quick-start suggestions and a connection indicator. The WebSocket client reconnects with exponential backoff (2 s up to 30 s, at most 6 tries) and stops cleanly when you leave.
- **Notifications.** Messages that arrive while the app is in the background show as notifications. On Android 13 and later, the app asks for the notification permission and respects the answer.
- **Light and dark themes.** Both follow the system setting.

## Design: Sapphire & Coral

The interface uses Material 3 with its own palette. A deep sapphire carries the brand and headers, a warm coral marks the main action on each screen, and soft mist backgrounds keep the forms calm and easy to read.

| Role | Light | Dark |
| --- | --- | --- |
| Primary (sapphire) | `#1E3A8A` | `#A8BCFF` |
| Accent (coral) | `#EF5A47` | `#FF8A78` |
| Background (mist) | `#F4F6FB` | `#0D1326` |
| Surface | `#FFFFFF` | `#161F3A` |
| Text (ink) | `#0F1A3A` | light on navy |
| Error | `#C2283A` | |
| Success | `#1F7A55` | |

- Every screen opens with a sapphire gradient header with rounded lower corners, and the content sits on rounded cards (22 dp corners) below it.
- Inputs are outlined Material text fields with leading icons. Buttons are rounded (14 dp): coral for the primary action and outlined for the secondary one.
- The logo is a sapphire tile with a white medical cross and a coral heartbeat line. It is also the adaptive launcher icon.
- All icons are vector drawables, so the app ships no bitmap images.
- Colors, shapes and text styles live in `res/values/colors.xml`, `res/values/themes.xml` and their `values-night` versions.

## Screens

1. **Welcome:** the logo, what the app does, and buttons to create an account or sign in.
2. **Sign in:** email and password with inline validation and a progress indicator.
3. **Create account:** four short sections (about you, contact, address, first appointment).
4. **Dashboard:** a greeting, live connection status, the intake questionnaire, *Submit* and *View saved*, and an *Ask MediCare* button that opens the chat. Log out from the toolbar menu.
5. **Chat:** a conversation view with suggestion chips while it's empty.

## Tech stack

| Area | Details |
| --- | --- |
| Language | Kotlin 2.0.21 (JVM target 18) |
| Build | Android Gradle Plugin 8.9.0, Gradle 8.11.1 |
| SDK levels | `minSdk 24`, `targetSdk 35`, `compileSdk 35`, with core library desugaring for `java.time` |
| UI | Material Components 1.10 (Material 3), AppCompat, ConstraintLayout, RecyclerView |
| FHIR | `com.google.android.fhir:data-capture:1.1.0`, `com.google.android.fhir:engine:1.0.0` |
| Networking | OkHttp 4.12.0 (REST and WebSocket) |
| Async and JSON | Kotlin Coroutines 1.6.4, kotlinx-serialization-json 1.5.1 |
| Architecture | Activities with a `ViewModel` for chat, and pure Kotlin classes for validation, parsing and storage |
| Tests | JUnit 4 |

## Project structure

```
app/src/main/java/com/example/patientapp/
├── MainActivity.kt          # Welcome screen; skips to the dashboard when signed in
├── LoginActivity.kt         # Sign in
├── SignupActivity.kt        # Create account
├── DashboardActivity.kt     # Questionnaire, saved answers, live status, logout
├── ChatActivity.kt          # Chat screen
├── WebSocketServices.kt     # WebSocket client with backoff reconnects
├── NotificationHelper.kt    # Notification channel and posting
├── Constants.kt             # Backend base URL, endpoint paths, WebSocket URL
├── chat/                    # ChatViewModel and ChatAdapter
├── data/                    # SessionManager, SignupForm, SubmissionStore,
│                            # QuestionnaireSummary, ChatTranscript
├── network/                 # ApiClient, ApiResponseParser, ReconnectPolicy,
│                            # SocketMessageParser
└── validation/              # InputValidator
app/src/main/res/
├── layout/                  # Screens, chat bubbles, the saved-answers sheet
├── drawable/                # Vector icons, logo, header and bubble shapes
├── values/ and values-night/  # Palette, theme, styles, strings
├── raw/patient_form.json    # FHIR Questionnaire
└── xml/                     # Backup and data extraction rules
```

## Getting started

### Prerequisites

- Android Studio with support for AGP 8.9
- JDK 18 or newer
- A device or emulator on Android 7.0 (API 24) or higher

### Run the app

1. Clone the repository:
   ```bash
   git clone https://github.com/riyanachwani/MediCare.git
   cd MediCare
   ```
2. Open it in Android Studio and let Gradle sync.
3. Point the app at your services in `Constants.kt`:
   - `BASE_URL` and the `*_PATH` values for sign up, sign in and log out. Sign in expects a JSON response that contains `access_token`.
   - `WEBSOCKET_URL` for chat. It points to a public echo server by default, so every message you send comes straight back.
4. Run the `app` configuration.

### Run the tests

```bash
./gradlew testDebugUnitTest
```

There are 50 unit tests. They cover input validation, the signup payload, API response parsing, the reconnect backoff, WebSocket message parsing, the questionnaire summary and required-answer check, saved submissions and the chat transcript.

## Known limitations

- The signup request still sends fixed demo values for the appointment fields the backend requires (practice, provider, department and similar ids). They are grouped in `DemoBooking` in `data/SignupForm.kt`, ready to be replaced with real values.
- Chat runs over the WebSocket channel. The Model Context Protocol (MCP) Kotlin SDK is included as a dependency for a planned AI assistant, but it isn't connected yet.
- Questionnaire answers are saved on the device only. They aren't uploaded to a FHIR server yet.

## Author

**Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
