from fastapi import FastAPI
from dotenv import load_dotenv
import requests
import os

load_dotenv()

app = FastAPI(title="KisanSathi Backend")
WEATHER_KEY = "634d8c3318602aa71ad383cdca6d98d9"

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
        "last_updated": "2026-04-10"
    }