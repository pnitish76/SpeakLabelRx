package com.marwadiuniversity.speaklabelrx1

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityScanPrescriptionBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.MedicineOcrAnalyzer
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ScanPrescriptionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScanPrescriptionBinding
    private var camera: Camera? = null
    private var imageCapture: ImageCapture? = null
    private var isFlashOn = false
    private var isProcessing = false
    private lateinit var cameraExecutor: ExecutorService

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            binding.ivPrescriptionDocument.visibility = View.VISIBLE
            Toast.makeText(this, "Camera permission is required to scan prescriptions live.", Toast.LENGTH_LONG).show()
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            processPrescriptionImage(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanPrescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // 1. Check and request Camera permission
        if (hasCameraPermission()) {
            startCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        // 2. Continuous Sweeping Scanning Laser Animation
        AnimationHelper.startScanningLaser(binding.laserScannerLine, binding.viewfinderContainer)

        // 3. Subtle pulse on Shutter Button
        AnimationHelper.startPulse(binding.btnCapture, targetScale = 1.04f, durationMs = 850L)

        // 4. Back Button
        binding.btnBack.applyBouncyClick {
            finish()
        }

        // 5. Flash Toggle
        binding.btnFlash.applyBouncyClick {
            toggleFlash()
        }

        // 6. Gallery Picker
        binding.btnGallery.applyBouncyClick {
            pickGalleryLauncher.launch("image/*")
        }

        // 7. Shutter / Capture Button
        binding.btnCapture.applyBouncyClick {
            if (!isProcessing) {
                capturePrescriptionPhoto()
            }
        }

        // 8. Tab to switch to Medicine Scanner
        binding.tabMedicine.applyBouncyClick {
            startActivity(Intent(this, ScanMedicineActivity::class.java))
            finish()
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

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(binding.previewView.surfaceProvider)
                }

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                cameraProvider.unbindAll()

                camera = cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )

                binding.ivPrescriptionDocument.visibility = View.GONE
            } catch (exc: Exception) {
                binding.ivPrescriptionDocument.visibility = View.VISIBLE
                Toast.makeText(this, "Unable to start camera: ${exc.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun toggleFlash() {
        val cam = camera
        if (cam != null && cam.cameraInfo.hasFlashUnit()) {
            isFlashOn = !isFlashOn
            cam.cameraControl.enableTorch(isFlashOn)
            binding.btnFlash.setImageResource(if (isFlashOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off)
            AnimationHelper.scalePop(binding.btnFlash)
            Toast.makeText(this, if (isFlashOn) "Flashlight ON" else "Flashlight OFF", Toast.LENGTH_SHORT).show()
        } else {
            isFlashOn = !isFlashOn
            binding.btnFlash.setImageResource(if (isFlashOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off)
            AnimationHelper.scalePop(binding.btnFlash)
            Toast.makeText(this, "Flash unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun capturePrescriptionPhoto() {
        val capture = imageCapture
        if (capture == null) {
            Toast.makeText(this, "Camera not ready. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        isProcessing = true
        AnimationHelper.stopPulse(binding.btnCapture)
        Toast.makeText(this, "Scanning & Analyzing Prescription...", Toast.LENGTH_SHORT).show()

        val photoFile = File(cacheDir, "prescription_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    processPrescriptionImage(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    isProcessing = false
                    Toast.makeText(this@ScanPrescriptionActivity, "Capture failed: ${exception.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun processPrescriptionImage(imageUri: Uri) {
        Toast.makeText(this, "Reading prescription with AI...", Toast.LENGTH_SHORT).show()

        MedicineOcrAnalyzer.analyzePrescriptionImage(this, imageUri) { scanResult ->
            runOnUiThread {
                isProcessing = false

                val intent = Intent(this, PrescriptionResultsActivity::class.java).apply {
                    putExtra("doctor_name", scanResult.doctorName)
                    putExtra("doctor_degree", scanResult.doctorDegree)
                    putExtra("prescription_date", scanResult.date)
                    putExtra("image_uri", imageUri.toString())

                    val meds = scanResult.medicines
                    if (meds.isNotEmpty()) {
                        putExtra("med1_name", meds[0].brand.ifEmpty { meds[0].name })
                        putExtra("med1_instr", meds[0].instructions)
                        putExtra("med1_dur", meds[0].duration)
                    }
                    if (meds.size > 1) {
                        putExtra("med2_name", meds[1].brand.ifEmpty { meds[1].name })
                        putExtra("med2_instr", meds[1].instructions)
                        putExtra("med2_dur", meds[1].duration)
                    }
                    if (meds.size > 2) {
                        putExtra("med3_name", meds[2].brand.ifEmpty { meds[2].name })
                        putExtra("med3_instr", meds[2].instructions)
                        putExtra("med3_dur", meds[2].duration)
                    }
                }
                startActivity(intent)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
