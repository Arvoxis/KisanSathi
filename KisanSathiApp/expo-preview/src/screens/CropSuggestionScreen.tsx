import React, { useState } from 'react';
import {
  View, Text, ScrollView, TouchableOpacity, StyleSheet, Platform, TextInput,
} from 'react-native';
import { StatusBar } from 'expo-status-bar';
import { Colors } from '../theme/colors';

// Simulated environment data (would come from cached weather/market APIs)
const envData = {
  temperature: 34,
  rainfall: 850,
  humidity: 65,
  season: 'Kharif',
  region: 'Northern Plains',
};

interface CropProfile {
  name: string;
  nameHindi: string;
  season: string[];
  minRainfall: number;
  maxRainfall: number;
  idealTemp: [number, number];
  waterReq: 'Low' | 'Medium' | 'High';
  baseCost: number;
  baseYield: number;
  marketPrice: number;
  pricetrend: 'rising' | 'stable' | 'falling';
  pestRisk: number; // 0-100
  soilTypes: string[];
}

const cropDatabase: CropProfile[] = [
  {
    name: 'Rice (Paddy)', nameHindi: 'धान', season: ['Kharif'],
    minRainfall: 750, maxRainfall: 2000, idealTemp: [20, 37],
    waterReq: 'High', baseCost: 12000, baseYield: 22, marketPrice: 2183,
    pricetrend: 'rising', pestRisk: 45, soilTypes: ['Clay', 'Loamy'],
  },
  {
    name: 'Soybean', nameHindi: 'सोयाबीन', season: ['Kharif'],
    minRainfall: 600, maxRainfall: 1200, idealTemp: [25, 35],
    waterReq: 'Medium', baseCost: 8000, baseYield: 9, marketPrice: 4600,
    pricetrend: 'stable', pestRisk: 35, soilTypes: ['Loamy', 'Sandy Loam'],
  },
  {
    name: 'Cotton', nameHindi: 'कपास', season: ['Kharif'],
    minRainfall: 500, maxRainfall: 1000, idealTemp: [25, 40],
    waterReq: 'Medium', baseCost: 18000, baseYield: 10, marketPrice: 6620,
    pricetrend: 'rising', pestRisk: 62, soilTypes: ['Black', 'Loamy'],
  },
  {
    name: 'Maize', nameHindi: 'मक्का', season: ['Kharif', 'Rabi'],
    minRainfall: 500, maxRainfall: 1000, idealTemp: [21, 35],
    waterReq: 'Medium', baseCost: 7000, baseYield: 18, marketPrice: 2090,
    pricetrend: 'stable', pestRisk: 30, soilTypes: ['Loamy', 'Sandy Loam'],
  },
  {
    name: 'Groundnut', nameHindi: 'मूंगफली', season: ['Kharif'],
    minRainfall: 400, maxRainfall: 800, idealTemp: [25, 35],
    waterReq: 'Low', baseCost: 10000, baseYield: 8, marketPrice: 5550,
    pricetrend: 'rising', pestRisk: 28, soilTypes: ['Sandy Loam', 'Red'],
  },
  {
    name: 'Wheat', nameHindi: 'गेहूं', season: ['Rabi'],
    minRainfall: 250, maxRainfall: 600, idealTemp: [12, 25],
    waterReq: 'Medium', baseCost: 10000, baseYield: 20, marketPrice: 2275,
    pricetrend: 'stable', pestRisk: 22, soilTypes: ['Loamy', 'Clay'],
  },
  {
    name: 'Mustard', nameHindi: 'सरसों', season: ['Rabi'],
    minRainfall: 200, maxRainfall: 500, idealTemp: [10, 25],
    waterReq: 'Low', baseCost: 7000, baseYield: 7, marketPrice: 5200,
    pricetrend: 'falling', pestRisk: 18, soilTypes: ['Loamy', 'Sandy'],
  },
  {
    name: 'Watermelon', nameHindi: 'तरबूज़', season: ['Zaid'],
    minRainfall: 200, maxRainfall: 400, idealTemp: [28, 40],
    waterReq: 'High', baseCost: 15000, baseYield: 120, marketPrice: 800,
    pricetrend: 'rising', pestRisk: 40, soilTypes: ['Sandy Loam'],
  },
];

