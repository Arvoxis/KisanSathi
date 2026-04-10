package com.kisansathi.app.ui.screens.fasaldoc

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.kisansathi.app.domain.model.PlantDiagnosis
import com.kisansathi.app.domain.model.RiskLevel
import com.kisansathi.app.ml.PlantDiagnosisEngine
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun FasalDocScreen(onBack: () -> Unit) {
    val diagnosisEngine = remember { PlantDiagnosisEngine() }
    var isScanning by remember { mutableStateOf(false) }
    var diagnosis by remember { mutableStateOf<PlantDiagnosis?>(null) }
    var showCamera by remember { mutableStateOf(true) }

    LaunchedEffect(isScanning) {
        if (isScanning) {
            delay(2500) // Simulate scanning
            diagnosis = diagnosisEngine.diagnose(null)
            isScanning = false
            showCamera = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        KisanTopBar(title = "📷 FasalDoc - Plant Scanner", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showCamera) {
                // Camera preview placeholder
                CameraPreviewSection(
                    isScanning = isScanning,
                    onScan = { isScanning = true }
                )
            }

            // Results
            diagnosis?.let { result ->
                DiagnosisResultCard(
                    diagnosis = result,
                    onScanAgain = {
                        diagnosis = null
                        showCamera = true
                    }
                )
            }
        }
    }
}

@Composable
private fun CameraPreviewSection(
    isScanning: Boolean,
    onScan: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Camera placeholder with scan animation
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF263238)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Grid lines
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Corner brackets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CornerBracket(isTopLeft = true)
                        CornerBracket(isTopLeft = false)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CornerBracket(isTopLeft = true, isBottom = true)
                        CornerBracket(isTopLeft = false, isBottom = true)
                    }
                }

                if (isScanning) {
                    // Scanning line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                            .offset(y = (scanOffset * 200 - 100).dp)
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        PrimaryGreenLight,
                                        PrimaryGreen,
                                        PrimaryGreenLight,
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                // Center icon
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isScanning) "🔍" else "🌿",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isScanning) "Scanning..." else "Point camera at plant leaf",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                    if (isScanning) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = PrimaryGreenLight,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Scan button
        Button(
            onClick = onScan,
            enabled = !isScanning,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                disabledContainerColor = PrimaryGreen.copy(alpha = 0.5f)
            )
        ) {
            Text("📷", fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isScanning) "Scanning..." else "Scan Plant",
                style = MaterialTheme.typography.labelLarge,
                fontSize = 20.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Place the affected leaf clearly in the frame",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CornerBracket(isTopLeft: Boolean, isBottom: Boolean = false) {
    val color = PrimaryGreenLight
    Box(modifier = Modifier.size(32.dp)) {
        // Simplified corner bracket using border
        Box(
            modifier = Modifier
                .size(32.dp)
                .then(
                    when {
                        isTopLeft && !isBottom -> Modifier.border(
                            width = 3.dp,
                            color = color,
                            shape = RoundedCornerShape(topStart = 8.dp)
                        )
                        !isTopLeft && !isBottom -> Modifier.border(
                            width = 3.dp,
                            color = color,
                            shape = RoundedCornerShape(topEnd = 8.dp)
                        )
                        isTopLeft && isBottom -> Modifier.border(
                            width = 3.dp,
                            color = color,
                            shape = RoundedCornerShape(bottomStart = 8.dp)
                        )
                        else -> Modifier.border(
                            width = 3.dp,
                            color = color,
                            shape = RoundedCornerShape(bottomEnd = 8.dp)
                        )
                    }
                )
        )
    }
}

@Composable
private fun DiagnosisResultCard(
    diagnosis: PlantDiagnosis,
    onScanAgain: () -> Unit
) {
    val severityColor = when (diagnosis.severity) {
        RiskLevel.LOW -> SuccessGreen
        RiskLevel.MODERATE -> WarningOrange
        RiskLevel.HIGH -> ErrorRed
    }

    val severityBg = when (diagnosis.severity) {
        RiskLevel.LOW -> SuccessGreen.copy(alpha = 0.1f)
        RiskLevel.MODERATE -> WarningOrange.copy(alpha = 0.1f)
        RiskLevel.HIGH -> ErrorRed.copy(alpha = 0.1f)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Result header
        Spacer(modifier = Modifier.height(16.dp))
        Text("✅ Scan Complete", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
        Spacer(modifier = Modifier.height(16.dp))

        // Main result card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Disease name and severity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = diagnosis.diseaseName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreenDark
                        )
                        Text(
                            text = diagnosis.diseaseNameHindi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    // Severity badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = severityBg
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = when (diagnosis.severity) {
                                    RiskLevel.LOW -> "🟢"
                                    RiskLevel.MODERATE -> "🟡"
                                    RiskLevel.HIGH -> "🔴"
                                },
                                fontSize = 20.sp
                            )
                            Text(
                                text = diagnosis.severity.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = severityColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Confidence bar
                Text(
                    text = "Confidence",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { diagnosis.confidence },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = PrimaryGreen,
                    trackColor = SecondaryGreenLight,
                )
                Text(
                    text = "${(diagnosis.confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = SecondaryGreenLight)
                Spacer(modifier = Modifier.height(16.dp))

                // Remedy
                SectionHeader(title = "Remedy", emoji = "💊")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = diagnosis.remedy,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundLight
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Dosage
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AccentYellow.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💉", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Dosage",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentYellowDark,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = diagnosis.dosage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnBackgroundLight
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Scan again button
        OutlinedButton(
            onClick = onScanAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
            border = BorderStroke(2.dp, PrimaryGreen)
        ) {
            Text("📷", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Scan Another Plant",
                style = MaterialTheme.typography.labelLarge,
                fontSize = 16.sp
            )
        }
    }
}
