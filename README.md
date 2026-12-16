# WEXE COC BUILDER AI — V1.0 companion foundation

Android companion for user-guided Builder Base 2.0 screenshot analysis and strategy notes.
It does not control Clash of Clans, automate taps, select troops in-game, deploy troops, or perform attacks.

## What is implemented
- Kotlin + Jetpack Compose gaming dashboard
- Screenshot import and preview
- Analysis request screen
- Configurable backend URL
- Backend-mediated OpenAI Responses API integration
- No OpenAI API key stored in the Android app
- Local history persistence (Room)
- GitHub Actions debug APK build

## Important status
This is a deployable application foundation, not a verified finished AI product.
Reliable game-building recognition requires a purpose-trained, evaluated vision model and labelled Builder Base screenshots.
The cloud analysis currently uses the selected screenshot as image input and asks the model for cautious, structured observations. It must mark uncertain detections as unknown; it cannot promise perfect recognition or 3-star outcomes.

## Requirements
- JDK 17
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- Android SDK 35
- Backend: Node.js 20+

## Android build
```bash
gradle assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Backend setup
```bash
cd backend
npm install
cp .env.example .env
# Set OPENAI_API_KEY and optionally OPENAI_MODEL in .env
npm start
```
Set `OPENAI_API_KEY` only on the backend host. Never put it in Android source, assets, BuildConfig, or GitHub repository.
Default backend listens on port 8787.

For a phone to reach a backend running on a computer, use the computer's reachable LAN address and ensure both devices are on the same trusted network. For a deployed backend, use its HTTPS URL.
The Android app stores only the backend base URL.

## API contract
`POST /api/analyze`
- Content-Type: `multipart/form-data`
- field `image`: screenshot file
- field `question`: optional analysis request

Response JSON:
```json
{
  "ok": true,
  "analysis": "..."
}
```

## Privacy
Screenshots are sent to the backend only when the user taps Analyze. The backend forwards the image to the configured OpenAI model. Do not upload account identifiers, personal chats, or other private material.
