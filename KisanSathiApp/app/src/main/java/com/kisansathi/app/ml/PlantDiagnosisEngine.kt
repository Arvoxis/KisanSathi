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
 * Model:  fasaldoc.tflite  (MobileNetV2, 224x224x3 FLOAT32, 38-class softmax)
 * Assets: fasaldoc.tflite, labels.txt, disease_remedy.json
 */
class PlantDiagnosisEngine(private val context: Context) {

    private val interpreter: Interpreter
    private val labels: List<String>
    private val remedyData: JSONObject

    init {
        val options = Interpreter.Options().apply { setNumThreads(4) }
        interpreter = Interpreter(loadModelFile(), options)
        labels      = loadLabels()
        remedyData  = loadRemedyData()
    }

    fun diagnose(bitmap: Bitmap?): PlantDiagnosis {
        if (bitmap == null) return fallbackDiagnosis()

        val scaled      = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
        val inputBuffer = bitmapToByteBuffer(scaled)
        val output      = Array(1) { FloatArray(NUM_CLASSES) }
        interpreter.run(inputBuffer, output)

        val scores     = output[0]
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
            buffer.putFloat(((pixel shr 16) and 0xFF) / 127.5f - 1f)
            buffer.putFloat(((pixel shr 8)  and 0xFF) / 127.5f - 1f)
            buffer.putFloat((pixel          and 0xFF) / 127.5f - 1f)
        }
        return buffer
    }

    private fun buildDiagnosis(classIndex: Int, confidence: Float): PlantDiagnosis {
        return try {
            val entry    = remedyData.getJSONObject(classIndex.toString())
            val severity = when (entry.getString("severity")) {
                "none"     -> RiskLevel.LOW
                "medium"   -> RiskLevel.MODERATE
                "high",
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
                diseaseName      = labels.getOrElse(classIndex) { "Unknown Disease" },
                diseaseNameHindi = "अज्ञात रोग",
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
        val fd     = context.assets.openFd(MODEL_FILENAME)
        val stream = FileInputStream(fd.fileDescriptor)
        return stream.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
    }

    private fun loadLabels(): List<String> =
        context.assets.open(LABELS_FILENAME).bufferedReader().readLines().filter { it.isNotBlank() }

    private fun loadRemedyData(): JSONObject {
        val json = context.assets.open(REMEDY_FILENAME).bufferedReader().use { it.readText() }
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
