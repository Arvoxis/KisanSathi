package com.kisansathi.app.ui.screens.fasaldoc

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kisansathi.app.domain.model.PlantDiagnosis
import com.kisansathi.app.domain.model.RiskLevel
import com.kisansathi.app.ml.PlantDiagnosisEngine
import com.kisansathi.app.ui.components.*
import com.kisansathi.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun FasalDocScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val diagnosisEngine = remember { PlantDiagnosisEngine(context) }
    DisposableEffect(Unit) { onDispose { diagnosisEngine.close() } }

    // TTS engine for Hindi readback
    val tts = remember { mutableStateOf<TextToSpeech?>(null) }
    var isSpeaking by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.setLanguage(Locale("hi", "IN"))
            }
        }
        tts.value = engine
        onDispose {
            tts.value?.stop()
            tts.value?.shutdown()
            tts.value = null
        }
    }

    // CameraX
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }

    var isScanning by remember { mutableStateOf(false) }
    var diagnosis by remember { mutableStateOf<PlantDiagnosis?>(null) }
    var showCamera by remember { mutableStateOf(true) }

    // Camera permission
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    // Bind camera when permission is granted and camera is visible
    LaunchedEffect(hasCameraPermission, showCamera) {
        if (!hasCameraPermission || !showCamera) return@LaunchedEffect
        val provider = withContext(Dispatchers.IO) {
            ProcessCameraProvider.getInstance(context).get()
        }
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        val selector = CameraSelector.DEFAULT_BACK_CAMERA
        provider.unbindAll()
        provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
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
                if (hasCameraPermission) {
                    CameraPreviewSection(
                        previewView = previewView,
                        isScanning = isScanning,
                        onScan = {
                            isScanning = true
                            imageCapture.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        // Decode JPEG bytes to Bitmap
                                        val buffer = image.planes[0].buffer
                                        val bytes = ByteArray(buffer.remaining())
                                        buffer.get(bytes)
                                        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                        image.close()
                                        scope.launch {
                                            diagnosis = diagnosisEngine.diagnose(bitmap)
                                            isScanning = false
                                            showCamera = false
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        isScanning = false
                                    }
                                }
                            )
                        }
                    )
                } else {
                    // Permission request card
                    PermissionRequestCard(
                        onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                    )
                }
            }

            diagnosis?.let { result ->
                // Derive a crop risk score from disease severity (static fallback — Step 3 wires to real API)
                val riskScore = when (result.severity) {
                    RiskLevel.LOW      -> 18
                    RiskLevel.MODERATE -> 48
                    RiskLevel.HIGH     -> 74
                }

                DiagnosisResultCard(
                    diagnosis = result,
                    riskScore = riskScore,
                    isSpeaking = isSpeaking,
                    onVoiceClick = {
                        val engine = tts.value ?: return@DiagnosisResultCard
                        if (isSpeaking) {
                            engine.stop()
                            isSpeaking = false
                        } else {
                            val text = "${result.diseaseNameHindi}। उपचार: ${result.remedyHindi}। खुराक: ${result.dosageHindi}"
                            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "fasaldoc_tts")
                            isSpeaking = true
                            // Reset speaking state after readback completes
                            engine.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) {}
                                override fun onDone(utteranceId: String?) { isSpeaking = false }
                                override fun onError(utteranceId: String?) { isSpeaking = false }
                            })
                        }
                    },
                    onScanAgain = {
                        diagnosis = null
                        isSpeaking = false
                        tts.value?.stop()
                        showCamera = true
                    }
                )
            }
        }
    }
}

@Composable
private fun CameraPreviewSection(
    previewView: PreviewView,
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
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF263238)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Live camera preview
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp))
                )

                // Corner brackets overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // Top-left
                    CornerBracket(Modifier.align(Alignment.TopStart), isTop = true, isLeft = true)
                    // Top-right
                    CornerBracket(Modifier.align(Alignment.TopEnd), isTop = true, isLeft = false)
                    // Bottom-left
                    CornerBracket(Modifier.align(Alignment.BottomStart), isTop = false, isLeft = true)
                    // Bottom-right
                    CornerBracket(Modifier.align(Alignment.BottomEnd), isTop = false, isLeft = false)
                }

                // Scanning line overlay
                if (isScanning) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                            .align(Alignment.TopStart)
                            .offset(y = (scanOffset * 200 - 100 + 150).dp)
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
                    // Scanning indicator
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = PrimaryGreenLight,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scanning...", color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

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
private fun CornerBracket(
    modifier: Modifier = Modifier,
    isTop: Boolean,
    isLeft: Boolean
) {
    val color = PrimaryGreenLight
    val cornerShape = when {
        isTop && isLeft   -> RoundedCornerShape(topStart = 8.dp)
        isTop && !isLeft  -> RoundedCornerShape(topEnd = 8.dp)
        !isTop && isLeft  -> RoundedCornerShape(bottomStart = 8.dp)
        else              -> RoundedCornerShape(bottomEnd = 8.dp)
    }
    Box(
        modifier = modifier
            .size(32.dp)
            .border(width = 3.dp, color = color, shape = cornerShape)
    )
}

@Composable
private fun PermissionRequestCard(onRequest: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("📷", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Camera Access Needed",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreenDark
            )
            Text(
                text = "कैमरा की अनुमति आवश्यक है",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onRequest,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Grant Camera Permission", color = Color.White)
            }
        }
    }
}

@Composable
private fun DiagnosisResultCard(
    diagnosis: PlantDiagnosis,
    riskScore: Int,
    isSpeaking: Boolean,
    onVoiceClick: () -> Unit,
    onScanAgain: () -> Unit
) {
    val severityColor = when (diagnosis.severity) {
        RiskLevel.LOW      -> SuccessGreen
        RiskLevel.MODERATE -> WarningOrange
        RiskLevel.HIGH     -> ErrorRed
    }
    val severityBg = severityColor.copy(alpha = 0.1f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("✅ Scan Complete", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
        Spacer(modifier = Modifier.height(16.dp))

        // Disease diagnosis card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Disease name + severity badge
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
                    Surface(shape = RoundedCornerShape(16.dp), color = severityBg) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = when (diagnosis.severity) {
                                    RiskLevel.LOW      -> "🟢"
                                    RiskLevel.MODERATE -> "🟡"
                                    RiskLevel.HIGH     -> "🔴"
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
                Text("Confidence", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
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
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = diagnosis.remedyHindi,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Dosage card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AccentYellow.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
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
                                style = MaterialTheme.typography.bodySmall,
                                color = OnBackgroundLight
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = diagnosis.dosageHindi,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Only show voice button if there's a real diagnosis
                if (diagnosis.diseaseName != "Scan Failed") {
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = SecondaryGreenLight)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "हिंदी में सुनें",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryGreenDark
                            )
                            Text(
                                text = "Listen remedy in Hindi",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        VoiceButton(
                            isListening = isSpeaking,
                            onClick = onVoiceClick
                        )
                    }
                }
            }
        }

        // Crop risk score section
        if (diagnosis.diseaseName != "Scan Failed") {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SectionHeader(title = "Crop Risk Score", emoji = "📊")
                    Spacer(modifier = Modifier.height(16.dp))
                    RiskGauge(
                        score = riskScore,
                        label = "Overall Risk",
                        size = 160
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            riskScore <= 33 -> "Conditions look good. Continue regular monitoring."
                            riskScore <= 66 -> "Moderate risk. Apply remedies promptly."
                            else            -> "High risk detected. Act immediately."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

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

        Spacer(modifier = Modifier.height(24.dp))
    }
}
