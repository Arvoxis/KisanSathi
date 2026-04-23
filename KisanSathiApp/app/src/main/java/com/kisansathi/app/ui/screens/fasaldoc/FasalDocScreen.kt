package com.kisansathi.app.ui.screens.fasaldoc

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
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

@Composable
fun FasalDocScreen(onBack: () -> Unit) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope          = rememberCoroutineScope()

    // ── Camera permission ─────────────────────────────────────────────────────
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // ── Engine — loaded on IO thread so it never crashes the UI ──────────────
    var diagnosisEngine by remember { mutableStateOf<PlantDiagnosisEngine?>(null) }
    var engineError     by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val engine = PlantDiagnosisEngine(context)
                withContext(Dispatchers.Main) { diagnosisEngine = engine }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    engineError = "Model failed to load: ${e.localizedMessage}"
                }
            }
        }
    }

    // ── State ─────────────────────────────────────────────────────────────────
    var isScanning by remember { mutableStateOf(false) }
    var diagnosis  by remember { mutableStateOf<PlantDiagnosis?>(null) }
    var errorMsg   by remember { mutableStateOf<String?>(null) }

    // ── CameraX ───────────────────────────────────────────────────────────────
    val previewView  = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    LaunchedEffect(hasCameraPermission) {
        if (!hasCameraPermission) return@LaunchedEffect
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val cameraProvider = future.get()
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                imageCapture = capture
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture
                )
            } catch (e: Exception) {
                errorMsg = "Camera error: ${e.localizedMessage}"
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // ── Capture + diagnose ────────────────────────────────────────────────────
    fun captureAndScan() {
        val engine  = diagnosisEngine ?: run { errorMsg = "Model still loading, please wait"; return }
        val capture = imageCapture    ?: run { errorMsg = "Camera not ready, please wait";    return }
        isScanning = true
        errorMsg   = null
        capture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val bitmap = image.toRotatedBitmap()
                    image.close()
                    scope.launch {
                        val result = withContext(Dispatchers.Default) {
                            try { engine.diagnose(bitmap) }
                            catch (e: Exception) { engine.diagnose(null) }
                        }
                        diagnosis  = result
                        isScanning = false
                    }
                }
                override fun onError(e: ImageCaptureException) {
                    errorMsg   = "Capture failed: ${e.localizedMessage}"
                    isScanning = false
                }
            }
        )
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        KisanTopBar(title = "📷 FasalDoc — Plant Scanner", onBack = onBack)

        // Engine load error (model file missing etc.)
        if (engineError != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Text("⚠️", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(engineError!!, textAlign = TextAlign.Center, color = ErrorRed)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Make sure fasaldoc.tflite is in app/src/main/assets/", style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
                }
            }
            return@Column
        }

        // Camera permission denied
        if (!hasCameraPermission) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Text("📷", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Camera permission is required to scan plants.", textAlign = TextAlign.Center, color = TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) { Text("Grant Permission") }
                }
            }
            return@Column
        }

        if (diagnosis == null) {
            // ── Live camera + scan button ──────────────────────────────────
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                    CornerBracketsOverlay()
                    if (isScanning) ScanLineAnimation()

                    if (!isScanning) {
                        Text(
                            text = "Point camera at the affected leaf",
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp)
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("🔍 Analyzing...", color = Color.White, style = MaterialTheme.typography.titleSmall)
                        }
                    }

                    // Model loading indicator
                    if (diagnosisEngine == null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp)
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Loading model...", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                errorMsg?.let {
                    Text("⚠️ $it", color = ErrorRed, style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 20.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = { captureAndScan() },
                    enabled = !isScanning && diagnosisEngine != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen,
                        disabledContainerColor = PrimaryGreen.copy(alpha = 0.4f)
                    )
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Scanning...", style = MaterialTheme.typography.labelLarge, fontSize = 18.sp, color = Color.White)
                    } else if (diagnosisEngine == null) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Loading model...", style = MaterialTheme.typography.labelLarge, fontSize = 16.sp, color = Color.White)
                    } else {
                        Text("📷", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Scan Plant", style = MaterialTheme.typography.labelLarge, fontSize = 20.sp, color = Color.White)
                    }
                }
            }
        } else {
            // ── Result ────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DiagnosisResultCard(
                    diagnosis = diagnosis!!,
                    onScanAgain = { diagnosis = null; errorMsg = null }
                )
            }
        }
    }
}

