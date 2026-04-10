package com.kisansathi.app.ui.screens.chatbot

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kisansathi.app.domain.model.ChatMessage
import com.kisansathi.app.ui.components.ChatBubble
import com.kisansathi.app.ui.components.KisanTopBar
import com.kisansathi.app.ui.components.VoiceButton
import com.kisansathi.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatbotScreen(onBack: () -> Unit) {
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    id = 1,
                    text = "Namaste! 🙏 I am Kisan Sahayak, your farming assistant. Ask me anything about crops, weather, farming tips, or government schemes!",
                    isUser = false
                )
            )
        )
    }
    var inputText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var isTyping by remember { mutableStateOf(false) }
    var isOnlineMode by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Predefined responses for demo
    val responses = remember {
        mapOf(
            "wheat" to "🌾 Wheat is best grown in Rabi season (Oct-Mar). Key tips:\n• Sow in November for best results\n• Use HD-2967 or PBW-343 varieties\n• Irrigate 4-6 times during crop cycle\n• Expected yield: 20-25 quintals/acre\n• Current MSP: ₹2,275/quintal",
            "rice" to "🌾 Rice is a Kharif crop (Jun-Oct). Tips:\n• Transplant in June-July\n• Use Pusa Basmati or IR-36 varieties\n• Maintain 5cm standing water\n• Watch for blast and BPH\n• Current MSP: ₹2,183/quintal",
            "weather" to "🌦 Current weather outlook:\n• Temperature: 38°C (high)\n• Rain expected in 3-4 days\n• Heatwave warning active\n• Ensure irrigation for standing crops\n• Protect harvested grain from rain",
            "pest" to "🐛 Common pest management tips:\n• Monitor fields weekly\n• Use neem-based pesticides first\n• Apply chemical pest control only if needed\n• Spray early morning or late evening\n• Read labels carefully for dosage",
            "loan" to "💳 Kisan Credit Card (KCC):\n• Credit up to ₹3 lakh at 4% interest\n• Available at all banks\n• Apply with land documents\n• Interest subvention from govt\n• Crop insurance included",
            "soil" to "🧪 Soil health tips:\n• Get Soil Health Card tested free at KVK\n• Add organic matter (FYM/compost)\n• Rotate legumes with cereals\n• Avoid excessive chemical fertilizers\n• Test soil every 2-3 years",
            "scheme" to "🏛 Key government schemes:\n1. PM-KISAN: ₹6,000/year direct transfer\n2. PM Fasal Bima: Crop insurance\n3. Soil Health Card: Free soil testing\n4. KCC: Credit at 4%\n5. PM Krishi Sinchai Yojana: Irrigation support\n\nVisit the Govt Schemes section for details!",
            "irrigation" to "💧 Irrigation tips:\n• Drip irrigation saves 40-60% water\n• Sprinkler irrigation for wheat/pulses\n• Irrigate early morning or evening\n• PM Krishi Sinchai Yojana gives subsidy\n• Check soil moisture before irrigating"
        )
    }

    fun getResponse(query: String): String {
        val lowerQuery = query.lowercase()
        for ((key, response) in responses) {
            if (lowerQuery.contains(key)) return response
        }
        return "🌱 Thank you for your question! Here are some general tips:\n\n• Check the Weather section for forecasts\n• Use FasalDoc to scan plant diseases\n• Visit Market Trends for latest prices\n• Explore Govt Schemes for financial support\n\nFor specific crop advice, mention the crop name (e.g., 'wheat', 'rice')."
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        messages = messages + ChatMessage(text = text, isUser = true)
        inputText = ""
        isTyping = true

        scope.launch {
            delay(1500) // Simulate thinking
            val response = getResponse(text)
            messages = messages + ChatMessage(text = response, isUser = false)
            isTyping = false
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        KisanTopBar(title = "🎤 Kisan Sahayak", onBack = onBack)

        // Mode toggle
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = if (!isOnlineMode) PrimaryGreen else Color.Transparent,
                    onClick = { isOnlineMode = false }
                ) {
                    Text(
                        text = "📴 Offline",
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        color = if (!isOnlineMode) Color.White else TextSecondary
                    )
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isOnlineMode) PrimaryGreen else Color.Transparent,
                    onClick = { isOnlineMode = true }
                ) {
                    Text(
                        text = "🌐 Online AI",
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOnlineMode) Color.White else TextSecondary
                    )
                }
            }
        }

        // Quick action chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val quickQuestions = listOf("Wheat tips", "Weather", "Schemes", "Pest control")
            quickQuestions.forEach { question ->
                SuggestionChip(
                    onClick = { sendMessage(question) },
                    label = {
                        Text(question, fontSize = 12.sp)
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = SecondaryGreenLight
                    )
                )
            }
        }

        // Chat messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages) { message ->
                ChatBubble(
                    message = message.text,
                    isUser = message.isUser
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (isTyping) {
                item {
                    TypingIndicator()
                }
            }
        }

        // Input area
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Text input
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type your question...") },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = SecondaryGreen
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Voice button
                VoiceButton(
                    isListening = isListening,
                    onClick = {
                        if (isListening) {
                            isListening = false
                            // Simulate voice input
                            sendMessage("What are the best crops for this season?")
                        } else {
                            isListening = true
                        }
                    }
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Send button
                IconButton(
                    onClick = { sendMessage(inputText) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PrimaryGreen)
                ) {
                    Text("➤", fontSize = 20.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "dot1"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 200), RepeatMode.Reverse),
        label = "dot2"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 400), RepeatMode.Reverse),
        label = "dot3"
    )

    Row(
        modifier = Modifier.padding(horizontal = 60.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🌱", fontSize = 14.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(PrimaryGreen.copy(alpha = dot1Alpha))
        )
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(PrimaryGreen.copy(alpha = dot2Alpha))
        )
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(PrimaryGreen.copy(alpha = dot3Alpha))
        )
    }
}
