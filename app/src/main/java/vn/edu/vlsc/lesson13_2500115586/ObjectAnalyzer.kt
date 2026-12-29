package vn.edu.vlsc.lesson13_2500115586

import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.DetectedObject
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions

class ObjectAnalyzer(
    private val onResult: (objects: List<DetectedObject>, imageWidth: Int, imageHeight: Int) -> Unit
) : ImageAnalysis.Analyzer {

    @Volatile
    var isPaused = false

    private val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableMultipleObjects()
        .enableClassification()
        .build()

    private val detector = ObjectDetection.getClient(options)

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
        val isRotated = rotation == 90 || rotation == 270

        val uprightWidth = if (isRotated) imageProxy.height else imageProxy.width
        val uprightHeight = if (isRotated) imageProxy.width else imageProxy.height

        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)

        detector.process(inputImage)
            .addOnSuccessListener { objects ->
                if (!isPaused) {
                    onResult(objects, uprightWidth, uprightHeight)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Nhận diện vật thể thất bại", e)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    fun processBitmap(bitmap: Bitmap) {
        if (isPaused) return
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        detector.process(inputImage)
            .addOnSuccessListener { objects ->
                if (!isPaused) {
                    onResult(objects, bitmap.width, bitmap.height)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Nhận diện vật thể (Bitmap) thất bại", e)
            }
    }

    fun close() {
        detector.close()
    }

    companion object {
        private const val TAG = "ObjectAnalyzer"
    }
}
