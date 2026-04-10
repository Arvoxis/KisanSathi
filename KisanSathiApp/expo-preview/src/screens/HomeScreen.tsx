import React, { useState } from 'react';
import {
  View, Text, TouchableOpacity, ScrollView, StyleSheet, Animated, Dimensions,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { Colors } from '../theme/colors';

const { width } = Dimensions.get('window');

interface FeatureItem {
  emoji: string;
  title: string;
  titleHindi: string;
  description: string;
  descriptionHindi: string;
  route: string;
  gradientColors: [string, string];
}

const features: FeatureItem[] = [
  { emoji: '🌱', title: 'Smart Crop', titleHindi: 'स्मार्ट फसल', description: 'Get crop suggestions', descriptionHindi: 'फसल सुझाव पाएं', route: 'CropSuggestion', gradientColors: [Colors.PrimaryGreen, Colors.PrimaryGreenLight] },
  { emoji: '🌦', title: 'Weather', titleHindi: 'मौसम', description: '7-day forecast', descriptionHindi: '7 दिन का पूर्वानुमान', route: 'Weather', gradientColors: [Colors.RainyBlue, '#90CAF9'] },
  { emoji: '📈', title: 'Market', titleHindi: 'बाज़ार', description: 'Crop prices today', descriptionHindi: 'आज की फसल कीमतें', route: 'Market', gradientColors: [Colors.AccentYellow, Colors.AccentYellowLight] },
  { emoji: '🏛', title: 'Govt Schemes', titleHindi: 'सरकारी योजनाएं', description: 'Benefits & subsidies', descriptionHindi: 'लाभ और सब्सिडी', route: 'GovtSchemes', gradientColors: [Colors.Indigo, Colors.IndigoLight] },
  { emoji: '⚠️', title: 'Crop Risk', titleHindi: 'फसल जोखिम', description: 'Risk assessment', descriptionHindi: 'जोखिम मूल्यांकन', route: 'CropRisk', gradientColors: [Colors.WarningOrange, '#FFCC80'] },
  { emoji: '💰', title: 'Fasal Planner', titleHindi: 'फसल प्लानर', description: 'Compare crops', descriptionHindi: 'फसलों की तुलना', route: 'FasalPlanner', gradientColors: [Colors.SuccessGreen, Colors.SecondaryGreen] },
  { emoji: '📷', title: 'FasalDoc', titleHindi: 'फसलडॉक', description: 'Scan plant disease', descriptionHindi: 'पौधे की बीमारी स्कैन', route: 'FasalDoc', gradientColors: [Colors.Pink, Colors.PinkLight] },
  { emoji: '🎤', title: 'Kisan Sahayak', titleHindi: 'किसान सहायक', description: 'AI Chatbot', descriptionHindi: 'AI चैटबॉट', route: 'Chatbot', gradientColors: [Colors.Cyan, Colors.CyanLight] },
];

export const HomeScreen = ({ navigation }: any) => {
  const [isHindi, setIsHindi] = useState(false);
  const [voicePulse] = useState(new Animated.Value(1));

  const startVoicePulse = () => {
    Animated.loop(
      Animated.sequence([
        Animated.timing(voicePulse, { toValue: 1.2, duration: 500, useNativeDriver: true }),
        Animated.timing(voicePulse, { toValue: 1, duration: 500, useNativeDriver: true }),
      ])
    ).start();
  };

  return (
    <View style={styles.container}>
      {/* Header */}
      <LinearGradient colors={[Colors.PrimaryGreen, Colors.PrimaryGreenDark]} style={styles.header}>
        <View style={styles.headerTop}>
          <View>
            <Text style={styles.greeting}>
              {isHindi ? 'नमस्ते किसान 👨‍🌾' : 'Namaste Kisan 👨‍🌾'}
            </Text>
            <View style={styles.syncRow}>
              <View style={styles.syncDot} />
              <Text style={styles.syncText}>
                {isHindi ? 'अंतिम सिंक: आज' : 'Last synced: Today'}
              </Text>
            </View>
          </View>
          <TouchableOpacity
            style={styles.langToggle}
            onPress={() => setIsHindi(!isHindi)}
          >
            <Text style={styles.langText}>{isHindi ? 'EN' : 'हिं'}</Text>
          </TouchableOpacity>
        </View>

        {/* Quick Stats */}
        <View style={styles.statsRow}>
          <QuickStat emoji="🌡" value="38°C" label={isHindi ? 'तापमान' : 'Temp'} />
          <QuickStat emoji="💧" value="45%" label={isHindi ? 'नमी' : 'Humidity'} />
          <QuickStat emoji="🌾" value="₹2,183" label={isHindi ? 'धान' : 'Rice'} />
        </View>
      </LinearGradient>

      {/* Features Label + Settings */}
      <View style={styles.featuresHeader}>
        <Text style={styles.featuresTitle}>
          {isHindi ? 'सुविधाएं' : 'Features'}
        </Text>
        <TouchableOpacity
          style={styles.settingsBtn}
          onPress={() => navigation.navigate('Settings')}
        >
          <Text style={{ fontSize: 22 }}>⚙️</Text>
        </TouchableOpacity>
      </View>

      {/* Feature Grid */}
      <ScrollView
        contentContainerStyle={styles.grid}
        showsVerticalScrollIndicator={false}
      >
        {features.map((f, i) => (
          <TouchableOpacity
            key={i}
            style={styles.cardOuter}
            activeOpacity={0.8}
            onPress={() => navigation.navigate(f.route)}
          >
            <LinearGradient
              colors={f.gradientColors}
              start={{ x: 0, y: 0 }}
              end={{ x: 1, y: 1 }}
              style={styles.card}
            >
              <Text style={styles.cardEmoji}>{f.emoji}</Text>
              <Text style={styles.cardTitle}>
                {isHindi ? f.titleHindi : f.title}
              </Text>
              <Text style={styles.cardDesc} numberOfLines={2}>
                {isHindi ? f.descriptionHindi : f.description}
              </Text>
            </LinearGradient>
          </TouchableOpacity>
        ))}
      </ScrollView>

      {/* Floating Voice Button */}
      <TouchableOpacity style={styles.voiceFab} onPress={startVoicePulse}>
        <Animated.View style={{ transform: [{ scale: voicePulse }] }}>
          <LinearGradient
            colors={[Colors.PrimaryGreen, Colors.PrimaryGreenDark]}
            style={styles.voiceFabInner}
          >
            <Text style={{ fontSize: 28 }}>🎤</Text>
          </LinearGradient>
        </Animated.View>
      </TouchableOpacity>
    </View>
  );
};

const QuickStat = ({ emoji, value, label }: { emoji: string; value: string; label: string }) => (
  <View style={styles.statItem}>
    <View style={styles.statIcon}>
      <Text style={{ fontSize: 22 }}>{emoji}</Text>
    </View>
    <Text style={styles.statValue}>{value}</Text>
    <Text style={styles.statLabel}>{label}</Text>
  </View>
);

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  header: { paddingTop: 54, paddingHorizontal: 20, paddingBottom: 20 },
  headerTop: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  greeting: { fontSize: 26, fontWeight: '800', color: '#fff' },
  syncRow: { flexDirection: 'row', alignItems: 'center', marginTop: 4 },
  syncDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: Colors.SecondaryGreen, marginRight: 6 },
  syncText: { color: 'rgba(255,255,255,0.8)', fontSize: 13 },
  langToggle: { backgroundColor: 'rgba(255,255,255,0.2)', borderRadius: 20, paddingHorizontal: 16, paddingVertical: 8 },
  langText: { color: '#fff', fontWeight: '700', fontSize: 16 },
  statsRow: { flexDirection: 'row', justifyContent: 'space-evenly', marginTop: 18 },
  statItem: { alignItems: 'center' },
  statIcon: { width: 48, height: 48, borderRadius: 14, backgroundColor: 'rgba(255,255,255,0.15)', justifyContent: 'center', alignItems: 'center' },
  statValue: { color: '#fff', fontWeight: '700', fontSize: 15, marginTop: 6 },
  statLabel: { color: 'rgba(255,255,255,0.7)', fontSize: 12 },
  featuresHeader: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', paddingHorizontal: 20, paddingVertical: 10 },
  featuresTitle: { fontSize: 22, fontWeight: '700', color: Colors.PrimaryGreenDark },
  settingsBtn: { width: 44, height: 44, borderRadius: 22, backgroundColor: Colors.SurfaceVariantLight, justifyContent: 'center', alignItems: 'center' },
  grid: { flexDirection: 'row', flexWrap: 'wrap', paddingHorizontal: 12, paddingBottom: 100 },
  cardOuter: { width: (width - 36) / 2, margin: 6 },
  card: { borderRadius: 20, padding: 18, minHeight: 140, justifyContent: 'center' },
  cardEmoji: { fontSize: 36, marginBottom: 8 },
  cardTitle: { fontSize: 16, fontWeight: '700', color: '#fff', marginBottom: 4 },
  cardDesc: { fontSize: 12, color: 'rgba(255,255,255,0.85)' },
  voiceFab: { position: 'absolute', bottom: 24, right: 20 },
  voiceFabInner: { width: 64, height: 64, borderRadius: 32, justifyContent: 'center', alignItems: 'center', elevation: 8, shadowColor: '#000', shadowOffset: { width: 0, height: 4 }, shadowOpacity: 0.3, shadowRadius: 6 },
});
