import React, { useState } from 'react';
import {
  View, Text, TouchableOpacity, ScrollView, StyleSheet, Platform,
  Alert, Modal, Dimensions,
} from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { StatusBar } from 'expo-status-bar';
import { Colors } from '../theme/colors';

const { width } = Dimensions.get('window');
const CARD_GAP = 10;
const CARD_WIDTH = (width - 40 - CARD_GAP) / 2;

// Simulated data
const weatherData = { temp: 34, condition: 'Partly Cloudy', humidity: 65, rain: '12% chance' };
const scanStats = { totalScans: 7, lastScan: '2 hours ago', diseasesFound: 3 };

export const HomeScreen = ({ navigation, route }: any) => {
  const userName = route?.params?.userName || 'Kisan';
  const onLogout = route?.params?.onLogout;
  const [showMenu, setShowMenu] = useState(false);
  const initials = userName.charAt(0).toUpperCase();

  const handleLogout = () => {
    setShowMenu(false);
    Alert.alert('Logout', 'Are you sure?', [
      { text: 'Cancel', style: 'cancel' },
      {
        text: 'Logout', style: 'destructive',
        onPress: async () => {
          await AsyncStorage.multiRemove(['kisansathi_logged_in', 'kisansathi_user_name', 'kisansathi_user_phone']);
          if (onLogout) onLogout();
        },
      },
    ]);
  };

  return (
    <View style={styles.container}>
      <StatusBar style="dark" />
      <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={{ paddingBottom: 24 }}>

        {/* ── HEADER ── */}
        <View style={styles.header}>
          <View style={{ flex: 1 }}>
            <Text style={styles.greeting}>Hi, {userName}</Text>
            <Text style={styles.subtitle}>What do you want to do today?</Text>
          </View>
          <TouchableOpacity style={styles.avatar} onPress={() => setShowMenu(true)}>
            <Text style={styles.avatarText}>{initials}</Text>
          </TouchableOpacity>
        </View>

        {/* ── WEATHER STRIP ── */}
        <View style={styles.weatherStrip}>
          <View style={styles.weatherMain}>
            <Text style={styles.weatherTemp}>{weatherData.temp}°</Text>
            <View style={{ marginLeft: 10 }}>
              <Text style={styles.weatherCond}>{weatherData.condition}</Text>
              <Text style={styles.weatherSub}>Humidity {weatherData.humidity}% · Rain {weatherData.rain}</Text>
            </View>
          </View>
          <View style={styles.weatherBadge}>
            <Text style={styles.weatherBadgeText}>Today</Text>
          </View>
        </View>

        {/* ── PRIMARY: FASALDOC SCAN ── */}
        <TouchableOpacity
          style={styles.scanCard}
          activeOpacity={0.88}
          onPress={() => navigation.navigate('Scan')}
        >
          <View style={styles.scanLeft}>
            <Text style={styles.scanTitle}>Scan your crop</Text>
            <Text style={styles.scanDesc}>AI-powered disease detection in seconds</Text>
            <View style={styles.scanBtn}>
              <Text style={styles.scanBtnText}>Open Camera</Text>
            </View>
          </View>
          <View style={styles.scanRight}>
            <View style={styles.scanCircle}>
              <View style={styles.scanCircleInner}>
                <Text style={styles.scanCircleText}>FasalDoc</Text>
              </View>
            </View>
          </View>
        </TouchableOpacity>

        {/* ── QUICK STATS ── */}
        <View style={styles.statsRow}>
          <View style={styles.statCard}>
            <Text style={styles.statValue}>{scanStats.totalScans}</Text>
            <Text style={styles.statLabel}>Total Scans</Text>
          </View>
          <View style={styles.statCard}>
            <Text style={styles.statValue}>{scanStats.diseasesFound}</Text>
            <Text style={styles.statLabel}>Issues Found</Text>
          </View>
          <View style={styles.statCard}>
            <Text style={[styles.statValue, { fontSize: 13, marginTop: 2 }]}>{scanStats.lastScan}</Text>
            <Text style={styles.statLabel}>Last Scan</Text>
          </View>
        </View>

        {/* ── FEATURES GRID ── */}
        <Text style={styles.sectionTitle}>Features</Text>

        <View style={styles.gridRow}>
          <TouchableOpacity
            style={[styles.featureCard, { borderLeftColor: '#E65100', borderLeftWidth: 3 }]}
            onPress={() => navigation.navigate('Result')}
            activeOpacity={0.85}
          >
            <Text style={styles.featureTitle}>Crop Risk</Text>
            <Text style={styles.featureDesc}>Disease risk assessment</Text>
            <View style={[styles.featureTag, { backgroundColor: '#FFF3E0' }]}>
              <Text style={[styles.featureTagText, { color: '#E65100' }]}>42/100</Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.featureCard, { borderLeftColor: Colors.PrimaryGreen, borderLeftWidth: 3 }]}
            onPress={() => navigation.navigate('CropSuggestion')}
            activeOpacity={0.85}
          >
            <Text style={styles.featureTitle}>Crop Advice</Text>
            <Text style={styles.featureDesc}>What to grow this season</Text>
            <View style={[styles.featureTag, { backgroundColor: '#E8F5E9' }]}>
              <Text style={[styles.featureTagText, { color: Colors.PrimaryGreen }]}>Smart</Text>
            </View>
          </TouchableOpacity>
        </View>

        <View style={styles.gridRow}>
          <TouchableOpacity
            style={[styles.featureCard, { borderLeftColor: '#1565C0', borderLeftWidth: 3 }]}
            onPress={() => navigation.navigate('KisanSahayak')}
            activeOpacity={0.85}
          >
            <Text style={styles.featureTitle}>Kisan Sahayak</Text>
            <Text style={styles.featureDesc}>Schemes & farming help</Text>
            <View style={[styles.featureTag, { backgroundColor: '#E3F2FD' }]}>
              <Text style={[styles.featureTagText, { color: '#1565C0' }]}>Chat</Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.featureCard, { borderLeftColor: '#6A1B9A', borderLeftWidth: 3 }]}
            activeOpacity={0.85}
          >
            <Text style={styles.featureTitle}>Mandi Prices</Text>
            <Text style={styles.featureDesc}>Local market rates</Text>
            <View style={[styles.featureTag, { backgroundColor: '#F3E5F5' }]}>
              <Text style={[styles.featureTagText, { color: '#6A1B9A' }]}>Live</Text>
            </View>
          </TouchableOpacity>
        </View>

        {/* ── TIPS SECTION ── */}
        <Text style={styles.sectionTitle}>Farming Tips</Text>
        <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ paddingLeft: 20 }}>
          <View style={styles.tipCard}>
            <Text style={styles.tipTitle}>Kharif Season Prep</Text>
            <Text style={styles.tipText}>Start land preparation 2-3 weeks before expected monsoon. Ensure proper drainage channels are ready.</Text>
          </View>
          <View style={styles.tipCard}>
            <Text style={styles.tipTitle}>Pest Prevention</Text>
            <Text style={styles.tipText}>Regular field monitoring every 3-4 days can reduce crop loss by up to 40%. Early detection is key.</Text>
          </View>
          <View style={styles.tipCard}>
            <Text style={styles.tipTitle}>Water Management</Text>
            <Text style={styles.tipText}>Drip irrigation saves 30-50% water compared to flood irrigation. Check PM Krishi Sinchai for subsidy.</Text>
          </View>
        </ScrollView>

        {/* ── RECENT ACTIVITY ── */}
        <Text style={styles.sectionTitle}>Recent Activity</Text>
        <View style={styles.activityCard}>
          <ActivityRow
            title="Leaf Blight detected"
            sub="Rice crop · Moderate severity"
            time="2 hrs ago"
            color="#E65100"
          />
          <View style={styles.activityDivider} />
          <ActivityRow
            title="Crop advice generated"
            sub="3 crops recommended for Kharif"
            time="Yesterday"
            color={Colors.PrimaryGreen}
          />
          <View style={styles.activityDivider} />
          <ActivityRow
            title="Scan completed"
            sub="No disease found · Healthy"
            time="Apr 8"
            color={Colors.PrimaryGreenLight}
          />
        </View>

        {/* ── EMERGENCY HELPLINE ── */}
        <View style={styles.helplineCard}>
          <View style={{ flex: 1 }}>
            <Text style={styles.helplineTitle}>Kisan Helpline</Text>
            <Text style={styles.helplineNum}>1800-180-1551 (Toll Free)</Text>
          </View>
          <TouchableOpacity style={styles.helplineBtn}>
            <Text style={styles.helplineBtnText}>Call</Text>
          </TouchableOpacity>
        </View>

        <Text style={styles.footer}>KisanSathi v1.0 · Made for Indian Farmers</Text>
      </ScrollView>

      {/* Profile Menu */}
      <Modal visible={showMenu} transparent animationType="fade">
        <TouchableOpacity style={styles.modalBg} activeOpacity={1} onPress={() => setShowMenu(false)}>
          <View style={styles.menu}>
            <View style={styles.menuHeader}>
              <View style={styles.menuAvatar}>
                <Text style={styles.menuAvatarText}>{initials}</Text>
              </View>
              <View>
                <Text style={styles.menuName}>{userName}</Text>
                <Text style={styles.menuSub}>KisanSathi User</Text>
              </View>
            </View>
            <View style={styles.menuDivider} />
            <TouchableOpacity style={styles.menuItem} onPress={() => { setShowMenu(false); }}>
              <Text style={styles.menuItemText}>My Scans</Text>
            </TouchableOpacity>
            <TouchableOpacity style={styles.menuItem} onPress={() => { setShowMenu(false); }}>
              <Text style={styles.menuItemText}>Settings</Text>
            </TouchableOpacity>
            <View style={styles.menuDivider} />
            <TouchableOpacity onPress={handleLogout}>
              <Text style={styles.logoutText}>Logout</Text>
            </TouchableOpacity>
          </View>
        </TouchableOpacity>
      </Modal>
    </View>
  );
};

