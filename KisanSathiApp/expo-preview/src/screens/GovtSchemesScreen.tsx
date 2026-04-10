import React, { useState } from 'react';
import { View, Text, ScrollView, TextInput, TouchableOpacity, StyleSheet } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { TopBar } from '../components/TopBar';
import { StatusChip } from '../components/StatusChip';
import { Colors } from '../theme/colors';

const schemes = [
  { name: 'PM-KISAN', nameHindi: 'पीएम-किसान', emoji: '💰', desc: 'Direct cash benefit of ₹6,000 per year to all farmer families in three installments.', benefits: '₹6,000/year in 3 installments directly to bank account', eligibility: 'All small and marginal farmers with cultivable land', state: 'All India', cropType: 'All Crops', level: 'Central' },
  { name: 'PM Fasal Bima Yojana', nameHindi: 'पीएम फसल बीमा', emoji: '🛡', desc: 'Comprehensive crop insurance scheme at very low premium rates for farmers.', benefits: 'Crop insurance at 2% premium for Kharif, 1.5% for Rabi', eligibility: 'All farmers, mandatory for loanee farmers', state: 'All India', cropType: 'Kharif & Rabi', level: 'Central' },
  { name: 'Soil Health Card', nameHindi: 'मृदा स्वास्थ्य कार्ड', emoji: '🧪', desc: 'Free soil testing and recommendations for appropriate dosage of nutrients.', benefits: 'Free soil testing, nutrient recommendations, improve yield by 10-15%', eligibility: 'All farmers', state: 'All India', cropType: 'All Crops', level: 'Central' },
  { name: 'KCC - Kisan Credit Card', nameHindi: 'किसान क्रेडिट कार्ड', emoji: '💳', desc: 'Provides short-term credit at 4% interest rate for crops, equipment and more.', benefits: 'Credit up to ₹3 lakh at 4% interest, crop insurance included', eligibility: 'All farmers with land documents', state: 'All India', cropType: 'All Crops', level: 'Central' },
  { name: 'PM Krishi Sinchai Yojana', nameHindi: 'पीएम कृषि सिंचाई', emoji: '💧', desc: 'Subsidy on micro-irrigation systems like drip and sprinkler.', benefits: '55-80% subsidy on drip/sprinkler systems', eligibility: 'All farmers, priority for small & marginal', state: 'All India', cropType: 'All Crops', level: 'Central' },
  { name: 'UP Kisan Kalyan Mission', nameHindi: 'यूपी किसान कल्याण', emoji: '🏛', desc: 'State-level comprehensive farmer welfare program for UP farmers.', benefits: 'Free seeds, subsidized fertilizers, training programs', eligibility: 'UP resident farmers', state: 'Uttar Pradesh', cropType: 'All Crops', level: 'State' },
];

const filters = ['All', 'Central', 'State'];

