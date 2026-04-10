import React from 'react';
import { View, Text, StyleSheet } from 'react-native';

interface StatusChipProps {
  text: string;
  color: string;
}

export const StatusChip: React.FC<StatusChipProps> = ({ text, color }) => (
  <View style={[styles.chip, { backgroundColor: color + '20' }]}>
    <Text style={[styles.text, { color }]}>{text}</Text>
  </View>
);

const styles = StyleSheet.create({
  chip: {
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 12,
  },
  text: {
    fontSize: 12,
    fontWeight: '700',
  },
});