// Smart scoring engine
function scoreCrop(crop: CropProfile, soil: string, season: string, landAcres: number, overallRisk: number): {
  score: number;
  profit: number;
  reasons: string[];
  riskLevel: 'Low' | 'Medium' | 'High';
} {
  let score = 50;
  const reasons: string[] = [];

  // Season match
  if (!crop.season.includes(season)) return { score: 0, profit: 0, reasons: ['Not suitable for this season'], riskLevel: 'High' };
  score += 10;

  // Temperature suitability
  if (envData.temperature >= crop.idealTemp[0] && envData.temperature <= crop.idealTemp[1]) {
    score += 12;
    reasons.push(`Temperature (${envData.temperature}°C) is ideal`);
  } else {
    score -= 10;
  }

  // Rainfall match
  if (envData.rainfall >= crop.minRainfall && envData.rainfall <= crop.maxRainfall) {
    score += 10;
    reasons.push('Rainfall pattern matches');
  } else if (envData.rainfall < crop.minRainfall) {
    score -= 8;
    reasons.push('Below ideal rainfall — needs irrigation');
  }

  // Soil compatibility
  if (crop.soilTypes.some(s => s.toLowerCase().includes(soil.toLowerCase()))) {
    score += 10;
    reasons.push(`Good for ${soil} soil`);
  } else {
    score -= 5;
  }

  // Market price trend
  if (crop.pricetrend === 'rising') {
    score += 8;
    reasons.push('Market price is trending up');
  } else if (crop.pricetrend === 'falling') {
    score -= 5;
    reasons.push('Market price declining');
  }

  // Pest risk adjustment
  const adjustedPestRisk = (crop.pestRisk + overallRisk) / 2;
  if (adjustedPestRisk < 30) {
    score += 8;
    reasons.push('Low pest/disease risk');
  } else if (adjustedPestRisk > 55) {
    score -= 6;
    reasons.push('Higher pest risk — needs monitoring');
  }

  // Water requirement vs rainfall
  if (crop.waterReq === 'Low') {
    score += 5;
    reasons.push('Low water requirement');
  } else if (crop.waterReq === 'High' && envData.rainfall < 700) {
    score -= 5;
  }

  // Risk-based adjustment
  if (overallRisk > 60) {
    // High overall risk — prefer safer crops
    if (crop.pestRisk < 35 && crop.waterReq !== 'High') {
      score += 8;
      reasons.push('Safer choice given current risk conditions');
    }
  }

  // Profit calculation
  const revenue = crop.baseYield * crop.marketPrice * landAcres;
  const cost = crop.baseCost * landAcres;
  const profit = revenue - cost;

  // Determine risk level
  const effectiveRisk = adjustedPestRisk + (crop.pricetrend === 'falling' ? 10 : 0);
  const riskLevel = effectiveRisk < 30 ? 'Low' : effectiveRisk < 55 ? 'Medium' : 'High';

  return { score: Math.min(100, Math.max(0, score)), profit, reasons: reasons.slice(0, 3), riskLevel };
}

