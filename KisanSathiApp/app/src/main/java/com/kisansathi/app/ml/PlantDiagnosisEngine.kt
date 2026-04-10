package com.kisansathi.app.ml

import android.graphics.Bitmap
import com.kisansathi.app.domain.model.PlantDiagnosis
import com.kisansathi.app.domain.model.RiskLevel
import kotlin.random.Random

/**
 * Mock plant disease diagnosis engine.
 *
 * In production, this would load a TFLite model from assets and run
 * real inference. For the demo, it returns realistic hardcoded results.
 *
 * To integrate a real model:
 * 1. Place your model.tflite in app/src/main/assets/
 * 2. Place labels.txt alongside it
 * 3. Replace the diagnose() method with actual TFLite inference
 */
class PlantDiagnosisEngine {

    private val diseases = listOf(
        PlantDiagnosis(
            diseaseName = "Late Blight",
            diseaseNameHindi = "पछेती अंगमारी",
            confidence = 0.92f,
            remedy = "Apply Mancozeb 75% WP @ 2.5g/L or Metalaxyl + Mancozeb @ 2.5g/L. Spray at 7-10 day intervals.",
            remedyHindi = "मैंकोज़ेब 75% WP @ 2.5 ग्राम/लीटर या मेटालैक्सिल + मैंकोज़ेब @ 2.5 ग्राम/लीटर लगाएं। 7-10 दिन के अंतराल पर छिड़काव करें।",
            dosage = "2.5g per litre of water",
            dosageHindi = "2.5 ग्राम प्रति लीटर पानी",
            severity = RiskLevel.HIGH
        ),
        PlantDiagnosis(
            diseaseName = "Powdery Mildew",
            diseaseNameHindi = "चूर्णिल फफूंदी",
            confidence = 0.87f,
            remedy = "Apply Sulphur 80% WP @ 3g/L or Karathane @ 1ml/L. Remove infected leaves.",
            remedyHindi = "सल्फर 80% WP @ 3 ग्राम/लीटर या कैरेथेन @ 1 मिली/लीटर लगाएं। संक्रमित पत्तियाँ हटाएं।",
            dosage = "3g Sulphur per litre of water",
            dosageHindi = "3 ग्राम सल्फर प्रति लीटर पानी",
            severity = RiskLevel.MODERATE
        ),
        PlantDiagnosis(
            diseaseName = "Bacterial Leaf Spot",
            diseaseNameHindi = "जीवाणु पत्ती धब्बा",
            confidence = 0.78f,
            remedy = "Apply Copper Oxychloride @ 3g/L. Avoid overhead irrigation. Remove and destroy infected leaves.",
            remedyHindi = "कॉपर ऑक्सीक्लोराइड @ 3 ग्राम/लीटर लगाएं। ऊपर से सिंचाई से बचें। संक्रमित पत्तियाँ हटाकर नष्ट करें।",
            dosage = "3g Copper Oxychloride per litre",
            dosageHindi = "3 ग्राम कॉपर ऑक्सीक्लोराइड प्रति लीटर",
            severity = RiskLevel.MODERATE
        ),
        PlantDiagnosis(
            diseaseName = "Rust",
            diseaseNameHindi = "रतुआ",
            confidence = 0.85f,
            remedy = "Apply Propiconazole 25% EC @ 1ml/L or Mancozeb @ 2.5g/L. Early detection is key.",
            remedyHindi = "प्रोपिकोनाज़ोल 25% EC @ 1 मिली/लीटर या मैंकोज़ेब @ 2.5 ग्राम/लीटर लगाएं। जल्दी पहचान महत्वपूर्ण है।",
            dosage = "1ml per litre of water",
            dosageHindi = "1 मिली प्रति लीटर पानी",
            severity = RiskLevel.HIGH
        ),
        PlantDiagnosis(
            diseaseName = "Healthy Plant",
            diseaseNameHindi = "स्वस्थ पौधा",
            confidence = 0.95f,
            remedy = "No treatment needed. Continue regular care and monitoring.",
            remedyHindi = "कोई उपचार आवश्यक नहीं। नियमित देखभाल और निगरानी जारी रखें।",
            dosage = "N/A",
            dosageHindi = "लागू नहीं",
            severity = RiskLevel.LOW
        )
    )

    /**
     * Diagnose a plant image.
     * In production: preprocess bitmap → run TFLite interpreter → post-process results
     * Demo mode: returns a random realistic diagnosis
     */
    fun diagnose(bitmap: Bitmap?): PlantDiagnosis {
        // In production, you would:
        // 1. Resize bitmap to model input size (e.g., 224x224)
        // 2. Convert to ByteBuffer with proper normalization
        // 3. Run interpreter.run(inputBuffer, outputBuffer)
        // 4. Map output indices to labels
        // 5. Return highest confidence result

        // Demo: return a random disease with slight confidence variation
        val disease = diseases[Random.nextInt(diseases.size)]
        val confidenceVariation = Random.nextFloat() * 0.1f - 0.05f
        return disease.copy(
            confidence = (disease.confidence + confidenceVariation).coerceIn(0.5f, 0.99f)
        )
    }

    /**
     * Check if ML model is available (for production use)
     */
    fun isModelLoaded(): Boolean = true // Always true in demo mode

    companion object {
        private const val MODEL_FILENAME = "plant_disease_model.tflite"
        private const val LABELS_FILENAME = "plant_disease_labels.txt"
        private const val INPUT_SIZE = 224
    }
}
