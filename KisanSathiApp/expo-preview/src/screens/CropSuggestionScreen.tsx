import React, { useState } from 'react';
import { View, Text, ScrollView, TextInput, TouchableOpacity, StyleSheet } from 'react-native';
import { TopBar } from '../components/TopBar';
import { SectionHeader } from '../components/SectionHeader';
import { StatusChip } from '../components/StatusChip';
import { Colors } from '../theme/colors';

const seasons = [
  { key: 'kharif', name: 'Kharif', nameHindi: 'खरीफ' },
  { key: 'rabi', name: 'Rabi', nameHindi: 'रबी' },
  { key: 'zaid', name: 'Zaid', nameHindi: 'ज़ायद' },
];

const cropData = [
  { name: 'Rice', nameHindi: 'धान', emoji: '🌾', season: 'kharif', yield: '20-25 quintals/acre', profit: '₹15,000-25,000', water: 'High', days: 120, risk: 'LOW', description: 'Best suited for clayey soil with good water availability. Transplant in June-July.' },
  { name: 'Wheat', nameHindi: 'गेहूं', emoji: '🌾', season: 'rabi', yield: '18-22 quintals/acre', profit: '₹18,000-28,000', water: 'Medium', days: 150, risk: 'LOW', description: 'Ideal for loamy soil. Sow in November for best results. Use HD-2967 variety.' },
  { name: 'Cotton', nameHindi: 'कपास', emoji: '🏵', season: 'kharif', yield: '8-12 quintals/acre', profit: '₹20,000-35,000', water: 'Medium', days: 180, risk: 'HIGH', description: 'Requires deep black soil. Susceptible to bollworm. Use Bt Cotton varieties.' },
  { name: 'Mustard', nameHindi: 'सरसों', emoji: '🌼', season: 'rabi', yield: '6-8 quintals/acre', profit: '₹12,000-18,000', water: 'Low', days: 120, risk: 'LOW', description: 'Drought-resistant crop. Good for dry regions. Low input cost.' },
  { name: 'Watermelon', nameHindi: 'तरबूज़', emoji: '🍉', season: 'zaid', yield: '100-150 quintals/acre', profit: '₹30,000-50,000', water: 'High', days: 90, risk: 'MODERATE', description: 'High profit summer crop. Needs sandy loam soil. Best sown Feb-March.' },
];

export const CropSuggestionScreen = ({ navigation }: any) => {
  const [selectedSeason, setSelectedSeason] = useState<string | null>(null);
  const [location, setLocation] = useState('Lucknow, UP');
  const [landSize, setLandSize] = useState('');
  const [showResults, setShowResults] = useState(false);

  const filtered = selectedSeason
    ? cropData.filter(c => c.season === selectedSeason).slice(0, 3)
    : cropData.slice(0, 3);

  return (
    <View style={styles.container}>
      <TopBar title="🌱 Smart Crop Suggestion" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {/* Input Card */}
        <View style={styles.inputCard}>
          <SectionHeader title="Enter Details" emoji="📝" />

          {/* Location */}
          <Text style={styles.label}>📍 Location</Text>
          <TextInput
            style={styles.input}
            value={location}
            onChangeText={setLocation}
            placeholder="Enter location"
          />

          {/* Season */}
          <Text style={[styles.label, { marginTop: 16 }]}>🗓 Season</Text>
          <View style={styles.seasonRow}>
            {seasons.map(s => {
              const sel = selectedSeason === s.key;
              return (
                <TouchableOpacity
                  key={s.key}
                  style={[styles.seasonChip, sel && styles.seasonChipSel]}
                  onPress={() => setSelectedSeason(s.key)}
                >
                  <Text style={[styles.seasonName, sel && { color: '#fff' }]}>{s.name}</Text>
                  <Text style={[styles.seasonHindi, sel && { color: 'rgba(255,255,255,0.8)' }]}>{s.nameHindi}</Text>
                </TouchableOpacity>
              );
            })}
          </View>

          {/* Land Size */}
          <Text style={[styles.label, { marginTop: 16 }]}>📐 Land Size (acres)</Text>
          <TextInput
            style={styles.input}
            value={landSize}
            onChangeText={setLandSize}
            placeholder="e.g., 2.5"
            keyboardType="numeric"
          />

          {/* Submit */}
          <TouchableOpacity
            style={styles.submitBtn}
            onPress={() => setShowResults(true)}
          >
            <Text style={styles.submitText}>🔍 Get Suggestions</Text>
          </TouchableOpacity>
        </View>

        {/* Results */}
        {showResults && filtered.length > 0 && (
          <>
            <View style={{ marginTop: 16 }}>
              <SectionHeader title="Top Recommendations" emoji="🏆" />
            </View>
            {filtered.map((crop, i) => {
              const riskColor = crop.risk === 'LOW' ? Colors.RiskLow : crop.risk === 'HIGH' ? Colors.RiskHigh : Colors.RiskModerate;
              return (
                <View key={i} style={styles.cropCard}>
                  <View style={styles.cropHeader}>
                    <View style={{ flexDirection: 'row', alignItems: 'center', flex: 1 }}>
                      <Text style={{ fontSize: 32 }}>{crop.emoji}</Text>
                      <View style={{ marginLeft: 12 }}>
                        <Text style={styles.cropName}>{crop.name}</Text>
                        <Text style={styles.cropHindi}>{crop.nameHindi}</Text>
                      </View>
                    </View>
                    <StatusChip text={crop.risk} color={riskColor} />
                  </View>
                  <View style={styles.divider} />
                  <InfoRow label="📊 Expected Yield" value={crop.yield} />
                  <InfoRow label="💰 Profit Estimate" value={crop.profit} valueColor={Colors.SuccessGreen} />
                  <InfoRow label="💧 Water Requirement" value={crop.water} />
                  <InfoRow label="⏱ Growing Days" value={`${crop.days} days`} />
                  <InfoRow label="🌿 Season" value={seasons.find(s => s.key === crop.season)?.name || ''} />
                  <Text style={styles.desc}>{crop.description}</Text>
                </View>
              );
            })}
          </>
        )}
      </ScrollView>
    </View>
  );
};

