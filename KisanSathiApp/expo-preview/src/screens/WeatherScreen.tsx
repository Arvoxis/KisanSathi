import React from 'react';
import { View, Text, ScrollView, StyleSheet, FlatList } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { TopBar } from '../components/TopBar';
import { SectionHeader } from '../components/SectionHeader';
import { Colors } from '../theme/colors';

interface WeatherDay {
  day: string;
  emoji: string;
  condition: string;
  tempMax: number;
  tempMin: number;
  humidity: number;
  rainChance: number;
  windSpeed: number;
}

const forecast: WeatherDay[] = [
  { day: 'Monday', emoji: '☀️', condition: 'Sunny', tempMax: 38, tempMin: 26, humidity: 45, rainChance: 10, windSpeed: 12 },
  { day: 'Tuesday', emoji: '⛅', condition: 'Partly Cloudy', tempMax: 36, tempMin: 25, humidity: 52, rainChance: 25, windSpeed: 15 },
  { day: 'Wednesday', emoji: '🌧', condition: 'Rainy', tempMax: 32, tempMin: 24, humidity: 78, rainChance: 80, windSpeed: 20 },
  { day: 'Thursday', emoji: '⛈', condition: 'Stormy', tempMax: 30, tempMin: 23, humidity: 85, rainChance: 90, windSpeed: 30 },
  { day: 'Friday', emoji: '🌤', condition: 'Clear', tempMax: 34, tempMin: 24, humidity: 55, rainChance: 15, windSpeed: 10 },
  { day: 'Saturday', emoji: '☀️', condition: 'Sunny', tempMax: 37, tempMin: 25, humidity: 42, rainChance: 5, windSpeed: 8 },
  { day: 'Sunday', emoji: '⛅', condition: 'Partly Cloudy', tempMax: 35, tempMin: 25, humidity: 50, rainChance: 20, windSpeed: 14 },
];

const alerts = [
  { emoji: '🌡', title: 'Heatwave Alert', message: 'Temperatures above 40°C expected. Protect crops and livestock.', severity: 'HIGH' },
  { emoji: '🌧', title: 'Heavy Rain Expected', message: 'Heavy rainfall in 3 days. Ensure proper drainage in fields.', severity: 'MODERATE' },
];

export const WeatherScreen = ({ navigation }: any) => {
  const today = forecast[0];

  return (
    <View style={styles.container}>
      <TopBar title="🌦 Weather Alerts" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {/* Today Hero */}
        <LinearGradient
          colors={today.condition === 'Sunny' ? ['#FF9800', '#FFC107'] : [Colors.PrimaryGreen, Colors.PrimaryGreenLight]}
          style={styles.heroCard}
        >
          <Text style={styles.heroLabel}>Today</Text>
          <View style={styles.heroRow}>
            <View>
              <Text style={styles.heroTemp}>{today.tempMax}°C</Text>
              <Text style={styles.heroCondition}>{today.condition}</Text>
            </View>
            <Text style={styles.heroEmoji}>{today.emoji}</Text>
          </View>
          <View style={styles.heroStats}>
            <WeatherStat emoji="💧" label="Humidity" value={`${today.humidity}%`} />
            <WeatherStat emoji="🌧" label="Rain" value={`${today.rainChance}%`} />
            <WeatherStat emoji="💨" label="Wind" value={`${today.windSpeed} km/h`} />
            <WeatherStat emoji="🌡" label="Min" value={`${today.tempMin}°C`} />
          </View>
        </LinearGradient>

        {/* Alerts */}
        <SectionHeader title="Active Alerts" emoji="🚨" />
        {alerts.map((a, i) => (
          <View key={i} style={[styles.alertCard, { borderLeftColor: a.severity === 'HIGH' ? Colors.ErrorRed : Colors.WarningOrange }]}>
            <Text style={{ fontSize: 28 }}>{a.emoji}</Text>
            <View style={{ flex: 1, marginLeft: 12 }}>
              <Text style={styles.alertTitle}>{a.title}</Text>
              <Text style={styles.alertMsg}>{a.message}</Text>
            </View>
          </View>
        ))}

        {/* 7 Day Forecast */}
        <View style={{ marginTop: 16 }}>
          <SectionHeader title="7-Day Forecast" emoji="📅" />
        </View>
        <FlatList
          horizontal
          data={forecast}
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={{ paddingVertical: 8 }}
          keyExtractor={(_, i) => i.toString()}
          renderItem={({ item }) => (
            <View style={styles.forecastCard}>
              <Text style={styles.fcDay}>{item.day.slice(0, 3)}</Text>
              <Text style={{ fontSize: 32, marginVertical: 8 }}>{item.emoji}</Text>
              <Text style={styles.fcMax}>{item.tempMax}°</Text>
              <Text style={styles.fcMin}>{item.tempMin}°</Text>
              {item.rainChance > 30 && (
                <Text style={styles.fcRain}>💧{item.rainChance}%</Text>
              )}
            </View>
          )}
        />

        {/* Detailed Forecast */}
        <View style={{ marginTop: 16 }}>
          <SectionHeader title="Detailed Forecast" emoji="📋" />
        </View>
        {forecast.map((d, i) => (
          <View key={i} style={styles.detailRow}>
            <View style={{ flexDirection: 'row', alignItems: 'center', flex: 1 }}>
              <Text style={{ fontSize: 28 }}>{d.emoji}</Text>
              <View style={{ marginLeft: 12 }}>
                <Text style={styles.detailDay}>{d.day}</Text>
                <Text style={styles.detailCond}>{d.condition}</Text>
              </View>
            </View>
            <View style={{ alignItems: 'flex-end' }}>
              <Text style={styles.detailTemp}>{d.tempMax}° / {d.tempMin}°</Text>
              <Text style={[styles.detailRain, d.rainChance > 50 && { color: Colors.RainyBlue }]}>
                💧 {d.rainChance}%
              </Text>
            </View>
          </View>
        ))}
      </ScrollView>
    </View>
  );
};

