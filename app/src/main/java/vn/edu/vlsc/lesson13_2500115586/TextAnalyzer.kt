package vn.edu.vlsc.lesson13_2500115586

import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class TextAnalyzer(
    private val onResult: (lines: List<String>) -> Unit
) : ImageAnalysis.Analyzer {

    @Volatile
    var isPaused = false

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        if (isPaused) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val rotation = imageProxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                if (!isPaused) {
                    val lines = mutableListOf<String>()
                    for (block in visionText.textBlocks) {
                        for (line in block.lines) {
                            if (line.text.isNotBlank()) {
                                lines.add(line.text.trim())
                            }
                        }
                    }
                    onResult(lines)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Lỗi nhận diện văn bản (OCR)", e)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    fun processBitmap(bitmap: Bitmap) {
        if (isPaused) return
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                if (!isPaused) {
                    val lines = mutableListOf<String>()
                    for (block in visionText.textBlocks) {
                        for (line in block.lines) {
                            if (line.text.isNotBlank()) {
                                lines.add(line.text.trim())
                            }
                        }
                    }
                    onResult(lines)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Lỗi nhận diện văn bản (Bitmap)", e)
            }
    }

    fun close() {
        recognizer.close()
    }

    companion object {
        private const val TAG = "TextAnalyzer"
    }
}
