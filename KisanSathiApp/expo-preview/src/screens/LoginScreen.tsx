import React, { useState, useRef, useEffect } from 'react';
import {
  View, Text, TextInput, TouchableOpacity, StyleSheet,
  Dimensions, Platform, KeyboardAvoidingView, Alert, ActivityIndicator,
} from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { StatusBar } from 'expo-status-bar';
import { Colors } from '../theme/colors';

const { height } = Dimensions.get('window');

interface LoginScreenProps {
  onLogin: (user: { name: string; phone: string }) => void;
}

export const LoginScreen = ({ onLogin }: LoginScreenProps) => {
  const [phone, setPhone] = useState('');
  const [name, setName] = useState('');
  const [step, setStep] = useState<'phone' | 'otp' | 'name'>('phone');
  const [otp, setOtp] = useState('');
  const [loading, setLoading] = useState(false);
  const [generatedOtp, setGeneratedOtp] = useState('');
  const [otpVisible, setOtpVisible] = useState(false);

  const validatePhone = (num: string) => /^[6-9]\d{9}$/.test(num);

  const handleSendOtp = () => {
    if (!validatePhone(phone)) {
      Alert.alert('Invalid Number', 'Enter a valid 10-digit mobile number');
      return;
    }
    setLoading(true);
    const code = Math.floor(1000 + Math.random() * 9000).toString();
    setGeneratedOtp(code);
    setTimeout(() => {
      setLoading(false);
      setStep('otp');
      setOtpVisible(true);
    }, 1000);
  };

  const handleVerifyOtp = () => {
    if (otp !== generatedOtp) {
      Alert.alert('Wrong OTP', 'Please enter the correct OTP');
      return;
    }
    setLoading(true);
    setTimeout(async () => {
      const existingName = await AsyncStorage.getItem('kisansathi_user_name');
      setLoading(false);
      if (existingName) {
        completeLogin(existingName);
      } else {
        setStep('name');
      }
    }, 600);
  };

  const handleNameSubmit = () => {
    if (name.trim().length < 2) {
      Alert.alert('Enter Name', 'Name should be at least 2 characters');
      return;
    }
    setLoading(true);
    setTimeout(() => completeLogin(name.trim()), 500);
  };

  const completeLogin = async (userName: string) => {
    await AsyncStorage.setItem('kisansathi_user_name', userName);
    await AsyncStorage.setItem('kisansathi_user_phone', phone);
    await AsyncStorage.setItem('kisansathi_logged_in', 'true');
    setLoading(false);
    onLogin({ name: userName, phone });
  };

  return (
    <KeyboardAvoidingView
      style={styles.container}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    >
      <StatusBar style="dark" />

      {/* Header */}
      <View style={styles.header}>
        <View style={styles.logoSmall}>
          <Text style={styles.logoText}>KS</Text>
        </View>
        <Text style={styles.appTitle}>KisanSathi</Text>
        <Text style={styles.appSubtitle}>
          {step === 'phone' ? 'Enter your mobile number to login' :
           step === 'otp' ? 'Enter the OTP we sent you' :
           'What\'s your name?'}
        </Text>
      </View>

      {/* Form */}
      <View style={styles.form}>
        {step === 'phone' && (
          <>
            <Text style={styles.label}>Mobile Number</Text>
            <View style={styles.phoneRow}>
              <View style={styles.countryCode}>
                <Text style={styles.countryCodeText}>+91</Text>
              </View>
              <TextInput
                style={styles.phoneInput}
                value={phone}
                onChangeText={(t) => setPhone(t.replace(/[^0-9]/g, '').slice(0, 10))}
                placeholder="10-digit number"
                placeholderTextColor={Colors.TextMuted}
                keyboardType="phone-pad"
                maxLength={10}
                autoFocus
              />
            </View>
            <TouchableOpacity
              style={[styles.button, phone.length !== 10 && styles.buttonDisabled]}
              onPress={handleSendOtp}
              disabled={phone.length !== 10 || loading}
            >
              {loading ? (
                <ActivityIndicator color="#fff" size="small" />
              ) : (
                <Text style={styles.buttonText}>Send OTP</Text>
              )}
            </TouchableOpacity>
          </>
        )}

        {step === 'otp' && (
          <>
            <Text style={styles.label}>OTP</Text>
            <Text style={styles.subLabel}>
              Sent to +91 {phone.slice(0, 3)}***{phone.slice(7)}
            </Text>
            {otpVisible && (
              <Text style={styles.otpHint}>Demo OTP: <Text style={{ fontWeight: '700', color: Colors.PrimaryGreen }}>{generatedOtp}</Text></Text>
            )}
            <TextInput
              style={styles.otpInput}
              value={otp}
              onChangeText={(t) => setOtp(t.replace(/[^0-9]/g, '').slice(0, 4))}
              placeholder="4-digit code"
              placeholderTextColor={Colors.TextMuted}
              keyboardType="number-pad"
              maxLength={4}
              autoFocus
              textAlign="center"
            />
            <TouchableOpacity
              style={[styles.button, otp.length !== 4 && styles.buttonDisabled]}
              onPress={handleVerifyOtp}
              disabled={otp.length !== 4 || loading}
            >
              {loading ? (
                <ActivityIndicator color="#fff" size="small" />
              ) : (
                <Text style={styles.buttonText}>Verify</Text>
              )}
            </TouchableOpacity>
            <TouchableOpacity onPress={() => { setStep('phone'); setOtp(''); }} style={{ marginTop: 16 }}>
              <Text style={styles.linkText}>Change number</Text>
            </TouchableOpacity>
          </>
        )}

        {step === 'name' && (
          <>
            <Text style={styles.label}>Your Name</Text>
            <TextInput
              style={styles.nameInput}
              value={name}
              onChangeText={setName}
              placeholder="e.g. Rahul"
              placeholderTextColor={Colors.TextMuted}
              autoFocus
              autoCapitalize="words"
            />
            <TouchableOpacity
              style={[styles.button, name.trim().length < 2 && styles.buttonDisabled]}
              onPress={handleNameSubmit}
              disabled={name.trim().length < 2 || loading}
            >
              {loading ? (
                <ActivityIndicator color="#fff" size="small" />
              ) : (
                <Text style={styles.buttonText}>Get Started</Text>
              )}
            </TouchableOpacity>
          </>
        )}
      </View>

      <Text style={styles.terms}>
        By continuing, you agree to our Terms & Privacy Policy
      </Text>
    </KeyboardAvoidingView>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.Background },
  header: {
    alignItems: 'center',
    paddingTop: Platform.OS === 'ios' ? 80 : 60,
    paddingBottom: 32,
  },
  logoSmall: {
    width: 56,
    height: 56,
    borderRadius: 28,
    backgroundColor: Colors.PrimaryGreen,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 12,
  },
  logoText: { fontSize: 22, fontWeight: '700', color: '#fff' },
  appTitle: { fontSize: 24, fontWeight: '700', color: Colors.TextPrimary },
  appSubtitle: { fontSize: 14, color: Colors.TextSecondary, marginTop: 6, textAlign: 'center', paddingHorizontal: 40 },
  form: { paddingHorizontal: 28 },
  label: { fontSize: 14, fontWeight: '600', color: Colors.TextPrimary, marginBottom: 8 },
  subLabel: { fontSize: 13, color: Colors.TextSecondary, marginBottom: 12 },
  phoneRow: { flexDirection: 'row', gap: 8 },
  countryCode: {
    width: 56,
    height: 52,
    borderRadius: 12,
    backgroundColor: '#fff',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#E0E0E0',
  },
  countryCodeText: { fontSize: 15, fontWeight: '600', color: Colors.TextPrimary },
  phoneInput: {
    flex: 1,
    height: 52,
    borderRadius: 12,
    backgroundColor: '#fff',
    paddingHorizontal: 16,
    fontSize: 17,
    color: Colors.TextPrimary,
    borderWidth: 1,
    borderColor: '#E0E0E0',
    letterSpacing: 1,
  },
  otpInput: {
    height: 52,
    borderRadius: 12,
    backgroundColor: '#fff',
    fontSize: 22,
    fontWeight: '600',
    color: Colors.TextPrimary,
    borderWidth: 1,
    borderColor: '#E0E0E0',
    letterSpacing: 8,
    paddingHorizontal: 20,
  },
  nameInput: {
    height: 52,
    borderRadius: 12,
    backgroundColor: '#fff',
    paddingHorizontal: 16,
    fontSize: 17,
    color: Colors.TextPrimary,
    borderWidth: 1,
    borderColor: '#E0E0E0',
  },
  button: {
    height: 52,
    borderRadius: 12,
    backgroundColor: Colors.PrimaryGreen,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 20,
  },
  buttonDisabled: { backgroundColor: '#B0BEC5' },
  buttonText: { color: '#fff', fontSize: 16, fontWeight: '600' },
  linkText: { color: Colors.PrimaryGreen, fontSize: 14, textAlign: 'center' },
  otpHint: { fontSize: 13, color: Colors.TextSecondary, marginBottom: 8, textAlign: 'center' },
  terms: {
    position: 'absolute',
    bottom: Platform.OS === 'ios' ? 40 : 24,
    left: 0,
    right: 0,
    fontSize: 11,
    color: Colors.TextMuted,
    textAlign: 'center',
  },
});
