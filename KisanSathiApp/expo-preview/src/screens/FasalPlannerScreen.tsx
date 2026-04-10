import React, { useState } from 'react';
import { View, Text, ScrollView, TouchableOpacity, StyleSheet } from 'react-native';
import { TopBar } from '../components/TopBar';
import { SectionHeader } from '../components/SectionHeader';
import { StatusChip } from '../components/StatusChip';
import { Colors } from '../theme/colors';

const allCrops = [
  { name: 'Rice', nameHindi: 'धान', emoji: '🌾', season: 'Kharif', cost: '₹12,000/acre', yield: '20-25 qtl/acre', price: '₹2,183/qtl', profit: '₹15,000-25,000', water: 'High', days: 120, risk: 'LOW' },
  { name: 'Wheat', nameHindi: 'गेहूं', emoji: '🌾', season: 'Rabi', cost: '₹10,000/acre', yield: '18-22 qtl/acre', price: '₹2,275/qtl', profit: '₹18,000-28,000', water: 'Medium', days: 150, risk: 'LOW' },
  { name: 'Cotton', nameHindi: 'कपास', emoji: '🏵', season: 'Kharif', cost: '₹18,000/acre', yield: '8-12 qtl/acre', price: '₹6,620/qtl', profit: '₹20,000-35,000', water: 'Medium', days: 180, risk: 'HIGH' },
  { name: 'Soybean', nameHindi: 'सोयाबीन', emoji: '🫘', season: 'Kharif', cost: '₹8,000/acre', yield: '8-10 qtl/acre', price: '₹4,600/qtl', profit: '₹12,000-20,000', water: 'Low', days: 100, risk: 'MODERATE' },
  { name: 'Mustard', nameHindi: 'सरसों', emoji: '🌼', season: 'Rabi', cost: '₹7,000/acre', yield: '6-8 qtl/acre', price: '₹5,200/qtl', profit: '₹12,000-18,000', water: 'Low', days: 120, risk: 'LOW' },
];

export const FasalPlannerScreen = ({ navigation }: any) => {
  const [selected, setSelected] = useState(new Set([0, 1, 2]));

  const toggle = (idx: number) => {
    const next = new Set(selected);
    if (next.has(idx)) {
      if (next.size > 2) next.delete(idx);
    } else {
      if (next.size < 3) next.add(idx);
    }
    setSelected(next);
  };

  const selectedCrops = [...selected].filter(i => i < allCrops.length).map(i => allCrops[i]);
  const bestCrop = selectedCrops.reduce((best, c) => {
    const score = c.risk === 'LOW' ? 3 : c.risk === 'MODERATE' ? 2 : 1;
    const bestScore = best?.risk === 'LOW' ? 3 : best?.risk === 'MODERATE' ? 2 : 1;
    return score >= bestScore ? c : best;
  }, selectedCrops[0]);

  return (
    <View style={styles.container}>
      <TopBar title="💰 Fasal Planner" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {/* Crop Selector */}
        <SectionHeader title="Select Crops to Compare" emoji="🔄" />
        <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginTop: 8, marginBottom: 4 }}>
          {allCrops.map((crop, i) => {
            const sel = selected.has(i);
            return (
              <TouchableOpacity
                key={i}
                style={[styles.cropChip, sel && styles.cropChipSel]}
                onPress={() => toggle(i)}
              >
                <Text style={{ fontSize: 18 }}>{crop.emoji}</Text>
                <Text style={[styles.cropChipText, sel && { color: '#fff', fontWeight: '700' }]}>{crop.name}</Text>
              </TouchableOpacity>
            );
          })}
        </ScrollView>
        <Text style={styles.hint}>Select 2-3 crops to compare</Text>

        {selectedCrops.length >= 2 && (
          <>
            {/* Side-by-side Cards */}
            <View style={{ marginTop: 20 }}>
              <SectionHeader title="Comparison" emoji="📊" />
            </View>
            <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginTop: 12 }}>
              {selectedCrops.map((crop, i) => {
                const riskColor = crop.risk === 'LOW' ? Colors.RiskLow : crop.risk === 'HIGH' ? Colors.RiskHigh : Colors.RiskModerate;
                return (
                  <View key={i} style={styles.compCard}>
                    <Text style={{ fontSize: 36, textAlign: 'center' }}>{crop.emoji}</Text>
                    <Text style={styles.compName}>{crop.name}</Text>
                    <Text style={styles.compHindi}>{crop.nameHindi}</Text>
                    <View style={styles.compDivider} />
                    <CompItem label="Cost" value={crop.cost} />
                    <CompItem label="Yield" value={crop.yield} />
                    <CompItem label="Price" value={crop.price} />
                    <CompItem label="Profit" value={crop.profit} valueColor={Colors.SuccessGreen} />
                    <View style={{ alignItems: 'center', marginTop: 8 }}>
                      <StatusChip text={crop.risk} color={riskColor} />
                    </View>
                  </View>
                );
              })}
            </ScrollView>

            {/* Detailed Table */}
            <View style={{ marginTop: 24 }}>
              <SectionHeader title="Detailed Comparison" emoji="📋" />
            </View>
            <View style={styles.tableCard}>
              {/* Header */}
              <View style={styles.tableRow}>
                <Text style={[styles.tableCell, styles.tableHeader, { flex: 1.2 }]}>Attribute</Text>
                {selectedCrops.map((c, i) => (
                  <Text key={i} style={[styles.tableCell, styles.tableHeader]}>{c.emoji} {c.name}</Text>
                ))}
              </View>
              <View style={styles.tableDivider} />
              {[
                { attr: 'Season', vals: selectedCrops.map(c => c.season) },
                { attr: 'Cost/Acre', vals: selectedCrops.map(c => c.cost) },
                { attr: 'Yield/Acre', vals: selectedCrops.map(c => c.yield) },
                { attr: 'Selling Price', vals: selectedCrops.map(c => c.price) },
                { attr: 'Profit', vals: selectedCrops.map(c => c.profit) },
                { attr: 'Water', vals: selectedCrops.map(c => c.water) },
                { attr: 'Growing Days', vals: selectedCrops.map(c => `${c.days}`) },
                { attr: 'Risk', vals: selectedCrops.map(c => c.risk) },
              ].map((row, i) => (
                <View key={i}>
                  <View style={styles.tableRow}>
                    <Text style={[styles.tableCell, { flex: 1.2, color: Colors.TextSecondary }]}>{row.attr}</Text>
                    {row.vals.map((v, j) => (
                      <Text key={j} style={[styles.tableCell, { fontWeight: '500' }]}>{v}</Text>
                    ))}
                  </View>
                  <View style={[styles.tableDivider, { opacity: 0.5 }]} />
                </View>
              ))}
            </View>

            {/* Verdict */}
            {bestCrop && (
              <View style={styles.verdictCard}>
                <Text style={{ fontSize: 32 }}>🏆</Text>
                <Text style={styles.verdictTitle}>Recommended: {bestCrop.name}</Text>
                <Text style={styles.verdictSub}>Best balance of profit and risk</Text>
              </View>
            )}
          </>
        )}
      </ScrollView>
    </View>
  );
};

