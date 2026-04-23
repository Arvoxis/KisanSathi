package com.kisansathi.app.ml

import android.content.Context
import org.json.JSONObject
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/**
 * On-device crop suggestion using the INT8-quantized TFLite model.
 *
 * Model: crop_model_int8.tflite
 * Input:  [1 x 7] float32 — N, P, K, temperature, humidity, ph, rainfall
 * Output: [1 x 22] float32 — softmax scores for 22 crop classes
 * Labels: label_map.json  — {"0": "apple", "1": "banana", ...}
 */
class CropSuggestionEngine(private val context: Context) {

    private val interpreter: Interpreter
    private val labelMap: Map<Int, String>

    init {
        interpreter = Interpreter(loadModelFile())
        labelMap = loadLabelMap()
    }

    /**
     * Predict best crop given soil and climate parameters.
     * All inputs are raw values (no normalisation needed — model handles it).
     *
     * @param n         Nitrogen content in soil (kg/ha), typical 0–140
     * @param p         Phosphorus content (kg/ha), typical 5–145
     * @param k         Potassium content (kg/ha), typical 5–205
     * @param temp      Temperature in °C, typical 8–44
     * @param humidity  Relative humidity %, typical 14–100
     * @param ph        Soil pH, typical 3.5–9.9
     * @param rainfall  Annual rainfall mm, typical 20–300
     * @return Predicted crop name (lowercase, e.g. "rice")
     */
    fun suggest(
        n: Float, p: Float, k: Float,
        temp: Float, humidity: Float,
        ph: Float, rainfall: Float
    ): String {
        val inputBuffer = ByteBuffer.allocateDirect(4 * 7).apply {
            order(ByteOrder.nativeOrder())
            putFloat(n)
            putFloat(p)
            putFloat(k)
            putFloat(temp)
            putFloat(humidity)
            putFloat(ph)
            putFloat(rainfall)
        }

        val output = Array(1) { FloatArray(NUM_CLASSES) }
        interpreter.run(inputBuffer, output)

        val scores = output[0]
        val classIndex = scores.indices.maxByOrNull { scores[it] } ?: 0
        return labelMap[classIndex] ?: "rice"
    }

    fun close() = interpreter.close()

    private fun loadModelFile(): java.nio.MappedByteBuffer {
        val fd = context.assets.openFd(MODEL_FILENAME)
        val stream = FileInputStream(fd.fileDescriptor)
        return stream.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
    }

    private fun loadLabelMap(): Map<Int, String> {
        val json = context.assets.open(LABEL_MAP_FILENAME).bufferedReader().use { it.readText() }
        val obj = JSONObject(json)
        return obj.keys().asSequence().associate { key -> key.toInt() to obj.getString(key) }
    }

    companion object {
        const val MODEL_FILENAME     = "crop_model_int8.tflite"
        const val LABEL_MAP_FILENAME = "label_map.json"
        const val NUM_CLASSES        = 22
    }
}
