import React, { useState } from 'react';
import {
  View, Text, ScrollView, TouchableOpacity, StyleSheet, Platform,
} from 'react-native';
import Svg, { Circle } from 'react-native-svg';
import { StatusBar } from 'expo-status-bar';
import { Colors } from '../theme/colors';

// Mock data
const diagnosis = {
  disease: 'Leaf Blight',
  diseaseHindi: 'पत्ती झुलसा रोग',
  confidence: 87,
  severity: 'MODERATE' as const,
  riskScore: 71,
  remedyHindi: 'मैनकोज़ेब 75% WP @ 2.5 ग्राम/लीटर या कॉपर ऑक्सीक्लोराइड 50% WP @ 3 ग्राम/लीटर का छिड़काव करें। 10 दिन के अंतराल पर छिड़काव करें। संक्रमित पौधों को हटा दें।',
  remedyEnglish: 'Apply Mancozeb 75% WP @ 2.5g/litre or Copper Oxychloride 50% WP @ 3g/litre. Spray at 10-day intervals. Remove infected plant parts.',
  dosage: '2.5g per litre of water. Spray 500 litres per acre. Repeat 2-3 times at 10-day intervals.',
  dosageHindi: '2.5 ग्राम प्रति लीटर पानी। प्रति एकड़ 500 लीटर। 10 दिन के अंतराल पर 2-3 बार दोहराएं।',
};

const RiskGauge = ({ score, size = 160 }: { score: number; size?: number }) => {
  const strokeWidth = 12;
  const radius = (size - strokeWidth) / 2;
  const circumference = 2 * Math.PI * radius;
  const progress = (score / 100) * circumference;
  const color = score <= 30 ? Colors.RiskLow : score <= 60 ? Colors.RiskModerate : Colors.RiskHigh;
  const label = score <= 30 ? 'Low Risk' : score <= 60 ? 'Moderate' : 'High Risk';

  return (
    <View style={{ alignItems: 'center' }}>
      <View style={{ width: size, height: size }}>
        <Svg width={size} height={size}>
          <Circle
            cx={size / 2} cy={size / 2} r={radius}
            stroke="#EEEEEE"
            strokeWidth={strokeWidth}
            fill="transparent"
          />
          <Circle
            cx={size / 2} cy={size / 2} r={radius}
            stroke={color}
            strokeWidth={strokeWidth}
            fill="transparent"
            strokeDasharray={`${progress} ${circumference - progress}`}
            strokeLinecap="round"
            rotation="-90"
            origin={`${size / 2}, ${size / 2}`}
          />
        </Svg>
        <View style={gaugeCenter}>
          <Text style={[{ fontSize: 36, fontWeight: '700', color }]}>{score}</Text>
          <Text style={{ fontSize: 12, color: Colors.TextSecondary }}>out of 100</Text>
        </View>
      </View>
      <View style={[labelBadge, { backgroundColor: color + '14' }]}>
        <Text style={[{ fontSize: 13, fontWeight: '600', color }]}>{label}</Text>
      </View>
    </View>
  );
};

const gaugeCenter: any = {
  position: 'absolute', top: 0, left: 0, right: 0, bottom: 0,
  justifyContent: 'center', alignItems: 'center',
};
const labelBadge: any = {
  paddingHorizontal: 14, paddingVertical: 5, borderRadius: 6, marginTop: 10,
};

