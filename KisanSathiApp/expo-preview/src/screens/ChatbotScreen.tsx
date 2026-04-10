import React, { useState, useRef, useEffect } from 'react';
import {
  View, Text, ScrollView, TextInput, TouchableOpacity, StyleSheet,
  KeyboardAvoidingView, Platform, FlatList, Animated,
} from 'react-native';
import { TopBar } from '../components/TopBar';
import { Colors } from '../theme/colors';

interface ChatMsg {
  id: number;
  text: string;
  isUser: boolean;
}

const responses: Record<string, string> = {
  wheat: '🌾 Wheat is best grown in Rabi season (Oct-Mar). Key tips:\n• Sow in November for best results\n• Use HD-2967 or PBW-343 varieties\n• Irrigate 4-6 times during crop cycle\n• Expected yield: 20-25 quintals/acre\n• Current MSP: ₹2,275/quintal',
  rice: '🌾 Rice is a Kharif crop (Jun-Oct). Tips:\n• Transplant in June-July\n• Use Pusa Basmati or IR-36 varieties\n• Maintain 5cm standing water\n• Watch for blast and BPH\n• Current MSP: ₹2,183/quintal',
  weather: '🌦 Current weather outlook:\n• Temperature: 38°C (high)\n• Rain expected in 3-4 days\n• Heatwave warning active\n• Ensure irrigation for standing crops\n• Protect harvested grain from rain',
  pest: '🐛 Common pest management tips:\n• Monitor fields weekly\n• Use neem-based pesticides first\n• Apply chemical pest control only if needed\n• Spray early morning or late evening\n• Read labels carefully for dosage',
  loan: '💳 Kisan Credit Card (KCC):\n• Credit up to ₹3 lakh at 4% interest\n• Available at all banks\n• Apply with land documents\n• Interest subvention from govt\n• Crop insurance included',
  scheme: '🏛 Key government schemes:\n1. PM-KISAN: ₹6,000/year direct transfer\n2. PM Fasal Bima: Crop insurance\n3. Soil Health Card: Free soil testing\n4. KCC: Credit at 4%\n5. PM Krishi Sinchai Yojana: Irrigation support',
};

const getResponse = (query: string): string => {
  const lower = query.toLowerCase();
  for (const key in responses) {
    if (lower.includes(key)) return responses[key];
  }
  return '🌱 Thank you for your question! Here are some general tips:\n\n• Check the Weather section for forecasts\n• Use FasalDoc to scan plant diseases\n• Visit Market Trends for latest prices\n• Explore Govt Schemes for financial support\n\nFor specific crop advice, mention the crop name (e.g., \'wheat\', \'rice\').';
};