export const GovtSchemesScreen = ({ navigation }: any) => {
  const [query, setQuery] = useState('');
  const [selectedFilter, setSelectedFilter] = useState('All');
  const [expandedIdx, setExpandedIdx] = useState<number | null>(null);

  const filtered = schemes
    .filter(s => selectedFilter === 'All' || s.level === selectedFilter)
    .filter(s => !query || s.name.toLowerCase().includes(query.toLowerCase()));

  return (
    <View style={styles.container}>
      <TopBar title="🏛 Govt Schemes" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {/* Search */}
        <TextInput
          style={styles.search}
          placeholder="🔍 Search schemes..."
          value={query}
          onChangeText={setQuery}
          placeholderTextColor={Colors.TextSecondary}
        />

        {/* Filter Chips */}
        <View style={styles.filterRow}>
          {filters.map(f => {
            const sel = selectedFilter === f;
            return (
              <TouchableOpacity
                key={f}
                style={[styles.filterChip, sel && styles.filterChipSel]}
                onPress={() => setSelectedFilter(f)}
              >
                <Text style={[styles.filterText, sel && { color: '#fff' }]}>{f}</Text>
              </TouchableOpacity>
            );
          })}
        </View>

        <Text style={styles.countText}>{filtered.length} schemes available</Text>

        {/* Scheme Cards */}
        {filtered.map((scheme, i) => {
          const expanded = expandedIdx === i;
          return (
            <TouchableOpacity
              key={i}
              style={styles.schemeCard}
              activeOpacity={0.7}
              onPress={() => setExpandedIdx(expanded ? null : i)}
            >
              <View style={styles.schemeHeader}>
                <View style={styles.schemeIcon}>
                  <Text style={{ fontSize: 24 }}>{scheme.emoji}</Text>
                </View>
                <View style={{ flex: 1, marginLeft: 16 }}>
                  <Text style={styles.schemeName}>{scheme.name}</Text>
                  <Text style={styles.schemeHindi}>{scheme.nameHindi}</Text>
                </View>
                <Text style={{ color: Colors.TextSecondary, fontSize: 14 }}>
                  {expanded ? '▲' : '▼'}
                </Text>
              </View>

              <Text style={styles.schemeDesc}>{scheme.desc}</Text>

              {expanded && (
                <View style={styles.expandedSection}>
                  <View style={styles.divider} />
                  <DetailSection emoji="🎁" label="Benefits" value={scheme.benefits} />
                  <DetailSection emoji="✅" label="Eligibility" value={scheme.eligibility} />
                  <View style={styles.chipRow}>
                    <StatusChip text={`📍 ${scheme.state}`} color={Colors.PrimaryGreen} />
                    <StatusChip text={`🌾 ${scheme.cropType}`} color={Colors.AccentYellowDark} />
                  </View>
                </View>
              )}
            </TouchableOpacity>
          );
        })}
      </ScrollView>
    </View>
  );
};

const DetailSection = ({ emoji, label, value }: { emoji: string; label: string; value: string }) => (
  <View style={{ marginBottom: 12 }}>
    <View style={{ flexDirection: 'row', alignItems: 'center' }}>
      <Text style={{ fontSize: 16 }}>{emoji}</Text>
      <Text style={{ marginLeft: 6, fontWeight: '700', color: Colors.PrimaryGreenDark, fontSize: 14 }}>{label}</Text>
    </View>
    <Text style={{ color: Colors.TextSecondary, fontSize: 14, marginTop: 4, lineHeight: 20 }}>{value}</Text>
  </View>
);

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40 },
  search: { backgroundColor: '#fff', borderRadius: 16, padding: 14, fontSize: 16, borderWidth: 1, borderColor: Colors.SecondaryGreen, marginBottom: 12 },
  filterRow: { flexDirection: 'row', gap: 8, marginBottom: 8 },
  filterChip: { paddingHorizontal: 16, paddingVertical: 8, borderRadius: 12, backgroundColor: '#fff', borderWidth: 1, borderColor: Colors.SecondaryGreen },
  filterChipSel: { backgroundColor: Colors.PrimaryGreen, borderColor: Colors.PrimaryGreen },
  filterText: { fontWeight: '600', color: Colors.PrimaryGreenDark },
  countText: { fontSize: 13, color: Colors.TextSecondary, marginBottom: 12 },
  schemeCard: { backgroundColor: '#fff', borderRadius: 20, padding: 20, marginBottom: 12, elevation: 3, shadowColor: '#000', shadowOpacity: 0.08, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  schemeHeader: { flexDirection: 'row', alignItems: 'center' },
  schemeIcon: { width: 48, height: 48, borderRadius: 14, backgroundColor: 'rgba(92,107,192,0.15)', justifyContent: 'center', alignItems: 'center' },
  schemeName: { fontSize: 15, fontWeight: '700', color: Colors.PrimaryGreenDark },
  schemeHindi: { fontSize: 13, color: Colors.TextSecondary },
  schemeDesc: { fontSize: 14, color: Colors.OnBackgroundLight, marginTop: 12, lineHeight: 20 },
  expandedSection: { marginTop: 12 },
  divider: { height: 1, backgroundColor: Colors.SecondaryGreenLight, marginBottom: 12 },
  chipRow: { flexDirection: 'row', gap: 8 },
});