export const ResultScreen = ({ navigation }: any) => {
  const [isPlaying, setIsPlaying] = useState(false);

  const sevColor = diagnosis.severity === 'LOW' ? Colors.SeverityLow
    : diagnosis.severity === 'HIGH' ? Colors.SeverityHigh : Colors.SeverityModerate;

  const handleVoice = () => {
    setIsPlaying(!isPlaying);
    if (!isPlaying) {
      setTimeout(() => setIsPlaying(false), 4000);
    }
  };

  return (
    <View style={styles.container}>
      <StatusBar style="dark" />

      {/* Top bar */}
      <View style={styles.topBar}>
        <TouchableOpacity onPress={() => navigation.goBack()}>
          <Text style={styles.backText}>Back</Text>
        </TouchableOpacity>
        <Text style={styles.title}>Scan Result</Text>
        <View style={{ width: 40 }} />
      </View>

      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        {/* Disease */}
        <View style={styles.card}>
          <View style={styles.cardRow}>
            <View style={{ flex: 1 }}>
              <Text style={styles.cardLabel}>Disease Detected</Text>
              <Text style={styles.diseaseName}>{diagnosis.disease}</Text>
              <Text style={styles.diseaseHindi}>{diagnosis.diseaseHindi}</Text>
            </View>
            <View style={[styles.sevBadge, { backgroundColor: sevColor + '14' }]}>
              <Text style={[styles.sevText, { color: sevColor }]}>{diagnosis.severity}</Text>
            </View>
          </View>

          {/* Confidence */}
          <View style={styles.confSection}>
            <Text style={styles.confLabel}>Confidence: {diagnosis.confidence}%</Text>
            <View style={styles.confTrack}>
              <View style={[styles.confFill, { width: `${diagnosis.confidence}%` }]} />
            </View>
          </View>
        </View>

        {/* Remedy */}
        <View style={styles.card}>
          <Text style={styles.cardTitle}>Remedy</Text>
          <Text style={styles.remedyText}>{diagnosis.remedyHindi}</Text>
          <Text style={[styles.remedyText, { marginTop: 8, color: Colors.TextSecondary, fontSize: 13 }]}>
            {diagnosis.remedyEnglish}
          </Text>

          <View style={styles.dosageBox}>
            <Text style={styles.dosageLabel}>Dosage</Text>
            <Text style={styles.dosageText}>{diagnosis.dosageHindi}</Text>
          </View>
        </View>

        {/* Risk Score */}
        <View style={[styles.card, { alignItems: 'center' }]}>
          <Text style={[styles.cardTitle, { alignSelf: 'flex-start' }]}>Crop Risk Score</Text>
          <View style={{ marginVertical: 16 }}>
            <RiskGauge score={diagnosis.riskScore} />
          </View>
          <Text style={styles.riskNote}>
            Based on disease severity, weather, and crop stage
          </Text>
        </View>

        {/* Voice */}
        <TouchableOpacity
          style={[styles.voiceBtn, isPlaying && styles.voiceBtnActive]}
          onPress={handleVoice}
          activeOpacity={0.8}
        >
          <Text style={styles.voiceBtnText}>
            {isPlaying ? 'Playing audio...' : 'Listen in Hindi'}
          </Text>
          <Text style={styles.voiceSub}>
            {isPlaying ? 'Tap to stop' : 'Text-to-speech'}
          </Text>
        </TouchableOpacity>

        {/* Scan again */}
        <TouchableOpacity
          style={styles.scanAgain}
          onPress={() => navigation.navigate('Scan')}
          activeOpacity={0.8}
        >
          <Text style={styles.scanAgainText}>Scan Another Plant</Text>
        </TouchableOpacity>

        <View style={{ height: 30 }} />
      </ScrollView>
    </View>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.Background },
  topBar: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingTop: Platform.OS === 'ios' ? 56 : 42,
    paddingHorizontal: 16,
    paddingBottom: 10,
  },
  backText: { fontSize: 15, color: Colors.PrimaryGreen, fontWeight: '500' },
  title: { fontSize: 17, fontWeight: '600', color: Colors.TextPrimary },
  content: { paddingHorizontal: 16, paddingTop: 8 },
  card: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 18,
    marginBottom: 12,
    borderWidth: 1,
    borderColor: '#EEEEEE',
  },
  cardRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'flex-start' },
  cardLabel: { fontSize: 12, color: Colors.TextSecondary, fontWeight: '500', textTransform: 'uppercase', letterSpacing: 0.3 },
  diseaseName: { fontSize: 22, fontWeight: '700', color: Colors.TextPrimary, marginTop: 4 },
  diseaseHindi: { fontSize: 14, color: Colors.TextSecondary, marginTop: 2 },
  sevBadge: { paddingHorizontal: 10, paddingVertical: 5, borderRadius: 6 },
  sevText: { fontSize: 11, fontWeight: '700' },
  confSection: { marginTop: 16 },
  confLabel: { fontSize: 13, color: Colors.TextSecondary, marginBottom: 6 },
  confTrack: { height: 6, borderRadius: 3, backgroundColor: '#EEEEEE' },
  confFill: { height: 6, borderRadius: 3, backgroundColor: Colors.PrimaryGreen },
  cardTitle: { fontSize: 16, fontWeight: '600', color: Colors.TextPrimary, marginBottom: 10 },
  remedyText: { fontSize: 14, color: Colors.TextPrimary, lineHeight: 22 },
  dosageBox: {
    marginTop: 14,
    backgroundColor: '#FFF8E1',
    borderRadius: 8,
    padding: 12,
    borderWidth: 1,
    borderColor: '#FFF0B3',
  },
  dosageLabel: { fontSize: 12, fontWeight: '600', color: Colors.AccentYellowDark, marginBottom: 4 },
  dosageText: { fontSize: 13, color: Colors.TextPrimary, lineHeight: 20 },
  riskNote: { fontSize: 12, color: Colors.TextMuted, textAlign: 'center' },
  voiceBtn: {
    backgroundColor: Colors.PrimaryGreen,
    borderRadius: 12,
    padding: 18,
    alignItems: 'center',
    marginBottom: 10,
  },
  voiceBtnActive: { backgroundColor: '#5C6BC0' },
  voiceBtnText: { color: '#fff', fontSize: 16, fontWeight: '600' },
  voiceSub: { color: 'rgba(255,255,255,0.7)', fontSize: 12, marginTop: 2 },
  scanAgain: {
    borderWidth: 1.5,
    borderColor: Colors.PrimaryGreen,
    borderRadius: 12,
    padding: 14,
    alignItems: 'center',
  },
  scanAgainText: { color: Colors.PrimaryGreen, fontSize: 15, fontWeight: '600' },
});
