package com.marwadiuniversity.speaklabelrx1

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.marwadiuniversity.speaklabelrx1.data.Medicine
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityScanMedicineBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.MedicineOcrAnalyzer
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class ScanMedicineActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScanMedicineBinding
    private var camera: Camera? = null
    private var imageCapture: ImageCapture? = null
    private var isTorchOn = false
    private var isProcessing = false
    private var isAutoScanMode = true
    private var lastFrameTimestamp = 0L
    private lateinit var cameraExecutor: ExecutorService

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            binding.ivMedicineViewfinder.visibility = View.VISIBLE
            Toast.makeText(this, "Camera permission is required to scan medicine live.", Toast.LENGTH_LONG).show()
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            processMedicineImage(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanMedicineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // 1. Check and request Camera permission
        if (hasCameraPermission()) {
            startCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        // 2. Start laser sweeping animation
        AnimationHelper.startScanningLaser(binding.laserScannerLine, binding.viewfinderContainer)

        // 3. Pulse shutter button
        AnimationHelper.startPulse(binding.btnCapture, targetScale = 1.04f, durationMs = 850L)

        // 4. Back button
        binding.btnBack.applyBouncyClick {
            finish()
        }

        // 5. Flash / Torch toggles
        binding.btnFlash.applyBouncyClick {
            toggleTorch()
        }
        binding.btnTorch.applyBouncyClick {
            toggleTorch()
        }

        // 6. Gallery picker
        binding.btnGallery.applyBouncyClick {
            pickGalleryLauncher.launch("image/*")
        }

        // 7. Shutter / Capture button (Manual or instant scan)
        binding.btnCapture.applyBouncyClick {
            if (!isProcessing) {
                captureMedicinePhoto()
            }
        }

        // 8. Auto-Scan vs Manual Mode tabs
        setupModeTabs()

        // 9. Tap to focus on preview
        setupTapToFocus()
    }

    private fun setupModeTabs() {
        // Default to Auto Scan mode
        updateTabStyles(isAutoScan = true)

        binding.tabAutoScan.applyBouncyClick {
            if (!isAutoScanMode) {
                isAutoScanMode = true
                updateTabStyles(isAutoScan = true)
                AnimationHelper.scalePop(binding.tabAutoScan)
                binding.tvInstruction.text = "Hold medicine in front of camera\nAuto-scanning is active"
                Toast.makeText(this, "Auto-Scan active: Point camera at any medicine label", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tabManual.applyBouncyClick {
            if (isAutoScanMode) {
                isAutoScanMode = false
                updateTabStyles(isAutoScan = false)
                AnimationHelper.scalePop(binding.tabManual)
                binding.tvInstruction.text = "Align medicine inside frame\nTap capture button to scan"
                Toast.makeText(this, "Manual mode: Tap shutter button to inspect", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateTabStyles(isAutoScan: Boolean) {
        if (isAutoScan) {
            binding.tabAutoScan.setBackgroundResource(R.drawable.bg_scan_mode_prescription_active)
            binding.tabAutoScan.setTextColor(Color.parseColor("#0F172A"))
            binding.tabManual.setBackgroundResource(R.drawable.bg_scan_mode_inactive)
            binding.tabManual.setTextColor(Color.parseColor("#E2E8F0"))
        } else {
            binding.tabManual.setBackgroundResource(R.drawable.bg_scan_mode_prescription_active)
            binding.tabManual.setTextColor(Color.parseColor("#0F172A"))
            binding.tabAutoScan.setBackgroundResource(R.drawable.bg_scan_mode_inactive)
            binding.tabAutoScan.setTextColor(Color.parseColor("#E2E8F0"))
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupTapToFocus() {
        binding.previewView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                try {
                    val factory = binding.previewView.meteringPointFactory
                    val point = factory.createPoint(event.x, event.y)
                    val action = FocusMeteringAction.Builder(
                        point,
                        FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                    ).setAutoCancelDuration(3, TimeUnit.SECONDS).build()
                    camera?.cameraControl?.startFocusAndMetering(action)
                } catch (_: Exception) {}
                true
            } else {
                false
            }
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

                // 1. Camera Preview
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(binding.previewView.surfaceProvider)
                }

                // 2. High-quality ImageCapture for manual photography
                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()

                // 3. Real-Time Frame Analyzer for Auto-Scan
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                            if (!isAutoScanMode || isProcessing) {
                                imageProxy.close()
                                return@setAnalyzer
                            }

                            val now = System.currentTimeMillis()
                            if (now - lastFrameTimestamp < 400L) {
                                imageProxy.close()
                                return@setAnalyzer
                            }
                            lastFrameTimestamp = now

                            MedicineOcrAnalyzer.analyzeFrame(imageProxy) { result, frameBitmap ->
                                if (isAutoScanMode && !isProcessing && result.isRecognized && result.confidenceScore >= 6) {
                                    isProcessing = true
                                    runOnUiThread {
                                        handleAutoScanSuccess(result.medicine, frameBitmap)
                                    }
                                }
                            }
                        }
                    }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                cameraProvider.unbindAll()

                camera = cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture,
                    imageAnalysis
                )

                binding.ivMedicineViewfinder.visibility = View.GONE

                // Trigger initial center autofocus for sharp packaging macro focus
                binding.previewView.post {
                    try {
                        val factory = binding.previewView.meteringPointFactory
                        val centerPoint = factory.createPoint(
                            binding.previewView.width / 2f,
                            binding.previewView.height / 2f
                        )
                        val focusAction = FocusMeteringAction.Builder(
                            centerPoint,
                            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                        ).build()
                        camera?.cameraControl?.startFocusAndMetering(focusAction)
                    } catch (_: Exception) {}
                }

            } catch (exc: Exception) {
                binding.ivMedicineViewfinder.visibility = View.VISIBLE
                Toast.makeText(this, "Unable to start camera: ${exc.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun handleAutoScanSuccess(medicine: Medicine, frameBitmap: Bitmap?) {
        // Haptic feedback
        triggerHapticFeedback()

        val displayName = medicine.brand.ifEmpty { medicine.name }
        Toast.makeText(this, "Identified: $displayName", Toast.LENGTH_SHORT).show()

        // Save frame bitmap to cache file for display in details view
        val savedUri = saveBitmapToCache(frameBitmap)

        openMedicineDetails(medicine, savedUri)
    }

    private fun triggerHapticFeedback() {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(80)
            }
        } catch (_: Exception) {}
    }

    private fun saveBitmapToCache(bitmap: Bitmap?): Uri? {
        if (bitmap == null) return null
        return try {
            val cacheFile = File(cacheDir, "autoscan_${System.currentTimeMillis()}.jpg")
            FileOutputStream(cacheFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            Uri.fromFile(cacheFile)
        } catch (_: Exception) {
            null
        }
    }

    private fun toggleTorch() {
        val cam = camera
        if (cam != null && cam.cameraInfo.hasFlashUnit()) {
            isTorchOn = !isTorchOn
            cam.cameraControl.enableTorch(isTorchOn)
            binding.btnFlash.setImageResource(if (isTorchOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off)
            AnimationHelper.scalePop(binding.btnTorch)
            Toast.makeText(this, if (isTorchOn) "Torch ON" else "Torch OFF", Toast.LENGTH_SHORT).show()
        } else {
            isTorchOn = !isTorchOn
            binding.btnFlash.setImageResource(if (isTorchOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off)
            AnimationHelper.scalePop(binding.btnTorch)
            Toast.makeText(this, "Torch unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun captureMedicinePhoto() {
        val capture = imageCapture
        if (capture == null) {
            Toast.makeText(this, "Camera initializing. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        isProcessing = true
        AnimationHelper.stopPulse(binding.btnCapture)
        Toast.makeText(this, "Scanning & Analyzing Medicine...", Toast.LENGTH_SHORT).show()

        val photoFile = File(cacheDir, "medicine_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    processMedicineImage(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    isProcessing = false
                    AnimationHelper.startPulse(binding.btnCapture, targetScale = 1.04f, durationMs = 850L)
                    Toast.makeText(this@ScanMedicineActivity, "Capture failed: ${exception.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun processMedicineImage(imageUri: Uri) {
        Toast.makeText(this, "Reading medicine label with AI...", Toast.LENGTH_SHORT).show()

        MedicineOcrAnalyzer.analyzeMedicineImage(this, imageUri) { result ->
            runOnUiThread {
                isProcessing = false
                val med = result.medicine
                val displayName = med.brand.ifEmpty { med.name }
                Toast.makeText(this, "Identified: $displayName", Toast.LENGTH_SHORT).show()
                openMedicineDetails(med, imageUri)
            }
        }
    }

    private fun openMedicineDetails(med: Medicine, imageUri: Uri?) {
        val intent = Intent(this, MedicineDetailsActivity::class.java).apply {
            putExtra("med_name", med.name)
            putExtra("brand", med.brand)
            putExtra("dose", med.dose)
            putExtra("form", med.form)
            putExtra("manufacturer", med.manufacturer)
            putExtra("batchNo", med.batchNo)
            putExtra("batch_no", med.batchNo)
            putExtra("expiryDate", med.expiryDate)
            putExtra("expiry_date", med.expiryDate)
            putExtra("uses", med.uses)
            putExtra("general_dose", med.generalDose)
            putExtra("instructions", med.instructions)
            if (imageUri != null) {
                putExtra("image_uri", imageUri.toString())
            }
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Reset processing lock so user can scan another medicine immediately upon return
        isProcessing = false
        AnimationHelper.startScanningLaser(binding.laserScannerLine, binding.viewfinderContainer)
        AnimationHelper.startPulse(binding.btnCapture, targetScale = 1.04f, durationMs = 850L)
    }

    override fun onPause() {
        super.onPause()
        AnimationHelper.stopPulse(binding.btnCapture)
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