const InfoRow = ({ label, value, valueColor }: { label: string; value: string; valueColor?: string }) => (
  <View style={infoStyles.row}>
    <Text style={infoStyles.label}>{label}</Text>
    <Text style={[infoStyles.value, valueColor ? { color: valueColor } : {}]}>{value}</Text>
  </View>
);

const infoStyles = StyleSheet.create({
  row: { flexDirection: 'row', justifyContent: 'space-between', paddingVertical: 4 },
  label: { fontSize: 14, color: Colors.TextSecondary },
  value: { fontSize: 14, fontWeight: '600', color: Colors.OnBackgroundLight },
});

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40 },
  inputCard: { backgroundColor: '#fff', borderRadius: 20, padding: 20, elevation: 4, shadowColor: '#000', shadowOpacity: 0.1, shadowRadius: 6, shadowOffset: { width: 0, height: 3 } },
  label: { fontSize: 14, fontWeight: '700', color: Colors.PrimaryGreenDark, marginBottom: 6, marginTop: 4 },
  input: { borderWidth: 1, borderColor: Colors.SecondaryGreen, borderRadius: 12, padding: 12, fontSize: 16 },
  seasonRow: { flexDirection: 'row', gap: 8, marginTop: 8 },
  seasonChip: { flex: 1, borderWidth: 1, borderColor: Colors.SecondaryGreen, borderRadius: 12, padding: 12, alignItems: 'center', backgroundColor: '#fff' },
  seasonChipSel: { backgroundColor: Colors.PrimaryGreen, borderColor: Colors.PrimaryGreen },
  seasonName: { fontWeight: '700', fontSize: 14, color: Colors.PrimaryGreenDark },
  seasonHindi: { fontSize: 12, color: Colors.TextSecondary },
  submitBtn: { backgroundColor: Colors.PrimaryGreen, borderRadius: 16, height: 56, justifyContent: 'center', alignItems: 'center', marginTop: 20 },
  submitText: { color: '#fff', fontSize: 18, fontWeight: '700' },
  cropCard: { backgroundColor: '#fff', borderRadius: 20, padding: 20, marginTop: 12, elevation: 4, shadowColor: '#000', shadowOpacity: 0.1, shadowRadius: 6, shadowOffset: { width: 0, height: 3 } },
  cropHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  cropName: { fontSize: 17, fontWeight: '700', color: Colors.PrimaryGreenDark },
  cropHindi: { fontSize: 13, color: Colors.TextSecondary },
  divider: { height: 1, backgroundColor: Colors.SecondaryGreenLight, marginVertical: 14 },
  desc: { fontSize: 13, color: Colors.TextSecondary, marginTop: 8, lineHeight: 18 },
});
