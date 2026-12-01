from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from dotenv import load_dotenv
from pydantic import BaseModel
import requests
import json
import os

load_dotenv()

app = FastAPI(title="KisanSathi Backend")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

WEATHER_KEY = os.getenv("OPENWEATHER_API_KEY", "")

# Load static lookup tables once at startup
BASE_DIR = os.path.dirname(__file__)
DATA_DIR = os.path.join(BASE_DIR, "data")

with open(os.path.join(DATA_DIR, "pest_probability.json"), encoding="utf-8") as f:
    PEST_PROB = json.load(f)

with open(os.path.join(DATA_DIR, "soil_suitability.json"), encoding="utf-8") as f:
    SOIL_SUIT = json.load(f)

@app.get("/")
def home():
    return {"status": "running", "project": "KisanSathi Backend"}


@app.get("/weather/{city}")
def get_weather(city: str):
    url = f"http://api.openweathermap.org/data/2.5/forecast?q={city},IN&appid={WEATHER_KEY}&units=metric"
    response = requests.get(url)

    if response.status_code != 200:
        return {"error": "Could not fetch weather", "details": response.text}

    data = response.json()
    forecasts = []
    alerts = []

    for item in data["list"][:8]:
        temp = item["main"]["temp"]
        humidity = item["main"]["humidity"]
        description = item["weather"][0]["description"]
        rain = item.get("rain", {}).get("3h", 0)
        wind = item["wind"]["speed"]
        date_time = item["dt_txt"]

        forecasts.append({
            "datetime": date_time,
            "temp_c": temp,
            "humidity": humidity,
            "description": description,
            "rain_mm": rain,
            "wind_kmh": round(wind * 3.6, 1)
        })

        if rain > 10:
            alerts.append(f"Heavy rain expected ({rain}mm) on {date_time} - delay spraying")
        if temp > 40:
            alerts.append(f"Extreme heat ({temp}C) on {date_time} - irrigate immediately")
        if temp < 5:
            alerts.append(f"Frost risk ({temp}C) on {date_time} - cover your crops")
        if wind > 40:
            alerts.append(f"Strong winds ({round(wind*3.6)}km/h) on {date_time} - secure structures")
        if humidity > 85 and temp > 25:
            alerts.append(f"Fungal disease risk (high humidity {humidity}%) on {date_time} - consider fungicide")

    if not alerts:
        alerts.append("No weather risks detected. Conditions look good.")

    return {
        "city": city,
        "forecast": forecasts,
        "alerts": alerts,
        "total_alerts": len(alerts)
    }
    
@app.get("/market/{district}")
def get_market_prices(district: str):
    # Sample mandi price data for demo
    # In production, this pulls from Agmarknet/data.gov.in API
    market_data = {
        "pune": [
            {"crop": "Soybean", "price_today": 4800, "price_last_week": 4600, "unit": "per quintal"},
            {"crop": "Cotton", "price_today": 7200, "price_last_week": 7500, "unit": "per quintal"},
            {"crop": "Wheat", "price_today": 2400, "price_last_week": 2350, "unit": "per quintal"},
            {"crop": "Maize", "price_today": 2100, "price_last_week": 2000, "unit": "per quintal"},
            {"crop": "Rice", "price_today": 3800, "price_last_week": 3900, "unit": "per quintal"},
        ],
        "wardha": [
            {"crop": "Soybean", "price_today": 4750, "price_last_week": 4500, "unit": "per quintal"},
            {"crop": "Cotton", "price_today": 7100, "price_last_week": 7300, "unit": "per quintal"},
            {"crop": "Wheat", "price_today": 2350, "price_last_week": 2300, "unit": "per quintal"},
            {"crop": "Maize", "price_today": 2050, "price_last_week": 1950, "unit": "per quintal"},
            {"crop": "Jowar", "price_today": 3200, "price_last_week": 3100, "unit": "per quintal"},
        ],
        "nagpur": [
            {"crop": "Soybean", "price_today": 4900, "price_last_week": 4700, "unit": "per quintal"},
            {"crop": "Cotton", "price_today": 7300, "price_last_week": 7400, "unit": "per quintal"},
            {"crop": "Orange", "price_today": 5500, "price_last_week": 5200, "unit": "per quintal"},
            {"crop": "Wheat", "price_today": 2450, "price_last_week": 2400, "unit": "per quintal"},
            {"crop": "Rice", "price_today": 3750, "price_last_week": 3800, "unit": "per quintal"},
        ],
    }

    district_lower = district.lower()

    if district_lower not in market_data:
        return {"error": f"District '{district}' not found. Available: {list(market_data.keys())}"}

    prices = market_data[district_lower]
    result = []

    for crop in prices:
        diff = crop["price_today"] - crop["price_last_week"]
        percent = round((diff / crop["price_last_week"]) * 100, 1)

        if diff > 0:
            trend = "up"
            advice = "Good time to sell"
        elif diff < 0:
            trend = "down"
            advice = "Hold if possible, prices dropping"
        else:
            trend = "stable"
            advice = "Prices steady"

        result.append({
            "crop": crop["crop"],
            "price_today": crop["price_today"],
            "price_last_week": crop["price_last_week"],
            "change": diff,
            "change_percent": f"{'+' if diff > 0 else ''}{percent}%",
            "trend": trend,
            "unit": crop["unit"],
            "advice": advice
        })

    return {
        "district": district,
        "prices": result,
        "last_updated": "2026-04-11"
    }


