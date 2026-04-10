package com.kisansathi.app.ml

import android.content.Context
import android.graphics.Bitmap
import com.kisansathi.app.domain.model.PlantDiagnosis
import com.kisansathi.app.domain.model.RiskLevel
import org.json.JSONObject
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/**
 * Real TFLite plant disease diagnosis engine.
 *
 * Model: MobileNetV2, input 224x224x3 FLOAT32, output 38-class softmax.
 * Assets required:
 *   - fasaldoc.tflite   (the TFLite model)
 *   - labels.txt        (38 class names, one per line)
 *   - disease_remedy.json (38-entry lookup keyed by class index)
 */
class PlantDiagnosisEngine(private val context: Context) {

    private val interpreter: Interpreter
    private val labels: List<String>
    private val remedyData: JSONObject

    init {
        interpreter = Interpreter(loadModelFile())
        labels = loadLabels()
        remedyData = loadRemedyData()
    }

    /**
     * Run TFLite inference on a camera bitmap.
     * Returns a PlantDiagnosis populated from disease_remedy.json.
     */
    fun diagnose(bitmap: Bitmap?): PlantDiagnosis {
        if (bitmap == null) return fallbackDiagnosis()

        val scaled = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
        val inputBuffer = bitmapToByteBuffer(scaled)

        val output = Array(1) { FloatArray(NUM_CLASSES) }
        interpreter.run(inputBuffer, output)

        val scores = output[0]
        val classIndex = scores.indices.maxByOrNull { scores[it] } ?: 0
        val confidence = scores[classIndex]

        return buildDiagnosis(classIndex, confidence)
    }

    private fun bitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * NUM_CHANNELS)
        buffer.order(ByteOrder.nativeOrder())
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        for (pixel in pixels) {
            buffer.putFloat(((pixel shr 16) and 0xFF) / 255f) // R
            buffer.putFloat(((pixel shr 8) and 0xFF) / 255f)  // G
            buffer.putFloat((pixel and 0xFF) / 255f)           // B
        }
        return buffer
    }

    private fun buildDiagnosis(classIndex: Int, confidence: Float): PlantDiagnosis {
        return try {
            val entry = remedyData.getJSONObject(classIndex.toString())
            val severity = when (entry.getString("severity")) {
                "none"     -> RiskLevel.LOW
                "medium"   -> RiskLevel.MODERATE
                "high"     -> RiskLevel.HIGH
                "critical" -> RiskLevel.HIGH
                else       -> RiskLevel.MODERATE
            }
            PlantDiagnosis(
                diseaseName      = entry.getString("disease_name"),
                diseaseNameHindi = entry.getString("disease_name_hindi"),
                confidence       = confidence,
                remedy           = entry.getString("remedy"),
                remedyHindi      = entry.getString("remedy_hindi"),
                dosage           = entry.getString("dosage"),
                dosageHindi      = entry.getString("dosage_hindi"),
                severity         = severity
            )
        } catch (e: Exception) {
            PlantDiagnosis(
                diseaseName      = labels.getOrElse(classIndex) { "Unknown" },
                diseaseNameHindi = "अज्ञात",
                confidence       = confidence,
                remedy           = "Please consult an agricultural expert.",
                remedyHindi      = "कृपया कृषि विशेषज्ञ से परामर्श करें।",
                dosage           = "N/A",
                dosageHindi      = "लागू नहीं",
                severity         = RiskLevel.MODERATE
            )
        }
    }

    private fun fallbackDiagnosis() = PlantDiagnosis(
        diseaseName      = "Scan Failed",
        diseaseNameHindi = "स्कैन विफल",
        confidence       = 0f,
        remedy           = "Could not capture image. Please try again.",
        remedyHindi      = "चित्र कैप्चर नहीं हो सका। कृपया पुनः प्रयास करें।",
        dosage           = "N/A",
        dosageHindi      = "लागू नहीं",
        severity         = RiskLevel.LOW
    )

    fun isModelLoaded(): Boolean = true

    fun close() = interpreter.close()

    private fun loadModelFile(): java.nio.MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(MODEL_FILENAME)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        return inputStream.channel.map(
            FileChannel.MapMode.READ_ONLY,
            fileDescriptor.startOffset,
            fileDescriptor.declaredLength
        )
    }

    private fun loadLabels(): List<String> =
        context.assets.open(LABELS_FILENAME)
            .bufferedReader()
            .readLines()
            .filter { it.isNotBlank() }

    private fun loadRemedyData(): JSONObject {
        val json = context.assets.open(REMEDY_FILENAME)
            .bufferedReader()
            .use { it.readText() }
        return JSONObject(json)
    }

    companion object {
        const val MODEL_FILENAME  = "fasaldoc.tflite"
        const val LABELS_FILENAME = "labels.txt"
        const val REMEDY_FILENAME = "disease_remedy.json"
        const val INPUT_SIZE      = 224
        const val NUM_CLASSES     = 38
        const val NUM_CHANNELS    = 3
    }
}
