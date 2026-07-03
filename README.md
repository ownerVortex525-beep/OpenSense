# OpenSense - Cyber Security Scanner

A powerful Android security scanner app built with Kotlin & Jetpack Compose.

## Features

- **URL Scanner** - Check for phishing, malware, scam links
- **APK Scanner** - Analyze Android apps for threats
- **File Scanner** - Scan any file with SHA-256 hash
- **Log Scanner** - Detect anomalies in system logs
- **Network Scanner** - Find open ports and vulnerabilities
- **Device Info** - Complete phone information
- **VirusTotal Integration** - Real-time threat detection

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Database**: Room (SQLite)
- **Architecture**: MVVM
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34

## Setup

1. Get free API key from [VirusTotal](https://www.virustotal.com/gui/join-us)
2. Open `app/src/main/java/com/opensense/utils/VirusTotalApi.kt`
3. Replace `YOUR_VIRUSTOTAL_API_KEY` with your actual key

## Build

### Option 1: Android Studio
1. Open project in Android Studio
2. Click Build → Build APK

### Option 2: Command Line
```bash
./gradlew assembleDebug
```

APK location: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions

The project includes GitHub Actions workflow for automatic builds. Just push to `main` branch and download APK from Actions tab.

## License

MIT License
