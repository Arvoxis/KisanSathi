import React, { useState } from 'react';
import { View, Text, ScrollView, TextInput, StyleSheet } from 'react-native';
import { TopBar } from '../components/TopBar';
import { SectionHeader } from '../components/SectionHeader';
import { StatusChip } from '../components/StatusChip';
import { Colors } from '../theme/colors';

interface MarketPrice {
  crop: string;
  cropHindi: string;
  emoji: string;
  todayPrice: number;
  lastWeekPrice: number;
  unit: string;
  market: string;
  trend: 'UP' | 'DOWN' | 'STABLE';
}

const prices: MarketPrice[] = [
  { crop: 'Rice', cropHindi: 'चावल', emoji: '🌾', todayPrice: 2183, lastWeekPrice: 2100, unit: 'per quintal', market: 'Lucknow Mandi', trend: 'UP' },
  { crop: 'Wheat', cropHindi: 'गेहूं', emoji: '🌾', todayPrice: 2275, lastWeekPrice: 2300, unit: 'per quintal', market: 'Delhi Mandi', trend: 'DOWN' },
  { crop: 'Cotton', cropHindi: 'कपास', emoji: '🏵', todayPrice: 6620, lastWeekPrice: 6500, unit: 'per quintal', market: 'Ahmedabad', trend: 'UP' },
  { crop: 'Soybean', cropHindi: 'सोयाबीन', emoji: '🫘', todayPrice: 4600, lastWeekPrice: 4600, unit: 'per quintal', market: 'Indore Mandi', trend: 'STABLE' },
  { crop: 'Sugarcane', cropHindi: 'गन्ना', emoji: '🎋', todayPrice: 315, lastWeekPrice: 310, unit: 'per quintal', market: 'UP State', trend: 'UP' },
  { crop: 'Mustard', cropHindi: 'सरसों', emoji: '🌼', todayPrice: 5200, lastWeekPrice: 5350, unit: 'per quintal', market: 'Jaipur Mandi', trend: 'DOWN' },
  { crop: 'Potato', cropHindi: 'आलू', emoji: '🥔', todayPrice: 1200, lastWeekPrice: 1150, unit: 'per quintal', market: 'Agra Mandi', trend: 'UP' },
  { crop: 'Onion', cropHindi: 'प्याज़', emoji: '🧅', todayPrice: 1800, lastWeekPrice: 2000, unit: 'per quintal', market: 'Nashik Mandi', trend: 'DOWN' },
];

export const MarketScreen = ({ navigation }: any) => {
  const [query, setQuery] = useState('');
  const filtered = query
    ? prices.filter(p => p.crop.toLowerCase().includes(query.toLowerCase()))
    : prices;
  const upCount = filtered.filter(p => p.trend === 'UP').length;
  const downCount = filtered.filter(p => p.trend === 'DOWN').length;

  return (
    <View style={styles.container}>
      <TopBar title="📈 Market Trends" onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={styles.content}>
        {/* Search */}
        <TextInput
          style={styles.search}
          placeholder="🔍 Search crops..."
          value={query}
          onChangeText={setQuery}
          placeholderTextColor={Colors.TextSecondary}
        />

        {/* Summary */}
        <View style={styles.summaryCard}>
          <SummaryItem emoji="🌾" value={`${filtered.length}`} label="Crops" />
          <SummaryItem emoji="📈" value={`${upCount}`} label="Trending Up" />
          <SummaryItem emoji="📉" value={`${downCount}`} label="Trending Down" />
        </View>

        <SectionHeader title="Today's Prices" emoji="💰" />

        {/* Price Cards */}
        {filtered.map((p, i) => {
          const change = p.lastWeekPrice > 0
            ? ((p.todayPrice - p.lastWeekPrice) / p.lastWeekPrice * 100)
            : 0;
          const trendColor = p.trend === 'UP' ? Colors.TrendUp : p.trend === 'DOWN' ? Colors.TrendDown : Colors.TrendNeutral;
          const arrow = p.trend === 'UP' ? '↑' : p.trend === 'DOWN' ? '↓' : '→';
          return (
            <View key={i} style={styles.priceCard}>
              <Text style={{ fontSize: 36 }}>{p.emoji}</Text>
              <View style={{ flex: 1, marginLeft: 16 }}>
                <Text style={styles.cropName}>{p.crop}</Text>
                <Text style={styles.cropHindi}>{p.cropHindi}</Text>
                <Text style={styles.market}>{p.market}</Text>
              </View>
              <View style={{ alignItems: 'flex-end' }}>
                <Text style={styles.price}>₹{p.todayPrice}</Text>
                <Text style={styles.unit}>{p.unit}</Text>
                <StatusChip text={`${arrow} ${Math.abs(change).toFixed(1)}%`} color={trendColor} />
              </View>
            </View>
          );
        })}
      </ScrollView>
    </View>
  );
};

const SummaryItem = ({ emoji, value, label }: { emoji: string; value: string; label: string }) => (
  <View style={{ alignItems: 'center' }}>
    <Text style={{ fontSize: 24 }}>{emoji}</Text>
    <Text style={{ color: '#fff', fontSize: 22, fontWeight: '700', marginTop: 4 }}>{value}</Text>
    <Text style={{ color: 'rgba(255,255,255,0.8)', fontSize: 12 }}>{label}</Text>
  </View>
);

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  content: { padding: 20, paddingBottom: 40 },
  search: { backgroundColor: '#fff', borderRadius: 16, padding: 14, fontSize: 16, borderWidth: 1, borderColor: Colors.SecondaryGreen, marginBottom: 16 },
  summaryCard: { backgroundColor: Colors.PrimaryGreen, borderRadius: 20, flexDirection: 'row', justifyContent: 'space-evenly', padding: 20, marginBottom: 20 },
  priceCard: { flexDirection: 'row', backgroundColor: '#fff', borderRadius: 16, padding: 16, marginBottom: 12, alignItems: 'center', elevation: 2, shadowColor: '#000', shadowOpacity: 0.08, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  cropName: { fontSize: 15, fontWeight: '700', color: Colors.PrimaryGreenDark },
  cropHindi: { fontSize: 13, color: Colors.TextSecondary },
  market: { fontSize: 12, color: Colors.TextSecondary },
  price: { fontSize: 18, fontWeight: '700', color: Colors.PrimaryGreenDark },
  unit: { fontSize: 12, color: Colors.TextSecondary, marginBottom: 4 },
});
