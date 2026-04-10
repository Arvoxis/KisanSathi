import React, { useState, useEffect } from 'react';
import { ActivityIndicator, View, StyleSheet } from 'react-native';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import AsyncStorage from '@react-native-async-storage/async-storage';

import { SplashScreen } from './src/screens/SplashScreen';
import { LoginScreen } from './src/screens/LoginScreen';
import { HomeScreen } from './src/screens/HomeScreen';
import { ScanScreen } from './src/screens/ScanScreen';
import { ResultScreen } from './src/screens/ResultScreen';
import { CropSuggestionScreen } from './src/screens/CropSuggestionScreen';
import { KisanSahayakScreen } from './src/screens/KisanSahayakScreen';
import { Colors } from './src/theme/colors';

const Stack = createNativeStackNavigator();

type AppState = 'loading' | 'splash' | 'login' | 'home';

export default function App() {
  const [appState, setAppState] = useState<AppState>('loading');
  const [userName, setUserName] = useState('Kisan');

  useEffect(() => { checkAuth(); }, []);

  const checkAuth = async () => {
    try {
      const isLoggedIn = await AsyncStorage.getItem('kisansathi_logged_in');
      setAppState('splash');
    } catch {
      setAppState('splash');
    }
  };

  const handleSplashFinish = async () => {
    const isLoggedIn = await AsyncStorage.getItem('kisansathi_logged_in');
    if (isLoggedIn === 'true') {
      const storedName = await AsyncStorage.getItem('kisansathi_user_name');
      setUserName(storedName || 'Kisan');
      setAppState('home');
    } else {
      setAppState('login');
    }
  };

  const handleLogin = async () => {
    const storedName = await AsyncStorage.getItem('kisansathi_user_name');
    setUserName(storedName || 'Kisan');
    setAppState('home');
  };

  const handleLogout = () => {
    setUserName('Kisan');
    setAppState('login');
  };

  if (appState === 'loading') {
    return (
      <View style={styles.loading}>
        <ActivityIndicator size="large" color={Colors.PrimaryGreen} />
      </View>
    );
  }

  if (appState === 'splash') {
    return <SplashScreen onFinish={handleSplashFinish} />;
  }

  if (appState === 'login') {
    return <LoginScreen onLogin={handleLogin} />;
  }

  return (
    <NavigationContainer>
      <Stack.Navigator
        initialRouteName="Home"
        screenOptions={{ headerShown: false, animation: 'slide_from_right' }}
      >
        <Stack.Screen
          name="Home"
          component={HomeScreen}
          initialParams={{ userName, onLogout: handleLogout }}
        />
        <Stack.Screen name="Scan" component={ScanScreen} />
        <Stack.Screen name="Result" component={ResultScreen} options={{ animation: 'fade_from_bottom' }} />
        <Stack.Screen name="CropSuggestion" component={CropSuggestionScreen} />
        <Stack.Screen name="KisanSahayak" component={KisanSahayakScreen} />
      </Stack.Navigator>
    </NavigationContainer>
  );
}

const styles = StyleSheet.create({
  loading: { flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: Colors.Background },
});
