import React, { useState, useEffect, useRef } from 'react';
import {
  View, Text, TouchableOpacity, StyleSheet, Animated, Easing, Dimensions, Platform,
} from 'react-native';
import { StatusBar } from 'expo-status-bar';
import { Colors } from '../theme/colors';

const { width, height } = Dimensions.get('window');

export const ScanScreen = ({ navigation }: any) => {
  const [isScanning, setIsScanning] = useState(false);
  const scanAnim = useRef(new Animated.Value(0)).current;

  useEffect(() => {
    if (isScanning) {
      Animated.loop(
        Animated.timing(scanAnim, {
          toValue: 1, duration: 2000, easing: Easing.linear,
          useNativeDriver: true,
        })
      ).start();

      const timeout = setTimeout(() => {
        setIsScanning(false);
        navigation.navigate('Result');
      }, 2800);
      return () => clearTimeout(timeout);
    } else {
      scanAnim.setValue(0);
    }
  }, [isScanning]);

  const scanLineY = scanAnim.interpolate({
    inputRange: [0, 1],
    outputRange: [0, height * 0.5],
  });

  return (
    <View style={styles.container}>
      <StatusBar style="light" />

      {/* Camera area (simulated) */}
      <View style={styles.camera}>
        {/* Frame corners */}
        <View style={styles.frame}>
          <View style={[styles.corner, styles.tl]} />
          <View style={[styles.corner, styles.tr]} />
          <View style={[styles.corner, styles.bl]} />
          <View style={[styles.corner, styles.br]} />
        </View>

        {/* Scan line */}
        {isScanning && (
          <Animated.View style={[styles.scanLine, { transform: [{ translateY: scanLineY }] }]} />
        )}

        {/* Center text */}
        {!isScanning && (
          <Text style={styles.centerText}>Point camera at the affected leaf</Text>
        )}
        {isScanning && (
          <View style={styles.scanningBadge}>
            <Text style={styles.scanningText}>Analyzing...</Text>
          </View>
        )}
      </View>

      {/* Top bar */}
      <View style={styles.topBar}>
        <TouchableOpacity style={styles.backBtn} onPress={() => navigation.goBack()}>
          <Text style={styles.backText}>Back</Text>
        </TouchableOpacity>
        <Text style={styles.title}>FasalDoc</Text>
        <View style={{ width: 48 }} />
      </View>

      {/* Bottom controls */}
      <View style={styles.bottom}>
        <Text style={styles.hint}>
          {isScanning ? 'Hold steady...' : 'Tap to scan the plant'}
        </Text>
        <TouchableOpacity
          style={[styles.scanBtn, isScanning && styles.scanBtnActive]}
          onPress={() => !isScanning && setIsScanning(true)}
          disabled={isScanning}
          activeOpacity={0.8}
        >
          <Text style={styles.scanBtnText}>{isScanning ? 'Scanning...' : 'Scan'}</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

const FRAME = width * 0.65;

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#111' },
  camera: { flex: 1, justifyContent: 'center', alignItems: 'center' },
  frame: { width: FRAME, height: FRAME, position: 'absolute' },
  corner: { position: 'absolute', width: 28, height: 28, borderColor: Colors.PrimaryGreenLight },
  tl: { top: 0, left: 0, borderTopWidth: 3, borderLeftWidth: 3 },
  tr: { top: 0, right: 0, borderTopWidth: 3, borderRightWidth: 3 },
  bl: { bottom: 0, left: 0, borderBottomWidth: 3, borderLeftWidth: 3 },
  br: { bottom: 0, right: 0, borderBottomWidth: 3, borderRightWidth: 3 },
  scanLine: {
    position: 'absolute',
    top: 0,
    left: 40,
    right: 40,
    height: 2,
    backgroundColor: Colors.PrimaryGreenLight,
  },
  centerText: { color: 'rgba(255,255,255,0.5)', fontSize: 14 },
  scanningBadge: {
    position: 'absolute',
    bottom: '28%',
    backgroundColor: 'rgba(76,175,80,0.15)',
    paddingHorizontal: 14,
    paddingVertical: 6,
    borderRadius: 6,
  },
  scanningText: { color: Colors.PrimaryGreenLight, fontSize: 13, fontWeight: '500' },
  topBar: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingTop: Platform.OS === 'ios' ? 54 : 40,
    paddingHorizontal: 16,
    paddingBottom: 12,
  },
  backBtn: { paddingVertical: 8, paddingHorizontal: 12 },
  backText: { color: '#fff', fontSize: 15, fontWeight: '500' },
  title: { color: '#fff', fontSize: 17, fontWeight: '600' },
  bottom: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    alignItems: 'center',
    paddingBottom: Platform.OS === 'ios' ? 44 : 32,
    paddingTop: 16,
    backgroundColor: 'rgba(0,0,0,0.5)',
  },
  hint: { color: 'rgba(255,255,255,0.6)', fontSize: 13, marginBottom: 16 },
  scanBtn: {
    width: 72,
    height: 72,
    borderRadius: 36,
    backgroundColor: Colors.PrimaryGreen,
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 3,
    borderColor: 'rgba(255,255,255,0.3)',
  },
  scanBtnActive: { backgroundColor: Colors.PrimaryGreenLight },
  scanBtnText: { color: '#fff', fontSize: 13, fontWeight: '600' },
});