# ── Risk Score ────────────────────────────────────────────────────────────────

class RiskScoreRequest(BaseModel):
    crop: str
    district: str
    season: str   # kharif | rabi | zaid


def _compute_weather_risk(city: str) -> int:
    """Return 0–100 weather risk score. Falls back to 50 if API fails."""
    try:
        url = (
            f"http://api.openweathermap.org/data/2.5/forecast"
            f"?q={city},IN&appid={WEATHER_KEY}&units=metric"
        )
        resp = requests.get(url, timeout=5)
        if resp.status_code != 200:
            return 50
        data = resp.json()
        risk = 0
        count = 0
        for item in data["list"][:8]:
            temp = item["main"]["temp"]
            humidity = item["main"]["humidity"]
            rain = item.get("rain", {}).get("3h", 0)
            wind = item["wind"]["speed"] * 3.6
            item_risk = 0
            if rain > 10: item_risk += 30
            elif rain > 5: item_risk += 15
            if temp > 40: item_risk += 25
            if temp < 5: item_risk += 20
            if humidity > 85 and temp > 25: item_risk += 20
            if wind > 40: item_risk += 15
            risk += item_risk
            count += 1
        return min(100, int(risk / max(count, 1)))
    except Exception:
        return 50


def _compute_market_volatility(district: str) -> int:
    """Return 0–100 market volatility from price change percentages."""
    d = district.lower()
    market_data = {
        "pune": [
            {"price_today": 4800, "price_last_week": 4600},
            {"price_today": 7200, "price_last_week": 7500},
            {"price_today": 2400, "price_last_week": 2350},
            {"price_today": 2100, "price_last_week": 2000},
            {"price_today": 3800, "price_last_week": 3900},
        ],
        "wardha": [
            {"price_today": 4750, "price_last_week": 4500},
            {"price_today": 7100, "price_last_week": 7300},
            {"price_today": 2350, "price_last_week": 2300},
            {"price_today": 2050, "price_last_week": 1950},
            {"price_today": 3200, "price_last_week": 3100},
        ],
        "nagpur": [
            {"price_today": 4900, "price_last_week": 4700},
            {"price_today": 7300, "price_last_week": 7400},
            {"price_today": 5500, "price_last_week": 5200},
            {"price_today": 2450, "price_last_week": 2400},
            {"price_today": 3750, "price_last_week": 3800},
        ],
    }
    prices = market_data.get(d, market_data["pune"])
    total_pct = sum(
        abs((p["price_today"] - p["price_last_week"]) / p["price_last_week"] * 100)
        for p in prices
    )
    avg_pct = total_pct / len(prices)
    # 0% change → 0 risk, 10% change → 100 risk (clamped)
    return min(100, int(avg_pct * 10))


@app.post("/risk-score")
def get_risk_score(req: RiskScoreRequest):
    crop    = req.crop.strip()
    district = req.district.strip().lower()
    season  = req.season.strip().lower()

    if season not in ("kharif", "rabi", "zaid"):
        season = "kharif"

    # 1. Weather risk (uses city = district as proxy)
    weather_risk = _compute_weather_risk(district)

    # 2. Market volatility
    market_risk = _compute_market_volatility(district)

    # 3. Pest probability
    crop_pests = PEST_PROB.get(crop, PEST_PROB.get("default", {}))
    pest_risk  = crop_pests.get(season, 50)

    # 4. Soil suitability → invert to get soil risk
    district_soil = SOIL_SUIT.get(district, SOIL_SUIT.get("default", {}))
    soil_suit  = district_soil.get(crop, district_soil.get("default", 65))
    soil_risk  = 100 - soil_suit

    # Weighted formula
    score = int(
        weather_risk   * 0.35 +
        market_risk    * 0.25 +
        pest_risk      * 0.25 +
        soil_risk      * 0.15
    )
    score = max(0, min(100, score))

    # Color band
    if score <= 40:
        band = "green"
        band_label = "Low Risk"
    elif score <= 70:
        band = "yellow"
        band_label = "Moderate Risk"
    else:
        band = "red"
        band_label = "High Risk"

    # Identify dominant risk factor
    factors = {
        "Weather":     weather_risk,
        "Market":      market_risk,
        "Pest":        pest_risk,
        "Soil":        soil_risk,
    }
    top_factor = max(factors, key=lambda k: factors[k])
    explanation = f"{top_factor} conditions are the primary driver of risk for {crop} in {district.title()} this {season} season."

    return {
        "crop":           crop,
        "district":       district,
        "season":         season,
        "overall_score":  score,
        "color_band":     band,
        "band_label":     band_label,
        "explanation":    explanation,
        "breakdown": {
            "weather_risk":  weather_risk,
            "market_risk":   market_risk,
            "pest_risk":     pest_risk,
            "soil_risk":     soil_risk,
        }
    }