export const CropSuggestionScreen = ({ navigation }: any) => {
  const [soil, setSoil] = useState('Loamy');
  const [season, setSeason] = useState('Kharif');
  const [landSize, setLandSize] = useState('2');
  const [showResults, setShowResults] = useState(false);
  const overallRisk = 42; // Would come from CropRisk module

  const soilTypes = ['Loamy', 'Clay', 'Sandy', 'Black', 'Red'];
  const seasons = ['Kharif', 'Rabi', 'Zaid'];

  const getRecommendations = () => {
    const acres = parseFloat(landSize) || 1;
    return cropDatabase
      .map(crop => ({
        ...crop,
        ...scoreCrop(crop, soil, season, acres, overallRisk),
      }))
      .filter(c => c.score > 0)
      .sort((a, b) => b.score - a.score)
      .slice(0, 3);
  };

  const recommendations = showResults ? getRecommendations() : [];

  const riskColor = (level: string) =>
    level === 'Low' ? Colors.RiskLow : level === 'High' ? Colors.RiskHigh : Colors.RiskModerate;

  return (
    <View style={styles.container}>
      <StatusBar style="dark" />

      <View style={styles.topBar}>
        <TouchableOpacity onPress={() => navigation.goBack()}>
          <Text style={styles.backText}>Back</Text>
        </TouchableOpacity>
        <Text style={styles.title}>Smart Crop Suggestion</Text>
        <View style={{ width: 40 }} />
      </View>

      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        {/* Context Card */}
        <View style={styles.contextCard}>
          <Text style={styles.contextTitle}>Current Conditions</Text>
          <View style={styles.contextRow}>
            <ContextItem label="Temp" value={`${envData.temperature}°C`} />
            <ContextItem label="Rain" value={`${envData.rainfall}mm`} />
            <ContextItem label="Humidity" value={`${envData.humidity}%`} />
            <ContextItem label="Risk" value={`${overallRisk}/100`} />
          </View>
        </View>

        {/* Inputs */}
        <View style={styles.card}>
          <Text style={styles.cardTitle}>Your Farm Details</Text>

          <Text style={styles.label}>Season</Text>
          <View style={styles.chipRow}>
            {seasons.map(s => (
              <TouchableOpacity
                key={s}
                style={[styles.chip, season === s && styles.chipActive]}
                onPress={() => setSeason(s)}
              >
                <Text style={[styles.chipText, season === s && styles.chipTextActive]}>{s}</Text>
              </TouchableOpacity>
            ))}
          </View>

          <Text style={styles.label}>Soil Type</Text>
          <View style={styles.chipRow}>
            {soilTypes.map(s => (
              <TouchableOpacity
                key={s}
                style={[styles.chip, soil === s && styles.chipActive]}
                onPress={() => setSoil(s)}
              >
                <Text style={[styles.chipText, soil === s && styles.chipTextActive]}>{s}</Text>
              </TouchableOpacity>
            ))}
          </View>

          <Text style={styles.label}>Land Size (acres)</Text>
          <TextInput
            style={styles.input}
            value={landSize}
            onChangeText={setLandSize}
            keyboardType="numeric"
            placeholder="e.g. 2"
            placeholderTextColor={Colors.TextMuted}
          />

          <TouchableOpacity
            style={styles.button}
            onPress={() => setShowResults(true)}
            activeOpacity={0.85}
          >
            <Text style={styles.buttonText}>Get Recommendations</Text>
          </TouchableOpacity>
        </View>

        {/* Results */}
        {showResults && recommendations.length > 0 && (
          <>
            <Text style={styles.sectionTitle}>
              Top {recommendations.length} Recommendations
            </Text>
            <Text style={styles.sectionSub}>
              Based on {season} season, {soil.toLowerCase()} soil, weather, and market data
            </Text>

            {recommendations.map((crop, i) => {
              const isTop = i === 0;
              const rColor = riskColor(crop.riskLevel);
              const profitFormatted = crop.profit >= 100000
                ? `${(crop.profit / 100000).toFixed(1)}L`
                : `${(crop.profit / 1000).toFixed(0)}K`;

              return (
                <View
                  key={crop.name}
                  style={[styles.resultCard, isTop && styles.resultCardTop]}
                >
                  {isTop && (
                    <View style={styles.rankBadge}>
                      <Text style={styles.rankText}>Best Match</Text>
                    </View>
                  )}

                  <View style={styles.resultHeader}>
                    <View style={{ flex: 1 }}>
                      <Text style={styles.cropName}>{crop.name}</Text>
                      <Text style={styles.cropHindi}>{crop.nameHindi}</Text>
                    </View>
                    <View style={{ alignItems: 'flex-end' }}>
                      <Text style={styles.profitValue}>₹{profitFormatted}</Text>
                      <Text style={styles.profitLabel}>est. profit</Text>
                    </View>
                  </View>

                  <View style={styles.metaRow}>
                    <View style={[styles.metaBadge, { backgroundColor: rColor + '14' }]}>
                      <Text style={[styles.metaText, { color: rColor }]}>{crop.riskLevel} Risk</Text>
                    </View>
                    <View style={styles.metaBadge}>
                      <Text style={styles.metaText}>Water: {crop.waterReq}</Text>
                    </View>
                    <View style={styles.metaBadge}>
                      <Text style={styles.metaText}>₹{crop.marketPrice}/qtl</Text>
                    </View>
                  </View>

                  {/* Reasons */}
                  <View style={styles.reasonsBox}>
                    {crop.reasons.map((r, j) => (
                      <Text key={j} style={styles.reasonText}>• {r}</Text>
                    ))}
                  </View>

                  {/* Score bar */}
                  <View style={styles.scoreRow}>
                    <Text style={styles.scoreLabel}>Match Score</Text>
                    <View style={styles.scoreTrack}>
                      <View style={[styles.scoreFill, { width: `${crop.score}%` }]} />
                    </View>
                    <Text style={styles.scoreValue}>{crop.score}%</Text>
                  </View>
                </View>
              );
            })}
          </>
        )}

        <View style={{ height: 30 }} />
      </ScrollView>
    </View>
  );
};

