import React, { useState, useRef } from 'react';
import {
  View, Text, ScrollView, TextInput, TouchableOpacity, StyleSheet,
  Platform, FlatList, KeyboardAvoidingView,
} from 'react-native';
import { StatusBar } from 'expo-status-bar';
import { Colors } from '../theme/colors';

interface Message {
  id: number;
  text: string;
  isUser: boolean;
}

const schemeData: Record<string, string> = {
  'pm kisan': 'PM-KISAN provides ₹6,000/year to all farmer families in 3 installments (₹2,000 each). Apply through your local agriculture office or PM-KISAN portal with Aadhaar and land documents.',
  'fasal bima': 'PM Fasal Bima Yojana offers crop insurance at 2% premium for Kharif and 1.5% for Rabi crops. Apply through your bank or insurance company before the season starts.',
  'kcc': 'Kisan Credit Card (KCC) provides credit up to ₹3 lakh at 4% interest. Apply at any bank with your land documents. Includes free crop insurance.',
  'soil health': 'Soil Health Card scheme provides free soil testing and fertilizer recommendations. Visit your nearest Krishi Vigyan Kendra for testing.',
  'irrigation': 'PM Krishi Sinchai Yojana gives 55-80% subsidy on drip/sprinkler irrigation systems. Apply through your district agriculture office.',
};

const quickTopics = ['PM-KISAN', 'Fasal Bima', 'KCC Loan', 'Soil Health', 'Irrigation'];

function getResponse(query: string): string {
  const lower = query.toLowerCase();
  for (const key in schemeData) {
    if (lower.includes(key) || lower.includes(key.replace(' ', ''))) {
      return schemeData[key];
    }
  }
  if (lower.includes('scheme') || lower.includes('yojana')) {
    return 'Available schemes:\n\n1. PM-KISAN — ₹6,000/year direct transfer\n2. PM Fasal Bima — Crop insurance\n3. KCC — Credit at 4% interest\n4. Soil Health Card — Free soil testing\n5. PM Krishi Sinchai — Irrigation subsidy\n\nAsk about any specific scheme for details.';
  }
  if (lower.includes('wheat') || lower.includes('rice') || lower.includes('crop')) {
    return 'For crop-specific advice, use the Smart Crop Suggestion feature on the home screen. It considers your soil, season, and market conditions to recommend the best crops.';
  }
  if (lower.includes('weather') || lower.includes('rain')) {
    return 'Current conditions: 34°C, 65% humidity, expected rainfall 850mm this season. Monsoon is normal this year. Good conditions for Kharif crops.';
  }
  return 'I can help with government schemes, farming tips, and crop advice.\n\nTry asking about:\n• PM-KISAN\n• Fasal Bima\n• KCC Loan\n• Any crop question';
}

export const KisanSahayakScreen = ({ navigation }: any) => {
  const [messages, setMessages] = useState<Message[]>([
    { id: 1, text: 'Hi! I\'m Kisan Sahayak. Ask me about government schemes, farming tips, or crop advice.', isUser: false },
  ]);
  const [input, setInput] = useState('');
  const flatRef = useRef<FlatList>(null);

  const send = (text: string) => {
    if (!text.trim()) return;
    const userMsg: Message = { id: Date.now(), text, isUser: true };
    setMessages(prev => [...prev, userMsg]);
    setInput('');

    setTimeout(() => {
      const reply: Message = { id: Date.now() + 1, text: getResponse(text), isUser: false };
      setMessages(prev => [...prev, reply]);
    }, 600);
  };

  return (
    <KeyboardAvoidingView
      style={styles.container}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    >
      <StatusBar style="dark" />

      <View style={styles.topBar}>
        <TouchableOpacity onPress={() => navigation.goBack()}>
          <Text style={styles.backText}>Back</Text>
        </TouchableOpacity>
        <Text style={styles.title}>Kisan Sahayak</Text>
        <View style={{ width: 40 }} />
      </View>

      {/* Quick topics */}
      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.quickRow} contentContainerStyle={{ paddingHorizontal: 16 }}>
        {quickTopics.map((t, i) => (
          <TouchableOpacity key={i} style={styles.quickChip} onPress={() => send(t)}>
            <Text style={styles.quickText}>{t}</Text>
          </TouchableOpacity>
        ))}
      </ScrollView>

      {/* Messages */}
      <FlatList
        ref={flatRef}
        data={messages}
        keyExtractor={item => item.id.toString()}
        contentContainerStyle={{ padding: 16 }}
        onContentSizeChange={() => flatRef.current?.scrollToEnd()}
        renderItem={({ item }) => (
          <View style={[styles.bubble, item.isUser ? styles.bubbleUser : styles.bubbleBot]}>
            <Text style={[styles.bubbleText, item.isUser && { color: '#fff' }]}>{item.text}</Text>
          </View>
        )}
      />

      {/* Input */}
      <View style={styles.inputBar}>
        <TextInput
          style={styles.input}
          value={input}
          onChangeText={setInput}
          placeholder="Ask about schemes, crops..."
          placeholderTextColor={Colors.TextMuted}
          onSubmitEditing={() => send(input)}
          returnKeyType="send"
        />
        <TouchableOpacity style={styles.sendBtn} onPress={() => send(input)}>
          <Text style={styles.sendText}>Send</Text>
        </TouchableOpacity>
      </View>
    </KeyboardAvoidingView>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.Background },
  topBar: {
    flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between',
    paddingTop: Platform.OS === 'ios' ? 56 : 42, paddingHorizontal: 16, paddingBottom: 10,
  },
  backText: { fontSize: 15, color: Colors.PrimaryGreen, fontWeight: '500' },
  title: { fontSize: 17, fontWeight: '600', color: Colors.TextPrimary },
  quickRow: { maxHeight: 40, marginBottom: 4 },
  quickChip: {
    backgroundColor: '#fff', borderRadius: 8, paddingHorizontal: 12, paddingVertical: 7,
    marginRight: 6, borderWidth: 1, borderColor: '#E0E0E0',
  },
  quickText: { fontSize: 12, color: Colors.PrimaryGreen, fontWeight: '500' },
  bubble: { maxWidth: '82%', borderRadius: 12, padding: 12, marginBottom: 8 },
  bubbleUser: { alignSelf: 'flex-end', backgroundColor: Colors.PrimaryGreen },
  bubbleBot: {
    alignSelf: 'flex-start', backgroundColor: '#fff',
    borderWidth: 1, borderColor: '#EEEEEE',
  },
  bubbleText: { fontSize: 14, lineHeight: 20, color: Colors.TextPrimary },
  inputBar: {
    flexDirection: 'row', alignItems: 'center', padding: 12,
    backgroundColor: '#fff', borderTopWidth: 1, borderTopColor: '#EEEEEE',
    paddingBottom: Platform.OS === 'ios' ? 28 : 12,
  },
  input: {
    flex: 1, height: 44, borderRadius: 10, backgroundColor: '#F5F5F5',
    paddingHorizontal: 14, fontSize: 15, color: Colors.TextPrimary,
    borderWidth: 1, borderColor: '#E0E0E0',
  },
  sendBtn: {
    marginLeft: 8, height: 44, paddingHorizontal: 16, borderRadius: 10,
    backgroundColor: Colors.PrimaryGreen, justifyContent: 'center', alignItems: 'center',
  },
  sendText: { color: '#fff', fontSize: 14, fontWeight: '600' },
});