const WeatherStat = ({ emoji, label, value }: { emoji: string; label: string; value: string }) => (
  <View style={{ alignItems: 'center' }}>
    <Text style={{ fontSize: 20 }}>{emoji}</Text>
    <Text style={{ color: '#fff', fontWeight: '700', fontSize: 14, marginTop: 4 }}>{value}</Text>
    <Text style={{ color: 'rgba(255,255,255,0.7)', fontSize: 11 }}>{label}</Text>
  </View>
);

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40 },
  heroCard: { borderRadius: 24, padding: 24, marginBottom: 20 },
  heroLabel: { color: 'rgba(255,255,255,0.8)', fontSize: 16, fontWeight: '600' },
  heroRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginTop: 8 },
  heroTemp: { fontSize: 48, fontWeight: '800', color: '#fff' },
  heroCondition: { color: 'rgba(255,255,255,0.9)', fontSize: 16 },
  heroEmoji: { fontSize: 64 },
  heroStats: { flexDirection: 'row', justifyContent: 'space-evenly', marginTop: 20 },
  alertCard: { flexDirection: 'row', backgroundColor: '#fff', borderRadius: 16, padding: 16, marginBottom: 10, borderLeftWidth: 4, elevation: 2, shadowColor: '#000', shadowOpacity: 0.08, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  alertTitle: { fontSize: 16, fontWeight: '700', color: Colors.PrimaryGreenDark },
  alertMsg: { fontSize: 13, color: Colors.TextSecondary, marginTop: 4 },
  forecastCard: { width: 100, backgroundColor: '#fff', borderRadius: 16, padding: 12, marginRight: 12, alignItems: 'center', elevation: 2, shadowColor: '#000', shadowOpacity: 0.08, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  fcDay: { fontSize: 13, color: Colors.TextSecondary },
  fcMax: { fontSize: 16, fontWeight: '700', color: Colors.PrimaryGreenDark },
  fcMin: { fontSize: 13, color: Colors.TextSecondary },
  fcRain: { fontSize: 12, color: Colors.RainyBlue, marginTop: 4 },
  detailRow: { flexDirection: 'row', backgroundColor: '#fff', borderRadius: 16, padding: 16, marginBottom: 10, alignItems: 'center', elevation: 2, shadowColor: '#000', shadowOpacity: 0.08, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  detailDay: { fontSize: 15, fontWeight: '600', color: Colors.PrimaryGreenDark },
  detailCond: { fontSize: 13, color: Colors.TextSecondary },
  detailTemp: { fontSize: 15, fontWeight: '700', color: Colors.OnBackgroundLight },
  detailRain: { fontSize: 12, color: Colors.TextSecondary },
});
