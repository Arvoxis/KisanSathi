import React from 'react';
import { StatusBar } from 'expo-status-bar';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';

import { HomeScreen } from './src/screens/HomeScreen';
import { WeatherScreen } from './src/screens/WeatherScreen';
import { MarketScreen } from './src/screens/MarketScreen';
import { CropSuggestionScreen } from './src/screens/CropSuggestionScreen';
import { GovtSchemesScreen } from './src/screens/GovtSchemesScreen';
import { CropRiskScreen } from './src/screens/CropRiskScreen';
import { FasalPlannerScreen } from './src/screens/FasalPlannerScreen';
import { FasalDocScreen } from './src/screens/FasalDocScreen';
import { ChatbotScreen } from './src/screens/ChatbotScreen';
import { SettingsScreen } from './src/screens/SettingsScreen';

const Stack = createNativeStackNavigator();

export default function App() {
  return (
    <NavigationContainer>
      <StatusBar style="light" />
      <Stack.Navigator
        initialRouteName="Home"
        screenOptions={{ headerShown: false }}
      >
        <Stack.Screen name="Home" component={HomeScreen} />
        <Stack.Screen name="Weather" component={WeatherScreen} />
        <Stack.Screen name="Market" component={MarketScreen} />
        <Stack.Screen name="CropSuggestion" component={CropSuggestionScreen} />
        <Stack.Screen name="GovtSchemes" component={GovtSchemesScreen} />
        <Stack.Screen name="CropRisk" component={CropRiskScreen} />
        <Stack.Screen name="FasalPlanner" component={FasalPlannerScreen} />
        <Stack.Screen name="FasalDoc" component={FasalDocScreen} />
        <Stack.Screen name="Chatbot" component={ChatbotScreen} />
        <Stack.Screen name="Settings" component={SettingsScreen} />
      </Stack.Navigator>
    </NavigationContainer>
  );
}