export const ChatbotScreen = ({ navigation }: any) => {
  const [messages, setMessages] = useState<ChatMsg[]>([
    { id: 1, text: 'Namaste! 🙏 I am Kisan Sahayak, your farming assistant. Ask me anything about crops, weather, farming tips, or government schemes!', isUser: false },
  ]);
  const [input, setInput] = useState('');
  const [isOnline, setIsOnline] = useState(false);
  const [isTyping, setIsTyping] = useState(false);
  const flatRef = useRef<FlatList>(null);

  // Typing dots animation
  const dot1 = useRef(new Animated.Value(0.3)).current;
  const dot2 = useRef(new Animated.Value(0.3)).current;
  const dot3 = useRef(new Animated.Value(0.3)).current;

  useEffect(() => {
    if (isTyping) {
      const anim = (dot: Animated.Value, delay: number) =>
        Animated.loop(
          Animated.sequence([
            Animated.delay(delay),
            Animated.timing(dot, { toValue: 1, duration: 300, useNativeDriver: true }),
            Animated.timing(dot, { toValue: 0.3, duration: 300, useNativeDriver: true }),
          ])
        );
      anim(dot1, 0).start();
      anim(dot2, 200).start();
      anim(dot3, 400).start();
    } else {
      dot1.setValue(0.3);
      dot2.setValue(0.3);
      dot3.setValue(0.3);
    }
  }, [isTyping]);

  const sendMessage = (text: string) => {
    if (!text.trim()) return;
    const userMsg: ChatMsg = { id: Date.now(), text, isUser: true };
    setMessages(prev => [...prev, userMsg]);
    setInput('');
    setIsTyping(true);

    setTimeout(() => {
      const response = getResponse(text);
      const botMsg: ChatMsg = { id: Date.now() + 1, text: response, isUser: false };
      setMessages(prev => [...prev, botMsg]);
      setIsTyping(false);
    }, 1500);
  };

  const quickQuestions = ['Wheat tips', 'Weather', 'Schemes', 'Pest control'];

  return (
    <KeyboardAvoidingView
      style={styles.container}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    >
      <TopBar title="🎤 Kisan Sahayak" onBack={() => navigation.goBack()} />

      {/* Mode Toggle */}
      <View style={styles.modeBar}>
        <View style={styles.modeToggle}>
          <TouchableOpacity
            style={[styles.modeBtn, !isOnline && styles.modeBtnActive]}
            onPress={() => setIsOnline(false)}
          >
            <Text style={[styles.modeText, !isOnline && { color: '#fff' }]}>📴 Offline</Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={[styles.modeBtn, isOnline && styles.modeBtnActive]}
            onPress={() => setIsOnline(true)}
          >
            <Text style={[styles.modeText, isOnline && { color: '#fff' }]}>🌐 Online AI</Text>
          </TouchableOpacity>
        </View>
      </View>

      {/* Quick Chips */}
      <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.quickRow} contentContainerStyle={{ paddingHorizontal: 20 }}>
        {quickQuestions.map((q, i) => (
          <TouchableOpacity key={i} style={styles.quickChip} onPress={() => sendMessage(q)}>
            <Text style={styles.quickText}>{q}</Text>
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
            {!item.isUser && <Text style={{ fontSize: 14, marginBottom: 2 }}>🌱</Text>}
            <Text style={[styles.bubbleText, item.isUser && { color: '#fff' }]}>{item.text}</Text>
          </View>
        )}
        ListFooterComponent={isTyping ? (
          <View style={styles.typingRow}>
            <Text style={{ fontSize: 14 }}>🌱</Text>
            {[dot1, dot2, dot3].map((d, i) => (
              <Animated.View key={i} style={[styles.typingDot, { opacity: d }]} />
            ))}
          </View>
        ) : null}
      />

      {/* Input Area */}
      <View style={styles.inputBar}>
        <TextInput
          style={styles.input}
          value={input}
          onChangeText={setInput}
          placeholder="Type your question..."
          placeholderTextColor={Colors.TextSecondary}
          onSubmitEditing={() => sendMessage(input)}
        />
        <TouchableOpacity style={styles.voiceBtn}>
          <Text style={{ fontSize: 20 }}>🎤</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={styles.sendBtn}
          onPress={() => sendMessage(input)}
        >
          <Text style={{ color: '#fff', fontSize: 20 }}>➤</Text>
        </TouchableOpacity>
      </View>
    </KeyboardAvoidingView>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.BackgroundLight },
  modeBar: { paddingHorizontal: 20, paddingVertical: 8 },
  modeToggle: { flexDirection: 'row', backgroundColor: '#fff', borderRadius: 12, padding: 4, elevation: 2, shadowColor: '#000', shadowOpacity: 0.06, shadowRadius: 4, shadowOffset: { width: 0, height: 2 } },
  modeBtn: { flex: 1, borderRadius: 8, paddingVertical: 12, alignItems: 'center' },
  modeBtnActive: { backgroundColor: Colors.PrimaryGreen },
  modeText: { fontWeight: '600', color: Colors.TextSecondary },
  quickRow: { maxHeight: 44, marginVertical: 4 },
  quickChip: { backgroundColor: Colors.SecondaryGreenLight, borderRadius: 20, paddingHorizontal: 14, paddingVertical: 8, marginRight: 6 },
  quickText: { fontSize: 12, color: Colors.PrimaryGreenDark },
  bubble: { maxWidth: '80%', borderRadius: 18, padding: 14, marginBottom: 8 },
  bubbleUser: { alignSelf: 'flex-end', backgroundColor: Colors.PrimaryGreen, borderBottomRightRadius: 4 },
  bubbleBot: { alignSelf: 'flex-start', backgroundColor: '#fff', borderBottomLeftRadius: 4, elevation: 1, shadowColor: '#000', shadowOpacity: 0.06, shadowRadius: 2, shadowOffset: { width: 0, height: 1 } },
  bubbleText: { fontSize: 14, lineHeight: 20, color: Colors.OnBackgroundLight },
  typingRow: { flexDirection: 'row', alignItems: 'center', paddingHorizontal: 16, gap: 4, paddingVertical: 8 },
  typingDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: Colors.PrimaryGreen, marginLeft: 4 },
  inputBar: { flexDirection: 'row', alignItems: 'center', padding: 12, backgroundColor: '#fff', borderTopWidth: 1, borderTopColor: Colors.SecondaryGreenLight, paddingBottom: 30 },
  input: { flex: 1, borderWidth: 1, borderColor: Colors.SecondaryGreen, borderRadius: 24, paddingHorizontal: 16, paddingVertical: 10, fontSize: 15 },
  voiceBtn: { width: 44, height: 44, borderRadius: 22, backgroundColor: Colors.SecondaryGreenLight, justifyContent: 'center', alignItems: 'center', marginLeft: 8 },
  sendBtn: { width: 44, height: 44, borderRadius: 14, backgroundColor: Colors.PrimaryGreen, justifyContent: 'center', alignItems: 'center', marginLeft: 4 },
});