// ── Overlays ──────────────────────────────────────────────────────────────────

@Composable
private fun CornerBracketsOverlay() {
    Box(modifier = Modifier.fillMaxSize().padding(40.dp)) {
        val color = PrimaryGreenLight
        val size  = 36.dp
        val stroke = 4.dp
        Box(modifier = Modifier.align(Alignment.TopStart).size(size)
            .border(BorderStroke(stroke, color), RoundedCornerShape(topStart = 8.dp)))
        Box(modifier = Modifier.align(Alignment.TopEnd).size(size)
            .border(BorderStroke(stroke, color), RoundedCornerShape(topEnd = 8.dp)))
        Box(modifier = Modifier.align(Alignment.BottomStart).size(size)
            .border(BorderStroke(stroke, color), RoundedCornerShape(bottomStart = 8.dp)))
        Box(modifier = Modifier.align(Alignment.BottomEnd).size(size)
            .border(BorderStroke(stroke, color), RoundedCornerShape(bottomEnd = 8.dp)))
    }
}

@Composable
private fun ScanLineAnimation() {
    val transition = rememberInfiniteTransition(label = "scan")
    val offset by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "line"
    )
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp)
                .offset(y = (offset * 300).dp)
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(listOf(
                        Color.Transparent, PrimaryGreenLight, PrimaryGreen, PrimaryGreenLight, Color.Transparent
                    ))
                )
        )
    }
}

// ── ImageProxy → Bitmap ───────────────────────────────────────────────────────

private fun ImageProxy.toRotatedBitmap(): Bitmap {
    val buffer = planes[0].buffer
    val bytes  = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val bitmap   = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val rotation = imageInfo.rotationDegrees
    return if (rotation != 0) {
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } else bitmap
}

// ── Result card ───────────────────────────────────────────────────────────────

@Composable
private fun DiagnosisResultCard(diagnosis: PlantDiagnosis, onScanAgain: () -> Unit) {
    val severityColor = when (diagnosis.severity) {
        RiskLevel.LOW      -> SuccessGreen
        RiskLevel.MODERATE -> WarningOrange
        RiskLevel.HIGH     -> ErrorRed
    }

    Text("✅ Scan Complete", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
    Spacer(modifier = Modifier.height(16.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(diagnosis.diseaseName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
                    Text(diagnosis.diseaseNameHindi, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Surface(shape = RoundedCornerShape(16.dp), color = severityColor.copy(alpha = 0.1f)) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(when (diagnosis.severity) { RiskLevel.LOW -> "🟢"; RiskLevel.MODERATE -> "🟡"; RiskLevel.HIGH -> "🔴" }, fontSize = 20.sp)
                        Text(diagnosis.severity.displayName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = severityColor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Confidence", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { diagnosis.confidence },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = PrimaryGreen, trackColor = SecondaryGreenLight
            )
            Text("${(diagnosis.confidence * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimaryGreen)

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = SecondaryGreenLight)
            Spacer(modifier = Modifier.height(16.dp))

            SectionHeader(title = "Remedy", emoji = "💊")
            Spacer(modifier = Modifier.height(8.dp))
            Text(diagnosis.remedy, style = MaterialTheme.typography.bodyMedium, color = OnBackgroundLight)
            Spacer(modifier = Modifier.height(4.dp))
            Text(diagnosis.remedyHindi, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AccentYellow.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("💉", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Dosage", style = MaterialTheme.typography.labelMedium, color = AccentYellowDark, fontWeight = FontWeight.Bold)
                        Text(diagnosis.dosage, style = MaterialTheme.typography.bodyMedium, color = OnBackgroundLight)
                        Text(diagnosis.dosageHindi, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))
    OutlinedButton(
        onClick = onScanAgain,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
        border = BorderStroke(2.dp, PrimaryGreen)
    ) {
        Text("📷", fontSize = 20.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Scan Another Plant", style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
    }
}
