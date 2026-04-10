# 🌾 KisanSathi — AI-Powered Crop Advisory for Indian Farmers

<p align="center">
  <strong>Offline-first • AI-powered • Farmer-friendly</strong>
</p>

---

## 🎯 About

**KisanSathi** is an Android app designed for small and marginal farmers in India. It provides AI-powered crop advisory, plant disease detection, weather alerts, market prices, and government scheme information — all working **offline** after first sync.

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🌱 Smart Crop Suggestion | AI-powered crop recommendations based on season, location, and land |
| 🌦 Weather Alerts | 7-day forecast with rain and heatwave warnings |
| 📈 Market Trends | Real-time crop prices with trend indicators |
| 🏛 Govt Schemes | Searchable database of farming subsidies and benefits |
| ⚠️ Crop Risk Score | Risk assessment gauge with weather/market/pest/soil breakdown |
| 💰 Fasal Planner | Side-by-side crop comparison for profit planning |
| 📷 FasalDoc | TFLite-powered plant disease scanner with remedies |
| 🎤 Kisan Sahayak | AI chatbot with voice input support |

## 🏗 Tech Stack

- **Language:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3
- **Database:** Room (offline-first SSOT)
- **ML:** TensorFlow Lite
- **Camera:** CameraX
- **Navigation:** Compose Navigation
- **Build:** Gradle 8.7 + AGP 8.5
- **Min SDK:** 24 (Android 7.0)

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug (2024.2.1+)
- Android SDK 34
- JDK 17+

### Build & Run
```bash
# Open in Android Studio
# File → Open → select this directory

# Or build from command line
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

### Airplane Mode Demo
1. Install and launch the app once
2. Enable Airplane Mode ✈️
3. All features work with pre-populated data

## 🌐 Languages
- English
- Hindi (हिन्दी)
- More regional languages planned

## 📁 Project Structure
```
app/src/main/
├── java/com/kisansathi/app/
│   ├── KisanSathiApp.kt          # Application class
│   ├── MainActivity.kt           # Entry point
│   ├── data/
│   │   ├── local/                 # Room DB, DAOs, Entities
│   │   └── repository/           # Data repositories
│   ├── domain/model/             # Domain models
│   ├── ml/                       # TFLite engine
│   └── ui/
│       ├── components/           # Shared UI components
│       ├── navigation/           # Nav graph & routes
│       ├── screens/              # 10 feature screens
│       └── theme/                # Design system
└── res/
    ├── values/                   # English strings, colors, theme
    └── values-hi/                # Hindi strings
```

## 📄 License
This project is proprietary. All rights reserved.

---

<p align="center">
  Made with ❤️ for 150 Million+ Indian Farmers 🇮🇳
</p>
