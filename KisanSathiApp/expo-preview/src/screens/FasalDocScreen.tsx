import React, { useState, useEffect, useRef } from 'react';
import {
  View, Text, ScrollView, TouchableOpacity, StyleSheet,
  Animated, Easing,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { TopBar } from '../components/TopBar';
import { SectionHeader } from '../components/SectionHeader';
import { Colors } from '../theme/colors';

interface Diagnosis {
  disease: string;
  diseaseHindi: string;
  severity: 'LOW' | 'MODERATE' | 'HIGH';
  confidence: number;
  remedy: string;
  dosage: string;
}

const mockDiagnosis: Diagnosis = {
  disease: 'Leaf Blight',
  diseaseHindi: 'पत्ती झुलसा रोग',
  severity: 'MODERATE',
  confidence: 0.87,
  remedy: 'Apply Mancozeb 75% WP @ 2.5g/litre or Copper Oxychloride 50% WP @ 3g/litre. Spray at 10-day intervals. Remove and destroy infected plant parts. Ensure proper spacing for air circulation.',
  dosage: 'Mancozeb: 2.5g per litre of water. Spray 500 litres per acre. Apply 2-3 times at 10-day intervals.',
};

export const FasalDocScreen = ({ navigation }: any) => {
  const [isScanning, setIsScanning] = useState(false);
  const [showResult, setShowResult] = useState(false);
  const scanAnim = useRef(new Animated.Value(0)).current;

  useEffect(() => {
    if (isScanning) {
      Animated.loop(
        Animated.timing(scanAnim, {
          toValue: 1,
          duration: 1500,
          easing: Easing.linear,
          useNativeDriver: true,
        })
      ).start();

      const timeout = setTimeout(() => {
        setIsScanning(false);
        setShowResult(true);
        scanAnim.stopAnimation();
      }, 2500);
      return () => clearTimeout(timeout);
    }
  }, [isScanning]);

  const scanY = scanAnim.interpolate({
    inputRange: [0, 0.5, 1],
    outputRange: [-100, 100, -100],
  });

  const d = mockDiagnosis;
  const sevColor = d.severity === 'LOW' ? Colors.SuccessGreen : d.severity === 'HIGH' ? Colors.ErrorRed : Colors.WarningOrange;
  const sevBg = sevColor + '1A';
  const sevEmoji = d.severity === 'LOW' ? '🟢' : d.severity === 'HIGH' ? '🔴' : '🟡';

  return (
    <View style={styles.container}>
      <TopBar title="📷 FasalDoc - Plant Scanner" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {!showResult && (
          <>
            {/* Camera Preview */}
            <View style={styles.cameraBox}>
              {/* Corner brackets */}
              <View style={styles.corners}>
                <View style={[styles.corner, styles.tl]} />
                <View style={[styles.corner, styles.tr]} />
              </View>
              <View style={styles.cornersBottom}>
                <View style={[styles.corner, styles.bl]} />
                <View style={[styles.corner, styles.br]} />
              </View>

              {/* Scan line */}
              {isScanning && (
                <Animated.View style={[styles.scanLine, { transform: [{ translateY: scanY }] }]}>
                  <LinearGradient
                    colors={['transparent', Colors.PrimaryGreenLight, Colors.PrimaryGreen, Colors.PrimaryGreenLight, 'transparent']}
                    start={{ x: 0, y: 0 }}
                    end={{ x: 1, y: 0 }}
                    style={styles.scanLineGradient}
                  />
                </Animated.View>
              )}

              {/* Center content */}
              <View style={styles.cameraCenter}>
                <Text style={{ fontSize: 48 }}>{isScanning ? '🔍' : '🌿'}</Text>
                <Text style={styles.cameraText}>
                  {isScanning ? 'Scanning...' : 'Point camera at plant leaf'}
                </Text>
                {isScanning && (
                  <View style={styles.spinner} />
                )}
              </View>
            </View>

            {/* Scan Button */}
            <TouchableOpacity
              style={[styles.scanBtn, isScanning && { opacity: 0.6 }]}
              onPress={() => !isScanning && setIsScanning(true)}
              disabled={isScanning}
            >
              <Text style={styles.scanBtnText}>
                {isScanning ? '📷 Scanning...' : '📷 Scan Plant'}
              </Text>
            </TouchableOpacity>
            <Text style={styles.scanHint}>Place the affected leaf clearly in the frame</Text>
          </>
        )}

        {showResult && (
          <>
            <Text style={styles.completeText}>✅ Scan Complete</Text>

            {/* Result Card */}
            <View style={styles.resultCard}>
              <View style={styles.resultHeader}>
                <View style={{ flex: 1 }}>
                  <Text style={styles.diseaseName}>{d.disease}</Text>
                  <Text style={styles.diseaseHindi}>{d.diseaseHindi}</Text>
                </View>
                <View style={[styles.sevBadge, { backgroundColor: sevBg }]}>
                  <Text style={{ fontSize: 20 }}>{sevEmoji}</Text>
                  <Text style={[styles.sevText, { color: sevColor }]}>{d.severity}</Text>
                </View>
              </View>

              {/* Confidence */}
              <Text style={styles.confLabel}>Confidence</Text>
              <View style={styles.confTrack}>
                <View style={[styles.confFill, { width: `${d.confidence * 100}%` }]} />
              </View>
              <Text style={styles.confPercent}>{Math.round(d.confidence * 100)}%</Text>

              <View style={styles.divider} />

              {/* Remedy */}
              <SectionHeader title="Remedy" emoji="💊" />
              <Text style={styles.remedyText}>{d.remedy}</Text>

              {/* Dosage */}
              <View style={styles.dosageCard}>
                <Text style={{ fontSize: 20 }}>💉</Text>
                <View style={{ marginLeft: 8, flex: 1 }}>
                  <Text style={styles.dosageLabel}>Dosage</Text>
                  <Text style={styles.dosageText}>{d.dosage}</Text>
                </View>
              </View>
            </View>

            {/* Scan Again */}
            <TouchableOpacity
              style={styles.scanAgainBtn}
              onPress={() => { setShowResult(false); }}
            >
              <Text style={styles.scanAgainText}>📷 Scan Another Plant</Text>
            </TouchableOpacity>
          </>
        )}
      </ScrollView>
    </View>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40, alignItems: 'center' },
  cameraBox: { width: '100%', aspectRatio: 4 / 3, backgroundColor: Colors.DarkGrey, borderRadius: 24, overflow: 'hidden', justifyContent: 'center', alignItems: 'center', elevation: 8, shadowColor: '#000', shadowOpacity: 0.2, shadowRadius: 8, shadowOffset: { width: 0, height: 4 } },
  corners: { position: 'absolute', top: 24, left: 24, right: 24, flexDirection: 'row', justifyContent: 'space-between' },
  cornersBottom: { position: 'absolute', bottom: 24, left: 24, right: 24, flexDirection: 'row', justifyContent: 'space-between' },
  corner: { width: 32, height: 32, borderColor: Colors.PrimaryGreenLight, borderWidth: 3 },
  tl: { borderRightWidth: 0, borderBottomWidth: 0, borderTopLeftRadius: 8 },
  tr: { borderLeftWidth: 0, borderBottomWidth: 0, borderTopRightRadius: 8 },
  bl: { borderRightWidth: 0, borderTopWidth: 0, borderBottomLeftRadius: 8 },
  br: { borderLeftWidth: 0, borderTopWidth: 0, borderBottomRightRadius: 8 },
  scanLine: { position: 'absolute', width: '80%' },
  scanLineGradient: { height: 3 },
  cameraCenter: { alignItems: 'center' },
  cameraText: { color: 'rgba(255,255,255,0.7)', fontSize: 15, marginTop: 8 },
  spinner: { width: 24, height: 24, borderRadius: 12, borderWidth: 2, borderColor: Colors.PrimaryGreenLight, borderTopColor: 'transparent', marginTop: 8 },
  scanBtn: { width: '100%', backgroundColor: Colors.PrimaryGreen, borderRadius: 20, height: 64, justifyContent: 'center', alignItems: 'center', marginTop: 24 },
  scanBtnText: { color: '#fff', fontSize: 20, fontWeight: '700' },
  scanHint: { color: Colors.TextSecondary, fontSize: 13, marginTop: 12, textAlign: 'center' },
  completeText: { fontSize: 18, fontWeight: '700', color: Colors.SuccessGreen, marginVertical: 16 },
  resultCard: { width: '100%', backgroundColor: '#fff', borderRadius: 24, padding: 24, elevation: 6, shadowColor: '#000', shadowOpacity: 0.12, shadowRadius: 8, shadowOffset: { width: 0, height: 4 } },
  resultHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  diseaseName: { fontSize: 22, fontWeight: '800', color: Colors.PrimaryGreenDark },
  diseaseHindi: { fontSize: 14, color: Colors.TextSecondary },
  sevBadge: { borderRadius: 16, paddingHorizontal: 16, paddingVertical: 8, alignItems: 'center' },
  sevText: { fontSize: 12, fontWeight: '700', marginTop: 2 },
  confLabel: { fontSize: 13, color: Colors.TextSecondary, marginTop: 16 },
  confTrack: { height: 8, borderRadius: 4, backgroundColor: Colors.SecondaryGreenLight, marginTop: 4, width: '100%' },
  confFill: { height: 8, borderRadius: 4, backgroundColor: Colors.PrimaryGreen },
  confPercent: { fontSize: 14, fontWeight: '700', color: Colors.PrimaryGreen, marginTop: 4 },
  divider: { height: 1, backgroundColor: Colors.SecondaryGreenLight, marginVertical: 20 },
  remedyText: { color: Colors.OnBackgroundLight, fontSize: 14, lineHeight: 22, marginTop: 8 },
  dosageCard: { flexDirection: 'row', backgroundColor: Colors.AccentYellow + '1A', borderRadius: 12, padding: 12, marginTop: 16, alignItems: 'center' },
  dosageLabel: { fontWeight: '700', color: Colors.AccentYellowDark, fontSize: 13 },
  dosageText: { color: Colors.OnBackgroundLight, fontSize: 14, marginTop: 2 },
  scanAgainBtn: { width: '100%', borderWidth: 2, borderColor: Colors.PrimaryGreen, borderRadius: 16, height: 56, justifyContent: 'center', alignItems: 'center', marginTop: 20 },
  scanAgainText: { color: Colors.PrimaryGreen, fontSize: 16, fontWeight: '700' },
});
