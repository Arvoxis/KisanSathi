import React, { useState } from 'react';
import {
  View, Text, ScrollView, TouchableOpacity, StyleSheet, Switch, Modal,
} from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { TopBar } from '../components/TopBar';
import { Colors } from '../theme/colors';

const languages = [
  ['English', 'English'],
  ['Hindi', 'हिन्दी'],
  ['Marathi', 'मराठी'],
  ['Tamil', 'தமிழ்'],
  ['Telugu', 'తెలుగు'],
  ['Kannada', 'ಕನ್ನಡ'],
  ['Gujarati', 'ગુજરાતી'],
  ['Punjabi', 'ਪੰਜਾਬੀ'],
];

const syncItems = [
  { label: 'Crop Data', status: '✅ Synced', date: 'Today' },
  { label: 'Weather Data', status: '✅ Synced', date: 'Today' },
  { label: 'Market Prices', status: '✅ Synced', date: 'Today' },
  { label: 'Govt Schemes', status: '✅ Synced', date: 'Today' },
  { label: 'ML Model', status: '✅ Loaded', date: 'v1.0' },
];

export const SettingsScreen = ({ navigation }: any) => {
  const [lang, setLang] = useState('English');
  const [voiceEnabled, setVoiceEnabled] = useState(true);
  const [showLangModal, setShowLangModal] = useState(false);

  return (
    <View style={styles.container}>
      <TopBar title="⚙️ Settings" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {/* App Info Card */}
        <LinearGradient
          colors={[Colors.PrimaryGreen, Colors.PrimaryGreenDark]}
          style={styles.appInfoCard}
        >
          <Text style={{ fontSize: 48 }}>🌾</Text>
          <Text style={styles.appName}>KisanSathi</Text>
          <Text style={styles.appVersion}>Version 1.0.0</Text>
          <Text style={styles.appTag}>AI-Powered Farming Assistant</Text>
        </LinearGradient>

        {/* Language */}
        <TouchableOpacity style={styles.settingCard} onPress={() => setShowLangModal(true)}>
          <View style={[styles.settingIcon, { backgroundColor: Colors.PrimaryGreen + '1A' }]}>
            <Text style={{ fontSize: 24 }}>🌐</Text>
          </View>
          <View style={{ flex: 1, marginLeft: 16 }}>
            <Text style={styles.settingTitle}>Language</Text>
            <Text style={styles.settingSubtitle}>{lang}</Text>
          </View>
          <Text style={{ color: Colors.TextSecondary, fontSize: 14 }}>▶</Text>
        </TouchableOpacity>

        {/* Voice Assistant */}
        <View style={styles.settingCard}>
          <View style={[styles.settingIcon, { backgroundColor: Colors.AccentYellow + '26' }]}>
            <Text style={{ fontSize: 24 }}>🎤</Text>
          </View>
          <View style={{ flex: 1, marginLeft: 16 }}>
            <Text style={styles.settingTitle}>Voice Assistant</Text>
            <Text style={styles.settingSubtitle}>{voiceEnabled ? 'Enabled' : 'Disabled'}</Text>
          </View>
          <Switch
            value={voiceEnabled}
            onValueChange={setVoiceEnabled}
            trackColor={{ false: '#ccc', true: Colors.PrimaryGreen }}
            thumbColor="#fff"
          />
        </View>

        {/* Sync Status */}
        <View style={styles.settingCard}>
          <View style={{ width: '100%' }}>
            <View style={{ flexDirection: 'row', alignItems: 'center', marginBottom: 16 }}>
              <View style={[styles.settingIcon, { backgroundColor: Colors.RainyBlue + '26' }]}>
                <Text style={{ fontSize: 24 }}>🔄</Text>
              </View>
              <View style={{ flex: 1, marginLeft: 16 }}>
                <Text style={styles.settingTitle}>Sync Status</Text>
                <View style={{ flexDirection: 'row', alignItems: 'center' }}>
                  <View style={styles.syncDot} />
                  <Text style={{ color: Colors.SuccessGreen, fontSize: 13 }}>All data synced</Text>
                </View>
              </View>
            </View>

            {syncItems.map((item, i) => (
              <View key={i} style={styles.syncRow}>
                <Text style={styles.syncLabel}>{item.label}</Text>
                <View style={{ flexDirection: 'row', alignItems: 'center' }}>
                  <Text style={{ color: Colors.SuccessGreen, fontSize: 12 }}>{item.status}</Text>
                  <Text style={{ color: Colors.TextSecondary, fontSize: 12, marginLeft: 8 }}>{item.date}</Text>
                </View>
              </View>
            ))}

            <TouchableOpacity style={styles.syncBtn}>
              <Text style={styles.syncBtnText}>🔄 Sync Now</Text>
            </TouchableOpacity>
          </View>
        </View>

        {/* About */}
        <TouchableOpacity style={styles.settingCard}>
          <View style={[styles.settingIcon, { backgroundColor: Colors.PrimaryGreen + '1A' }]}>
            <Text style={{ fontSize: 24 }}>ℹ️</Text>
          </View>
          <View style={{ flex: 1, marginLeft: 16 }}>
            <Text style={styles.settingTitle}>About KisanSathi</Text>
            <Text style={styles.settingSubtitle}>v1.0.0 • Made with ❤️ for Indian Farmers</Text>
          </View>
          <Text style={{ color: Colors.TextSecondary, fontSize: 14 }}>▶</Text>
        </TouchableOpacity>

        {/* Credits */}
        <View style={styles.creditsCard}>
          <Text style={{ fontSize: 32 }}>🇮🇳</Text>
          <Text style={styles.creditsTitle}>Empowering 150 Million+ Indian Farmers</Text>
          <Text style={styles.creditsSub}>AI-powered • Offline-first • Farmer-friendly</Text>
        </View>
      </ScrollView>

      {/* Language Modal */}
      <Modal visible={showLangModal} transparent animationType="fade">
        <View style={styles.modalOverlay}>
          <View style={styles.modalBox}>
            <Text style={styles.modalTitle}>Select Language</Text>
            {languages.map(([eng, native]) => (
              <TouchableOpacity
                key={eng}
                style={[styles.langRow, lang === eng && { backgroundColor: Colors.PrimaryGreen + '1A' }]}
                onPress={() => { setLang(eng); setShowLangModal(false); }}
              >
                <Text style={[styles.langEng, lang === eng && { fontWeight: '700', color: Colors.PrimaryGreen }]}>{eng}</Text>
                <Text style={styles.langNative}>{native}</Text>
                {lang === eng && <Text style={{ color: Colors.PrimaryGreen, fontWeight: '700', marginLeft: 8 }}>✓</Text>}
              </TouchableOpacity>
            ))}
            <TouchableOpacity style={styles.modalDone} onPress={() => setShowLangModal(false)}>
              <Text style={{ color: Colors.PrimaryGreen, fontWeight: '600', fontSize: 16 }}>Done</Text>
            </TouchableOpacity>
          </View>
        </View>
      </Modal>
    </View>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40 },
  appInfoCard: { borderRadius: 24, padding: 24, alignItems: 'center', marginBottom: 16 },
  appName: { fontSize: 26, fontWeight: '800', color: '#fff', marginTop: 8 },
  appVersion: { color: 'rgba(255,255,255,0.7)', fontSize: 14 },
  appTag: { color: 'rgba(255,255,255,0.9)', fontSize: 15, marginTop: 4 },
  settingCard: { backgroundColor: '#fff', borderRadius: 20, padding: 20, marginBottom: 16, flexDirection: 'row', alignItems: 'center', elevation: 2, shadowColor: '#000', shadowOpacity: 0.06, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  settingIcon: { width: 48, height: 48, borderRadius: 14, justifyContent: 'center', alignItems: 'center' },
  settingTitle: { fontSize: 15, fontWeight: '700', color: Colors.PrimaryGreenDark },
  settingSubtitle: { fontSize: 13, color: Colors.TextSecondary },
  syncDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: Colors.SuccessGreen, marginRight: 6 },
  syncRow: { flexDirection: 'row', justifyContent: 'space-between', paddingVertical: 4 },
  syncLabel: { fontSize: 13, color: Colors.TextSecondary },
  syncBtn: { backgroundColor: Colors.PrimaryGreen, borderRadius: 12, padding: 12, alignItems: 'center', marginTop: 12 },
  syncBtnText: { color: '#fff', fontWeight: '600' },
  creditsCard: { backgroundColor: Colors.SuccessGreen + '14', borderRadius: 20, padding: 20, alignItems: 'center' },
  creditsTitle: { fontSize: 15, fontWeight: '700', color: Colors.PrimaryGreenDark, textAlign: 'center', marginTop: 8 },
  creditsSub: { fontSize: 13, color: Colors.TextSecondary, textAlign: 'center' },
  modalOverlay: { flex: 1, backgroundColor: 'rgba(0,0,0,0.5)', justifyContent: 'center', paddingHorizontal: 30 },
  modalBox: { backgroundColor: '#fff', borderRadius: 20, padding: 20 },
  modalTitle: { fontSize: 20, fontWeight: '700', marginBottom: 12 },
  langRow: { flexDirection: 'row', alignItems: 'center', padding: 12, borderRadius: 12 },
  langEng: { flex: 1, fontSize: 15, color: Colors.OnBackgroundLight },
  langNative: { fontSize: 15, color: Colors.TextSecondary },
  modalDone: { alignItems: 'center', paddingVertical: 12, marginTop: 8 },
});
