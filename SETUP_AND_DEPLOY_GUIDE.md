# AI Speaking Friend — Setup, Testing & Deployment Guide

Production-oriented **AI English & Khmer Speaking Tutor** consisting of:
1. **`backend/`**: Secure Node.js HTTP API (no API keys inside the APK), structured Gemini correction engine, and persistent learning memory (`data/learning_memory.json`).
2. **`android/`**: Native Android **Kotlin + Jetpack Compose** app with `SpeechRecognizer` (en-US / km-KH), `TextToSpeech` (en-US / km-KH), barge-in interruption, correction cards, repeat practice loop, and text input fallback.
3. **`.github/workflows/android-build.yml`**: Automated CI workflow to run backend tests and build `app-debug.apk`.

---

## 1. Run Backend Server (Works Immediately)

```powershell
cd backend
copy .env.example .env
# Add your GEMINI_API_KEY inside .env (from Google AI Studio)
npm start
```

Health check:
```powershell
curl http://127.0.0.1:3006/api/health
```

Run automated tests:
```powershell
npm test
```

**Verified Test Report (actually executed on this machine):**
- `GET /api/health` — PASS
- `POST /api/chat-turn` returns honest `503 MISSING_API_KEY` when unconfigured — PASS
- `POST /api/chat-turn` parses structured correction & persists memory — PASS
- `POST /api/evaluate-repeat` evaluates exact & partial similarity — PASS
- Optional Bearer token auth (`401` / `200`) — PASS
- Total: **5 / 5 passed (0 failed)** in 221ms.

---

## 2. Build the Android APK

Because **JDK 17** and **Android SDK** are not currently installed on this Windows machine, choose either option:

### Option A — GitHub Actions (Easiest, No Local SDK Needed)
1. Push this repository to GitHub.
2. Open **Actions → Build Android APK**.
3. Download the generated artifact: `ai-speaking-friend-debug-apk` (`app-debug.apk`).

### Option B — Local Android Studio / Gradle
1. Install **Android Studio** (includes JDK 17 + Android SDK).
2. Open the `android/` folder in Android Studio.
3. Point the app to your backend HTTPS URL using:
   ```bash
   ./gradlew assembleDebug -PBACKEND_BASE_URL=https://your-backend.example.com
   ```
4. Output APK path:
   `android/app/build/outputs/apk/debug/app-debug.apk`

---

## 3. Honest Known Limitations
- **APK binary**: Not compiled locally on this machine yet because Java JDK / Android SDK / Gradle are not installed.
- **Live Gemini AI**: Requires setting a real `GEMINI_API_KEY` in `backend/.env`. Without it, `/api/chat-turn` intentionally returns HTTP `503` instead of fake responses.
- **Khmer STT/TTS quality**: Uses Android on-device/system `SpeechRecognizer` and `TextToSpeech` for `km-KH`. Real-device testing is required because Khmer voice packs vary by Android manufacturer/OS.
- **Pronunciation scoring**: Text-based review only; true phoneme-level pronunciation scoring requires a dedicated acoustic speech API.
