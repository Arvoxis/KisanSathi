<div align="center">

# KisanSathi

**Offline-first crop advisory for Indian farmers: disease scanning, crop suggestions and a risk score, all on the phone.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?logo=jetpackcompose&logoColor=white)
![TensorFlow Lite](https://img.shields.io/badge/TFLite-on--device-FF6F00?logo=tensorflow&logoColor=white)
![FastAPI](https://img.shields.io/badge/FastAPI-backend-009688?logo=fastapi&logoColor=white)
![FantomCode](https://img.shields.io/badge/FantomCode_2026-AgriTech-2E7D32)

</div>

---

## What it is

An Android app for small and marginal farmers, built for low connectivity and low-end devices. After the
first sync every feature works in airplane mode: the ML models run on the phone and the data lives in a
local Room database.

| Feature | What it does |
|---|---|
| **FasalDoc** | Photograph a leaf, get one of 38 PlantVillage disease classes plus a remedy, on device |
| **Crop suggestion** | Recommends crops from soil N/P/K, temperature, humidity, pH and rainfall |
| **Crop risk score** | 0–100 gauge combining weather, market, pest and soil risk |
| **Fasal planner** | Side-by-side crop comparison for profit planning |
| **Weather, market, schemes** | 7-day forecast with alerts, mandi prices, searchable government schemes |
| **Kisan Sahayak** | Chat assistant with voice input |

## Models

| Model | Architecture | Ships as | Result |
|---|---|---|---|
| FasalDoc | MobileNetV2 fine-tuned on PlantVillage (38 classes) | `Fasaldoc/fasaldoc.tflite` | ~92% val accuracy |
| Crop suggestion | Random Forest baseline, then a small Keras MLP for mobile | `CropSug/crop_model_int8.tflite` (INT8) | RF 99.3% test accuracy |

The crop model is trained in [`models/cropsuggestion/Crop_Suggestion.ipynb`](models/cropsuggestion/Crop_Suggestion.ipynb).

## Repository layout

| Path | What |
|---|---|
| `KisanSathiApp/` | The Android app (Kotlin, Jetpack Compose, Room, CameraX, TFLite). See its [README](KisanSathiApp/README.md) |
| `KisanSathiApp/expo-preview/` | Expo/React Native UI preview, not part of the native build |
| `backend/` | FastAPI service for weather, market prices and the risk score |
| `backend/federated/` | Federated learning simulation for FasalDoc |
| `Fasaldoc/`, `CropSug/` | Exported `.tflite` models, labels and remedy maps |
| `models/cropsuggestion/` | Crop model training notebook and dataset |
| `logic.js`, `Govtschem.txt` | Government scheme matching logic and data |

## Run it

**Android app**: open `KisanSathiApp/` in Android Studio (JDK 17, SDK 34), or:

```bash
cd KisanSathiApp
./gradlew installDebug
```

**Backend** (needs a free [OpenWeatherMap](https://openweathermap.org/api) key):

```bash
cd backend
pip install -r requirements.txt
cp .env.example .env          # then set OPENWEATHER_API_KEY
uvicorn main:app --reload
```

API docs at http://localhost:8000/docs.

## Roadmap

- Regional language UI
- Live mandi prices from Agmarknet / data.gov.in (currently sample data)
- Field-captured images beyond PlantVillage