const ActivityRow = ({ title, sub, time, color }: { title: string; sub: string; time: string; color: string }) => (
  <View style={styles.activityRow}>
    <View style={[styles.activityDot, { backgroundColor: color }]} />
    <View style={{ flex: 1 }}>
      <Text style={styles.activityTitle}>{title}</Text>
      <Text style={styles.activitySub}>{sub}</Text>
    </View>
    <Text style={styles.activityTime}>{time}</Text>
  </View>
);

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.Background },

  // Header
  header: {
    flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center',
    paddingTop: Platform.OS === 'ios' ? 58 : 46, paddingHorizontal: 20, paddingBottom: 4,
  },
  greeting: { fontSize: 22, fontWeight: '700', color: Colors.TextPrimary },
  subtitle: { fontSize: 14, color: Colors.TextSecondary, marginTop: 2 },
  avatar: {
    width: 40, height: 40, borderRadius: 20, backgroundColor: Colors.SecondaryGreenLight,
    justifyContent: 'center', alignItems: 'center',
  },
  avatarText: { fontSize: 17, fontWeight: '700', color: Colors.PrimaryGreen },

  // Weather
  weatherStrip: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between',
    marginHorizontal: 20, marginTop: 12, backgroundColor: '#fff',
    borderRadius: 10, padding: 12, borderWidth: 1, borderColor: '#EEE',
  },
  weatherMain: { flexDirection: 'row', alignItems: 'center' },
  weatherTemp: { fontSize: 28, fontWeight: '700', color: Colors.TextPrimary },
  weatherCond: { fontSize: 14, fontWeight: '500', color: Colors.TextPrimary },
  weatherSub: { fontSize: 11, color: Colors.TextSecondary, marginTop: 1 },
  weatherBadge: { backgroundColor: '#E3F2FD', paddingHorizontal: 8, paddingVertical: 3, borderRadius: 4 },
  weatherBadgeText: { fontSize: 11, color: '#1565C0', fontWeight: '500' },

  // Scan Card
  scanCard: {
    flexDirection: 'row', backgroundColor: Colors.PrimaryGreen,
    borderRadius: 14, padding: 20, marginHorizontal: 20, marginTop: 14,
  },
  scanLeft: { flex: 1, justifyContent: 'center' },
  scanTitle: { fontSize: 18, fontWeight: '700', color: '#fff' },
  scanDesc: { fontSize: 12, color: 'rgba(255,255,255,0.7)', marginTop: 4, lineHeight: 17 },
  scanBtn: {
    marginTop: 12, backgroundColor: 'rgba(255,255,255,0.2)',
    paddingHorizontal: 14, paddingVertical: 7, borderRadius: 6, alignSelf: 'flex-start',
  },
  scanBtnText: { color: '#fff', fontSize: 12, fontWeight: '600' },
  scanRight: { justifyContent: 'center', marginLeft: 12 },
  scanCircle: {
    width: 72, height: 72, borderRadius: 36,
    backgroundColor: 'rgba(255,255,255,0.12)', justifyContent: 'center', alignItems: 'center',
  },
  scanCircleInner: {
    width: 56, height: 56, borderRadius: 28,
    backgroundColor: 'rgba(255,255,255,0.15)', justifyContent: 'center', alignItems: 'center',
  },
  scanCircleText: { color: '#fff', fontSize: 10, fontWeight: '600' },

  // Stats
  statsRow: { flexDirection: 'row', marginHorizontal: 20, marginTop: 12, gap: 8 },
  statCard: {
    flex: 1, backgroundColor: '#fff', borderRadius: 10, padding: 12,
    alignItems: 'center', borderWidth: 1, borderColor: '#EEE',
  },
  statValue: { fontSize: 20, fontWeight: '700', color: Colors.TextPrimary },
  statLabel: { fontSize: 10, color: Colors.TextSecondary, marginTop: 2 },

  // Section
  sectionTitle: {
    fontSize: 15, fontWeight: '600', color: Colors.TextPrimary,
    marginHorizontal: 20, marginTop: 20, marginBottom: 10,
  },

  // Feature Grid
  gridRow: { flexDirection: 'row', paddingHorizontal: 20, gap: CARD_GAP, marginBottom: CARD_GAP },
  featureCard: {
    width: CARD_WIDTH, backgroundColor: '#fff', borderRadius: 10, padding: 13,
    borderWidth: 1, borderColor: '#EEE',
  },
  featureTitle: { fontSize: 14, fontWeight: '600', color: Colors.TextPrimary },
  featureDesc: { fontSize: 11, color: Colors.TextSecondary, marginTop: 3, lineHeight: 15 },
  featureTag: {
    marginTop: 8, paddingHorizontal: 8, paddingVertical: 3,
    borderRadius: 4, alignSelf: 'flex-start',
  },
  featureTagText: { fontSize: 11, fontWeight: '600' },

  // Tips
  tipCard: {
    width: 220, backgroundColor: '#fff', borderRadius: 10, padding: 14,
    marginRight: 10, borderWidth: 1, borderColor: '#EEE',
  },
  tipTitle: { fontSize: 13, fontWeight: '600', color: Colors.TextPrimary, marginBottom: 6 },
  tipText: { fontSize: 12, color: Colors.TextSecondary, lineHeight: 17 },

  // Activity
  activityCard: {
    backgroundColor: '#fff', borderRadius: 10, marginHorizontal: 20,
    padding: 14, borderWidth: 1, borderColor: '#EEE',
  },
  activityRow: { flexDirection: 'row', alignItems: 'center', paddingVertical: 6 },
  activityDot: { width: 8, height: 8, borderRadius: 4, marginRight: 10 },
  activityTitle: { fontSize: 13, fontWeight: '500', color: Colors.TextPrimary },
  activitySub: { fontSize: 11, color: Colors.TextSecondary, marginTop: 1 },
  activityTime: { fontSize: 11, color: Colors.TextMuted },
  activityDivider: { height: 1, backgroundColor: '#F5F5F5', marginVertical: 4 },

  // Helpline
  helplineCard: {
    flexDirection: 'row', alignItems: 'center', backgroundColor: '#fff',
    borderRadius: 10, padding: 14, marginHorizontal: 20, marginTop: 16,
    borderWidth: 1, borderColor: '#EEE',
  },
  helplineTitle: { fontSize: 13, fontWeight: '600', color: Colors.TextPrimary },
  helplineNum: { fontSize: 12, color: Colors.TextSecondary, marginTop: 2 },
  helplineBtn: {
    backgroundColor: Colors.PrimaryGreen + '10', paddingHorizontal: 14,
    paddingVertical: 7, borderRadius: 6,
  },
  helplineBtnText: { fontSize: 13, fontWeight: '600', color: Colors.PrimaryGreen },

  footer: { textAlign: 'center', fontSize: 10, color: Colors.TextMuted, paddingVertical: 20 },

  // Modal
  modalBg: {
    flex: 1, backgroundColor: 'rgba(0,0,0,0.3)', justifyContent: 'flex-start',
    alignItems: 'flex-end', paddingTop: Platform.OS === 'ios' ? 104 : 92, paddingRight: 20,
  },
  menu: {
    backgroundColor: '#fff', borderRadius: 12, padding: 16, width: 200,
    elevation: 4, shadowColor: '#000', shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1, shadowRadius: 8,
  },
  menuHeader: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  menuAvatar: {
    width: 36, height: 36, borderRadius: 18, backgroundColor: Colors.SecondaryGreenLight,
    justifyContent: 'center', alignItems: 'center',
  },
  menuAvatarText: { fontSize: 15, fontWeight: '700', color: Colors.PrimaryGreen },
  menuName: { fontSize: 15, fontWeight: '600', color: Colors.TextPrimary },
  menuSub: { fontSize: 11, color: Colors.TextSecondary },
  menuDivider: { height: 1, backgroundColor: '#EEE', marginVertical: 10 },
  menuItem: { paddingVertical: 8 },
  menuItemText: { fontSize: 14, color: Colors.TextPrimary },
  logoutText: { fontSize: 14, color: '#D32F2F', paddingVertical: 4 },
});
