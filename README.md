# KisanSathi — Chunni Munni 🌾
**FantomCode 2026** | Offline-first AI crop disease detection + risk scoring for Indian farmers

---

## Repo Structure

```
KisanSathi/
├── ChunniMunni_temp/
│   └── backend/               ← FastAPI backend (Python)
│       ├── main.py
│       ├── data/
│       │   ├── disease_remedy.json
│       │   ├── pest_probability.json
│       │   └── soil_suitability.json
│       └── federated/
│           ├── federated_sim.py
│           └── requirements.txt
├── KisanSathiApp/             ← Native Android app (Kotlin + Jetpack Compose)
│   └── app/src/main/
│       ├── assets/
│       │   ├── fasaldoc.tflite        (2.8 MB — MobileNetV2, 38 PlantVillage classes)
│       │   ├── crop_model_int8.tflite (8 KB — crop suggestion, 22 classes)
│       │   ├── disease_remedy.json    (offline disease lookup)
│       │   └── labels.txt
│       └── java/com/kisansathi/app/
│           ├── ml/PlantDiagnosisEngine.kt
│           └── ui/screens/
├── Fasaldoc/                  ← Model training notebooks + exported .tflite
├── CropSug/                   ← Crop suggestion model
└── RiskScore/                 ← Risk score research/notes
```

---

## Backend Setup (for the backend team)

### Prerequisites
- Python 3.10+
- pip

### Install & Run

```bash
cd ChunniMunni_temp/backend
pip install fastapi uvicorn python-dotenv requests

# Start the server (accessible on LAN)
python -m uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

### Environment Variables
Create `ChunniMunni_temp/backend/.env`:
```
WEATHER_KEY=634d8c3318602aa71ad383cdca6d98d9
```
(OpenWeatherMap free-tier key — replace with your own for production)

### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Health check |
| GET | `/weather/{city}` | 24h forecast + alerts for any Indian city |
| GET | `/market/{district}` | Mandi prices for pune/wardha/nagpur/nashik/aurangabad |
| POST | `/risk-score` | Weighted crop risk score (0–100) |

#### `GET /weather/{city}`
**Example:** `GET /weather/pune`
```json
{
  "city": "pune",
  "forecasts": [
    {
      "datetime": "2026-04-11 12:00:00",
      "temp_c": 36.2,
      "humidity": 42,
      "description": "clear sky",
      "rain_mm": 0,
      "wind_kmh": 14.4
    }
  ],
  "alerts": ["No weather risks detected. Conditions look good."]
}
```

#### `GET /market/{district}`
**Example:** `GET /market/pune`
```json
[
  {"crop": "Soybean", "price_today": 4800, "price_last_week": 4600, "unit": "per quintal"},
  {"crop": "Cotton",  "price_today": 7200, "price_last_week": 7500, "unit": "per quintal"}
]
```

#### `POST /risk-score`
**Request body:**
```json
{
  "crop": "Rice",
  "district": "pune",
  "season": "kharif"
}
```
**Response:**
```json
{
  "crop": "Rice",
  "district": "pune",
  "season": "kharif",
  "overall_score": 47,
  "color_band": "yellow",
  "band_label": "Moderate Risk",
  "explanation": "Weather conditions are the primary driver of risk for Rice in Pune this kharif season.",
  "breakdown": {
    "weather_risk": 60,
    "market_risk": 35,
    "pest_risk": 50,
    "soil_risk": 30
  }
}
```
- `color_band`: `"green"` (0–40) | `"yellow"` (41–70) | `"red"` (71–100)
- `season` must be one of: `kharif`, `rabi`, `zaid`

---

### Federated Learning Simulation (demo only)

```bash
cd ChunniMunni_temp/backend/federated
pip install -r requirements.txt
python federated_sim.py --rounds 3
# Outputs accuracy_graph.png
```

---

## Android App Setup (for the app team)

### Minimum SDK
- `minSdk 24` (Android 7.0), `targetSdk 34`, `compileSdk 34`
- Language: Kotlin + Jetpack Compose + Material 3

### Build
```bash
cd KisanSathiApp
./gradlew assembleDebug
```

### Wiring the Backend API

The app currently uses **static/hardcoded data** in these screens. Replace with live API calls:

#### 1. Backend Base URL
Add to `KisanSathiApp/app/src/main/res/values/strings.xml` (or a `Constants.kt`):
```kotlin
const val BASE_URL = "http://<BACKEND_HOST>:8000/"
// For emulator: "http://10.0.2.2:8000/"
// For physical device on same LAN: "http://<laptop-IP>:8000/"
```

#### 2. `WeatherScreen.kt` → `GET /weather/{city}`
- Currently: static hardcoded `WeatherDay` list from Room DB
- Needs: call `GET /weather/{city}` and map `forecasts[]` + `alerts[]` into `WeatherDay` / `WeatherAlert` domain objects
- Suggested approach: add a `WeatherApiService` (Retrofit or ktor-client), call from a `WeatherViewModel`

#### 3. `MarketScreen.kt` → `GET /market/{district}`
- Currently: static prices from Room DB
- Needs: call `GET /market/{district}`, map to `MarketPrice` domain objects
- `district` can come from user settings/selected location

#### 4. `CropRiskScreen.kt` → `POST /risk-score`
- Currently: 4 hardcoded `CropRisk` objects
- Needs: call `POST /risk-score` with `{ crop, district, season }` when user selects a crop
- Map `overall_score` → `CropRisk.overallScore`, `breakdown.*` → individual risk fields
- `color_band` already maps to the existing `RiskGauge` green/yellow/red logic

#### 5. `FasalDocScreen.kt` — runs fully offline (no change needed)
- TFLite inference via `PlantDiagnosisEngine.kt`
- Hindi TTS readback already wired
- Uses `disease_remedy.json` from assets

#### Recommended HTTP client
Retrofit is already a natural fit given the existing architecture. Add to `build.gradle.kts`:
```kotlin
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")
```

#### Data flow pattern (existing pattern in the app)
```
Screen (Compose) → ViewModel → Repository → API Service (new) / Room (existing)
```
`Repositories.kt` already has `WeatherRepository`, `MarketRepository` etc. — add a `remote` data source alongside the existing `local` one.

---

## Key Assets

| File | Location | Notes |
|------|----------|-------|
| `fasaldoc.tflite` | `app/src/main/assets/` | MobileNetV2, 224×224 FLOAT32, 38 classes |
| `crop_model_int8.tflite` | `app/src/main/assets/` | INT8 quantized, 22 crop classes |
| `disease_remedy.json` | `app/src/main/assets/` + `backend/data/` | Keyed 0–37, English + Hindi |
| `pest_probability.json` | `backend/data/` | crop × season risk table |
| `soil_suitability.json` | `backend/data/` | district × crop suitability |

---

## Demo Flow (3 screens)
1. **Home** → tap "FasalDoc" card
2. **FasalDocScreen** → point camera at leaf → tap → get Hindi diagnosis + voice readback + risk gauge
3. **CropRiskScreen** → see risk breakdown by crop

---

## Contact / Ownership
- ML model training: `Fasaldoc/` and `CropSug/` notebooks
- Backend: `ChunniMunni_temp/backend/`
- Android app: `KisanSathiApp/`
