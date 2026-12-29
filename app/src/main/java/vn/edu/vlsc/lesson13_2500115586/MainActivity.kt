package vn.edu.vlsc.lesson13_2500115586

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.mlkit.vision.objects.DetectedObject
import vn.edu.vlsc.lesson13_2500115586.databinding.ActivityMainBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private enum class Mode { OCR, OBJECT_DETECTION }

    private lateinit var binding: ActivityMainBinding
    private var cameraProvider: ProcessCameraProvider? = null
    private var currentMode = Mode.OCR
    private var isPaused = false

    private var isVirtualCameraEnabled = false
    private var sampleIndex = 0

    private val textAdapter = TextResultAdapter()
    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private val textAnalyzer = TextAnalyzer { lines ->
        runOnUiThread {
            if (!isPaused && currentMode == Mode.OCR) {
                textAdapter.submitList(lines)
                if (lines.isEmpty()) {
                    showStatus(getString(R.string.status_no_text))
                } else {
                    val baseStatus = getString(R.string.status_detected_lines, lines.size)
                    if (isVirtualCameraEnabled) {
                        showStatus("$baseStatus (${getString(R.string.status_virtual_camera, sampleIndex + 1)})")
                    } else {
                        showStatus(baseStatus)
                    }
                }
            }
        }
    }

    private val objectAnalyzer = ObjectAnalyzer { objects, imageWidth, imageHeight ->
        runOnUiThread {
            if (!isPaused && currentMode == Mode.OBJECT_DETECTION) {
                renderDetections(objects, imageWidth, imageHeight)
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            showStatus(getString(R.string.status_permission_denied))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.previewView.scaleType = PreviewView.ScaleType.FILL_CENTER

        // Setup RecyclerView for OCR Text Scanner
        binding.rvTextResults.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = textAdapter
        }

        // Button Listeners
        binding.btnPauseResume.setOnClickListener {
            togglePauseResume()
        }

        binding.btnCopy.setOnClickListener {
            copyToClipboard()
        }

        binding.btnSwitchMode.setOnClickListener {
            switchMode()
        }

        binding.btnVirtualCamera.setOnClickListener {
            toggleVirtualCamera()
        }

        binding.btnNextSample.setOnClickListener {
            sampleIndex++
            runVirtualCameraFrame()
        }

        updateUIForMode()

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                cameraProvider = future.get()
                if (!isVirtualCameraEnabled) {
                    bindUseCases()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Không lấy được ProcessCameraProvider", e)
                showStatus(getString(R.string.status_camera_error))
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun bindUseCases() {
        val provider = cameraProvider ?: return
        if (isVirtualCameraEnabled) return

        val preview = Preview.Builder().build().also {
            it.surfaceProvider = binding.previewView.surfaceProvider
        }

        val analyzer: ImageAnalysis.Analyzer = when (currentMode) {
            Mode.OCR -> textAnalyzer
            Mode.OBJECT_DETECTION -> objectAnalyzer
        }

        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { it.setAnalyzer(analysisExecutor, analyzer) }

        try {
            provider.unbindAll()
            provider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analysis
            )
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi bindUseCases camera", e)
            showStatus(getString(R.string.status_camera_error))
        }
    }

    private fun switchMode() {
        currentMode = if (currentMode == Mode.OCR) {
            Mode.OBJECT_DETECTION
        } else {
            Mode.OCR
        }
        updateUIForMode()
        if (isVirtualCameraEnabled) {
            runVirtualCameraFrame()
        } else {
            bindUseCases()
        }
    }

    private fun toggleVirtualCamera() {
        isVirtualCameraEnabled = !isVirtualCameraEnabled
        if (isVirtualCameraEnabled) {
            binding.ivVirtualCamera.visibility = View.VISIBLE
            binding.btnNextSample.visibility = View.VISIBLE
            binding.btnVirtualCamera.setText(R.string.btn_virtual_camera_on)
            cameraProvider?.unbindAll()
            runVirtualCameraFrame()
        } else {
            binding.ivVirtualCamera.visibility = View.GONE
            binding.btnNextSample.visibility = View.GONE
            binding.btnVirtualCamera.setText(R.string.btn_virtual_camera_off)
            bindUseCases()
        }
    }

    private fun runVirtualCameraFrame() {
        if (!isVirtualCameraEnabled) return
        val sampleBitmap = VirtualCameraHelper.createOcrSampleBitmap(sampleIndex)
        binding.ivVirtualCamera.setImageBitmap(sampleBitmap)

        if (currentMode == Mode.OCR) {
            textAnalyzer.processBitmap(sampleBitmap)
        } else {
            objectAnalyzer.processBitmap(sampleBitmap)
        }
    }

    private fun updateUIForMode() {
        if (currentMode == Mode.OCR) {
            binding.tvModeTitle.setText(R.string.mode_ocr)
            binding.rvTextResults.visibility = View.VISIBLE
            binding.btnCopy.visibility = View.VISIBLE
            binding.overlayView.visibility = View.GONE
            showStatus(getString(if (isPaused) R.string.status_paused else R.string.status_starting))
        } else {
            binding.tvModeTitle.setText(R.string.mode_object)
            binding.rvTextResults.visibility = View.GONE
            binding.btnCopy.visibility = View.GONE
            binding.overlayView.visibility = View.VISIBLE
            showStatus(getString(if (isPaused) R.string.status_paused else R.string.status_no_objects))
        }
    }

    private fun togglePauseResume() {
        isPaused = !isPaused
        textAnalyzer.isPaused = isPaused
        objectAnalyzer.isPaused = isPaused

        if (isPaused) {
            binding.btnPauseResume.setText(R.string.btn_resume)
            binding.btnPauseResume.setIconResource(android.R.drawable.ic_media_play)
            showStatus(getString(R.string.status_paused))
        } else {
            binding.btnPauseResume.setText(R.string.btn_pause)
            binding.btnPauseResume.setIconResource(android.R.drawable.ic_media_pause)
            updateUIForMode()
            if (isVirtualCameraEnabled) {
                runVirtualCameraFrame()
            }
        }
    }

    private fun copyToClipboard() {
        val currentLines = textAdapter.currentList
        if (currentLines.isEmpty()) {
            Toast.makeText(this, R.string.toast_copy_empty, Toast.LENGTH_SHORT).show()
            return
        }

        val fullText = currentLines.joinToString("\n")
        val clipboard = getSystemService(ClipboardManager::class.java)
        val clip = ClipData.newPlainText("VLSC OCR Text", fullText)
        clipboard?.setPrimaryClip(clip)

        Toast.makeText(this, R.string.toast_copied, Toast.LENGTH_SHORT).show()
    }

    private fun renderDetections(objects: List<DetectedObject>, imageWidth: Int, imageHeight: Int) {
        binding.overlayView.update(objects, imageWidth, imageHeight)
        val baseCountText = if (objects.isEmpty()) {
            getString(R.string.status_no_objects)
        } else {
            getString(R.string.status_detected_count, objects.size)
        }

        if (isVirtualCameraEnabled) {
            showStatus("$baseCountText (${getString(R.string.status_virtual_camera, sampleIndex + 1)})")
        } else {
            showStatus(baseCountText)
        }
    }

    private fun showStatus(text: String) {
        binding.tvStatus.text = text
    }

    override fun onDestroy() {
        cameraProvider?.unbindAll()
        textAnalyzer.close()
        objectAnalyzer.close()
        analysisExecutor.shutdown()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