const ContextItem = ({ label, value }: { label: string; value: string }) => (
  <View style={{ alignItems: 'center', flex: 1 }}>
    <Text style={{ fontSize: 15, fontWeight: '600', color: Colors.TextPrimary }}>{value}</Text>
    <Text style={{ fontSize: 11, color: Colors.TextSecondary, marginTop: 2 }}>{label}</Text>
  </View>
);

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.Background },
  topBar: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between',
    paddingTop: Platform.OS === 'ios' ? 56 : 42, paddingHorizontal: 16, paddingBottom: 10,
  },
  backText: { fontSize: 15, color: Colors.PrimaryGreen, fontWeight: '500' },
  title: { fontSize: 17, fontWeight: '600', color: Colors.TextPrimary },
  content: { paddingHorizontal: 16, paddingTop: 8 },
  contextCard: {
    backgroundColor: Colors.PrimaryGreen, borderRadius: 12, padding: 16, marginBottom: 12,
  },
  contextTitle: { fontSize: 13, color: 'rgba(255,255,255,0.7)', marginBottom: 10 },
  contextRow: { flexDirection: 'row' },
  card: {
    backgroundColor: '#fff', borderRadius: 12, padding: 18, marginBottom: 12,
    borderWidth: 1, borderColor: '#EEEEEE',
  },
  cardTitle: { fontSize: 16, fontWeight: '600', color: Colors.TextPrimary, marginBottom: 14 },
  label: { fontSize: 13, fontWeight: '500', color: Colors.TextSecondary, marginBottom: 6, marginTop: 10 },
  chipRow: { flexDirection: 'row', flexWrap: 'wrap', gap: 6 },
  chip: {
    paddingHorizontal: 14, paddingVertical: 7, borderRadius: 8,
    backgroundColor: '#F5F5F5', borderWidth: 1, borderColor: '#E0E0E0',
  },
  chipActive: { backgroundColor: Colors.PrimaryGreen, borderColor: Colors.PrimaryGreen },
  chipText: { fontSize: 13, color: Colors.TextPrimary },
  chipTextActive: { color: '#fff', fontWeight: '600' },
  input: {
    height: 46, borderRadius: 10, backgroundColor: '#F5F5F5', paddingHorizontal: 14,
    fontSize: 16, color: Colors.TextPrimary, borderWidth: 1, borderColor: '#E0E0E0',
  },
  button: {
    height: 48, borderRadius: 10, backgroundColor: Colors.PrimaryGreen,
    justifyContent: 'center', alignItems: 'center', marginTop: 18,
  },
  buttonText: { color: '#fff', fontSize: 15, fontWeight: '600' },
  sectionTitle: { fontSize: 17, fontWeight: '600', color: Colors.TextPrimary, marginTop: 8, marginBottom: 2 },
  sectionSub: { fontSize: 12, color: Colors.TextSecondary, marginBottom: 12, lineHeight: 16 },
  resultCard: {
    backgroundColor: '#fff', borderRadius: 12, padding: 16, marginBottom: 10,
    borderWidth: 1, borderColor: '#EEEEEE',
  },
  resultCardTop: { borderColor: Colors.PrimaryGreen, borderWidth: 1.5 },
  rankBadge: {
    backgroundColor: Colors.PrimaryGreen + '12', paddingHorizontal: 10, paddingVertical: 3,
    borderRadius: 4, alignSelf: 'flex-start', marginBottom: 8,
  },
  rankText: { fontSize: 11, fontWeight: '600', color: Colors.PrimaryGreen },
  resultHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'flex-start' },
  cropName: { fontSize: 17, fontWeight: '600', color: Colors.TextPrimary },
  cropHindi: { fontSize: 13, color: Colors.TextSecondary, marginTop: 1 },
  profitValue: { fontSize: 18, fontWeight: '700', color: Colors.PrimaryGreen },
  profitLabel: { fontSize: 11, color: Colors.TextSecondary },
  metaRow: { flexDirection: 'row', gap: 6, marginTop: 10 },
  metaBadge: { backgroundColor: '#F5F5F5', paddingHorizontal: 8, paddingVertical: 4, borderRadius: 4 },
  metaText: { fontSize: 11, fontWeight: '500', color: Colors.TextSecondary },
  reasonsBox: { marginTop: 10, backgroundColor: '#FAFAFA', borderRadius: 8, padding: 10 },
  reasonText: { fontSize: 12, color: Colors.TextPrimary, lineHeight: 18 },
  scoreRow: { flexDirection: 'row', alignItems: 'center', marginTop: 10, gap: 8 },
  scoreLabel: { fontSize: 11, color: Colors.TextSecondary, width: 70 },
  scoreTrack: { flex: 1, height: 4, borderRadius: 2, backgroundColor: '#EEEEEE' },
  scoreFill: { height: 4, borderRadius: 2, backgroundColor: Colors.PrimaryGreen },
  scoreValue: { fontSize: 12, fontWeight: '600', color: Colors.PrimaryGreen, width: 32, textAlign: 'right' },
});
