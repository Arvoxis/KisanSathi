import React, { useState } from 'react';
import { View, Text, ScrollView, TouchableOpacity, StyleSheet, Dimensions } from 'react-native';
import Svg, { Circle } from 'react-native-svg';
import { TopBar } from '../components/TopBar';
import { SectionHeader } from '../components/SectionHeader';
import { Colors } from '../theme/colors';

const { width } = Dimensions.get('window');

const cropOptions = ['Rice', 'Wheat', 'Cotton', 'Soybean'];
const riskData = [
  { overall: 42, weather: 65, market: 35, pest: 48, soil: 20, name: 'Rice (Kharif)', nameHindi: 'धान (खरीफ)' },
  { overall: 28, weather: 30, market: 25, pest: 35, soil: 22, name: 'Wheat (Rabi)', nameHindi: 'गेहूं (रबी)' },
  { overall: 58, weather: 45, market: 70, pest: 55, soil: 62, name: 'Cotton (Kharif)', nameHindi: 'कपास (खरीफ)' },
  { overall: 45, weather: 40, market: 55, pest: 42, soil: 43, name: 'Soybean (Kharif)', nameHindi: 'सोयाबीन (खरीफ)' },
];

const RiskGauge = ({ score, size = 180 }: { score: number; size?: number }) => {
  const strokeWidth = 14;
  const radius = (size - strokeWidth) / 2;
  const circumference = 2 * Math.PI * radius;
  const progress = (score / 100) * circumference;
  const color = score <= 30 ? Colors.RiskLow : score <= 60 ? Colors.RiskModerate : Colors.RiskHigh;
  const label = score <= 30 ? 'Low Risk' : score <= 60 ? 'Moderate Risk' : 'High Risk';

  return (
    <View style={{ alignItems: 'center' }}>
      <Svg width={size} height={size}>
        <Circle
          cx={size / 2} cy={size / 2} r={radius}
          stroke={Colors.SecondaryGreenLight}
          strokeWidth={strokeWidth}
          fill="transparent"
        />
        <Circle
          cx={size / 2} cy={size / 2} r={radius}
          stroke={color}
          strokeWidth={strokeWidth}
          fill="transparent"
          strokeDasharray={`${progress} ${circumference - progress}`}
          strokeDashoffset={circumference / 4}
          strokeLinecap="round"
          rotation="-90"
          origin={`${size / 2}, ${size / 2}`}
        />
      </Svg>
      <View style={{ position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, justifyContent: 'center', alignItems: 'center' }}>
        <Text style={{ fontSize: 42, fontWeight: '800', color }}>{score}</Text>
        <Text style={{ fontSize: 13, color: Colors.TextSecondary }}>{label}</Text>
      </View>
    </View>
  );
};

const RiskBar = ({ label, score }: { label: string; score: number }) => {
  const color = score <= 30 ? Colors.RiskLow : score <= 60 ? Colors.RiskModerate : Colors.RiskHigh;
  return (
    <View style={barStyles.container}>
      <View style={barStyles.labelRow}>
        <Text style={barStyles.label}>{label}</Text>
        <Text style={[barStyles.score, { color }]}>{score}/100</Text>
      </View>
      <View style={barStyles.track}>
        <View style={[barStyles.fill, { width: `${score}%`, backgroundColor: color }]} />
      </View>
    </View>
  );
};

const barStyles = StyleSheet.create({
  container: { marginBottom: 16 },
  labelRow: { flexDirection: 'row', justifyContent: 'space-between', marginBottom: 6 },
  label: { fontSize: 14, fontWeight: '600', color: Colors.OnBackgroundLight },
  score: { fontSize: 14, fontWeight: '700' },
  track: { height: 8, borderRadius: 4, backgroundColor: Colors.SecondaryGreenLight },
  fill: { height: 8, borderRadius: 4 },
});