const CompItem = ({ label, value, valueColor }: { label: string; value: string; valueColor?: string }) => (
  <View style={{ paddingVertical: 4, width: '100%' }}>
    <Text style={{ fontSize: 12, color: Colors.TextSecondary }}>{label}</Text>
    <Text style={{ fontSize: 13, fontWeight: '600', color: valueColor || Colors.OnBackgroundLight }}>{value}</Text>
  </View>
);

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40 },
  cropChip: { flexDirection: 'row', alignItems: 'center', backgroundColor: '#fff', borderRadius: 12, paddingHorizontal: 12, paddingVertical: 8, marginRight: 8, borderWidth: 1, borderColor: Colors.SecondaryGreen },
  cropChipSel: { backgroundColor: Colors.PrimaryGreen, borderColor: Colors.PrimaryGreen },
  cropChipText: { marginLeft: 6, fontSize: 14, color: Colors.PrimaryGreenDark },
  hint: { fontSize: 13, color: Colors.TextSecondary, marginTop: 8 },
  compCard: { width: 180, backgroundColor: '#fff', borderRadius: 20, padding: 16, marginRight: 12, elevation: 4, shadowColor: '#000', shadowOpacity: 0.1, shadowRadius: 6, shadowOffset: { width: 0, height: 3 } },
  compName: { fontSize: 15, fontWeight: '700', color: Colors.PrimaryGreenDark, textAlign: 'center', marginTop: 8 },
  compHindi: { fontSize: 13, color: Colors.TextSecondary, textAlign: 'center' },
  compDivider: { height: 1, backgroundColor: Colors.SecondaryGreenLight, marginVertical: 12 },
  tableCard: { backgroundColor: '#fff', borderRadius: 20, padding: 16, marginTop: 12, elevation: 3, shadowColor: '#000', shadowOpacity: 0.08, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  tableRow: { flexDirection: 'row', paddingVertical: 6 },
  tableCell: { flex: 1, fontSize: 12, color: Colors.OnBackgroundLight, textAlign: 'center' },
  tableHeader: { fontWeight: '700', color: Colors.PrimaryGreenDark, fontSize: 11 },
  tableDivider: { height: 1, backgroundColor: Colors.SecondaryGreenLight },
  verdictCard: { backgroundColor: Colors.SuccessGreen + '19', borderRadius: 20, padding: 20, alignItems: 'center', marginTop: 20 },
  verdictTitle: { fontSize: 17, fontWeight: '700', color: Colors.SuccessGreen, marginTop: 8 },
  verdictSub: { fontSize: 13, color: Colors.TextSecondary },
});