export const CropRiskScreen = ({ navigation }: any) => {
  const [selectedIdx, setSelectedIdx] = useState(0);
  const current = riskData[selectedIdx];

  const recommendations = current.overall > 60
    ? ['Consider diversifying crops to reduce risk', 'Apply preventive pest management', 'Monitor weather closely for next 7 days', 'Ensure adequate irrigation backup']
    : current.overall > 30
    ? ['Monitor weather alerts regularly', 'Keep pest control supplies ready', 'Check market prices before harvesting', 'Maintain soil health with organic inputs']
    : ['Current conditions are favorable', 'Continue regular crop monitoring', 'Follow standard farming practices', 'Good time for planning next season'];

  return (
    <View style={styles.container}>
      <TopBar title="⚠️ Crop Risk Score" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {/* Crop Selector */}
        <View style={styles.selectorCard}>
          <View style={styles.selectorRow}>
            {cropOptions.map((c, i) => {
              const sel = selectedIdx === i;
              return (
                <TouchableOpacity
                  key={i}
                  style={[styles.selectorChip, sel && styles.selectorChipSel]}
                  onPress={() => setSelectedIdx(i)}
                >
                  <Text style={[styles.selectorText, sel && { color: '#fff' }]}>{c}</Text>
                </TouchableOpacity>
              );
            })}
          </View>
        </View>

        {/* Gauge */}
        <View style={{ alignItems: 'center', marginVertical: 24 }}>
          <RiskGauge score={current.overall} size={220} />
          <Text style={styles.cropLabel}>{current.name}</Text>
          <Text style={styles.cropHindi}>{current.nameHindi}</Text>
        </View>

        {/* Breakdown */}
        <View style={styles.breakdownCard}>
          <SectionHeader title="Risk Breakdown" emoji="📊" />
          <View style={{ marginTop: 16 }}>
            <RiskBar label="🌦 Weather Risk" score={current.weather} />
            <RiskBar label="📈 Market Risk" score={current.market} />
            <RiskBar label="🐛 Pest Risk" score={current.pest} />
            <RiskBar label="🧪 Soil Risk" score={current.soil} />
          </View>
        </View>

        {/* Recommendations */}
        <View style={styles.recsCard}>
          <SectionHeader title="Recommendations" emoji="💡" />
          {recommendations.map((rec, i) => (
            <View key={i} style={styles.recRow}>
              <Text style={{ fontSize: 14 }}>✅ </Text>
              <Text style={styles.recText}>{rec}</Text>
            </View>
          ))}
        </View>
      </ScrollView>
    </View>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40, alignItems: 'center' },
  selectorCard: { backgroundColor: '#fff', borderRadius: 16, padding: 8, width: '100%', elevation: 2, shadowColor: '#000', shadowOpacity: 0.08, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  selectorRow: { flexDirection: 'row', justifyContent: 'space-evenly' },
  selectorChip: { paddingHorizontal: 14, paddingVertical: 8, borderRadius: 10 },
  selectorChipSel: { backgroundColor: Colors.PrimaryGreen },
  selectorText: { fontSize: 13, fontWeight: '600', color: Colors.PrimaryGreenDark },
  cropLabel: { fontSize: 18, fontWeight: '700', color: Colors.PrimaryGreenDark, marginTop: 8 },
  cropHindi: { fontSize: 14, color: Colors.TextSecondary },
  breakdownCard: { backgroundColor: '#fff', borderRadius: 20, padding: 20, width: '100%', elevation: 4, shadowColor: '#000', shadowOpacity: 0.1, shadowRadius: 6, shadowOffset: { width: 0, height: 3 } },
  recsCard: { backgroundColor: Colors.PrimaryGreen + '14', borderRadius: 20, padding: 20, width: '100%', marginTop: 20 },
  recRow: { flexDirection: 'row', alignItems: 'flex-start', paddingVertical: 4 },
  recText: { fontSize: 14, color: Colors.OnBackgroundLight, flex: 1 },
});
