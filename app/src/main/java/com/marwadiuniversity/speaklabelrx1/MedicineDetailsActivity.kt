package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityMedicineDetailsBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class MedicineDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicineDetailsBinding
    private var isPlayingAudio = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicineDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Read dynamic intent extras
        val medName = intent.getStringExtra("med_name") ?: "Medicine Details"
        val brand = intent.getStringExtra("brand") ?: ""
        val dose = intent.getStringExtra("dose") ?: "As prescribed"
        val form = intent.getStringExtra("form") ?: "Oral"
        val manufacturer = intent.getStringExtra("manufacturer") ?: "Prescribed Formulation"
        val batchNo = intent.getStringExtra("batch_no") ?: "--"
        val expiryDate = intent.getStringExtra("expiry_date") ?: "--"
        val uses = intent.getStringExtra("uses") ?: "Consult physician or pharmacist for therapeutic indications."
        val generalDose = intent.getStringExtra("general_dose") ?: "Follow the dosage instructions provided by your healthcare professional."

        // Bind dynamic values to views
        val title = if (brand.isNotBlank() && brand != medName) "$medName ($brand)" else medName
        binding.tvMedicineName.text = title
        binding.chipDose.text = dose
        binding.chipForm.text = form
        binding.tvManufacturer.text = manufacturer
        binding.tvBatchNo.text = batchNo
        binding.tvExpiryDate.text = expiryDate
        binding.tvUses.text = uses

        val doseText = android.text.SpannableStringBuilder(generalDose)
        val colonIdx = generalDose.indexOf(":")
        if (colonIdx > 0) {
            doseText.setSpan(
                android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                0,
                colonIdx + 1,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            doseText.setSpan(
                android.text.style.ForegroundColorSpan(android.graphics.Color.parseColor("#0C2340")),
                0,
                colonIdx + 1,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        binding.tvGeneralDose.text = doseText

        // Display captured or picked image if available
        val imageUriString = intent.getStringExtra("image_uri")
        if (!imageUriString.isNullOrEmpty()) {
            try {
                binding.ivMedicineBox.setImageURI(android.net.Uri.parse(imageUriString))
            } catch (_: Exception) {
                // Keep default illustration
            }
        }

        startEntranceAnimations()

        binding.btnBack.applyBouncyClick {
            finish()
        }

        binding.btnShare.applyBouncyClick {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title\nDose: $dose\nManufacturer: $manufacturer\nExpiry: $expiryDate\nUses: $uses\nDirections: $generalDose")
            }
            startActivity(Intent.createChooser(shareIntent, "Share Medicine Details"))
        }

        val spokenText = TtsManager.formatMedicineSpeech(
            title = title,
            dose = dose,
            form = form,
            manufacturer = manufacturer,
            expiryDate = expiryDate,
            uses = uses,
            generalDose = generalDose
        )

        // Double-click on Medicine Name or Image Card to read aloud
        attachDoubleClickToSpeak(binding.tvMedicineName, spokenText)
        attachDoubleClickToSpeak(binding.cardMedicineImage, spokenText)

        // Read Aloud using TTS with Audio Pulse
        binding.btnReadAloud.applyBouncyClick {
            if (isPlayingAudio) {
                TtsManager.stop()
                AnimationHelper.stopPulse(binding.btnReadAloud)
                isPlayingAudio = false
            } else {
                isPlayingAudio = true
                AnimationHelper.startPulse(binding.btnReadAloud, targetScale = 1.04f, durationMs = 700L)
                TtsManager.speak(this, spokenText) {
                    runOnUiThread {
                        AnimationHelper.stopPulse(binding.btnReadAloud)
                        isPlayingAudio = false
                    }
                }
            }
        }

        // Add to My Medicines -> Saves and Opens Add Reminder
        binding.btnAddMedicines.applyBouncyClick {
            val med = com.marwadiuniversity.speaklabelrx1.data.Medicine(
                id = System.currentTimeMillis().toString(),
                name = medName,
                brand = brand,
                dose = dose,
                frequency = "As prescribed",
                duration = "As prescribed",
                instructions = generalDose,
                manufacturer = manufacturer,
                batchNo = batchNo,
                expiryDate = expiryDate,
                form = form,
                uses = uses,
                generalDose = generalDose,
                isActive = true
            )
            com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore.addMedicine(this, med)

            val intent = Intent(this, AddReminderActivity::class.java).apply {
                putExtra("med_name", title)
                putExtra("brand", brand)
                putExtra("dose", dose)
            }
            startActivity(intent)
        }

        // Tapping Dose Section opens AI Explanation
        binding.layoutDoseSection.applyBouncyClick {
            val intent = Intent(this, AiExplanationActivity::class.java).apply {
                putExtra("med_name", title)
            }
            startActivity(intent)
        }
    }

    private fun startEntranceAnimations() {
        // Photo Card Zoom & Fade In
        binding.cardMedicineImage.alpha = 0f
        binding.cardMedicineImage.scaleX = 0.94f
        binding.cardMedicineImage.scaleY = 0.94f
        binding.cardMedicineImage.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(400)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Staggered Cascade for Title, Chips, Details, Dose and Action Buttons
        val views = listOf(
            binding.tvMedicineName,
            binding.chipDose,
            binding.gridDetails,
            binding.layoutDoseSection,
            binding.btnReadAloud,
            binding.btnAddMedicines
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 150L,
            stepDelay = 70L,
            translationDistanceDp = 22f
        )
    }

    private fun attachDoubleClickToSpeak(view: View, speech: String) {
        var lastClickTime = 0L
        view.setOnClickListener {
            val now = System.currentTimeMillis()
            if (now - lastClickTime < 450L) {
                lastClickTime = 0L
                AnimationHelper.scalePop(view)
                if (isPlayingAudio) {
                    TtsManager.stop()
                    isPlayingAudio = false
                    Toast.makeText(this, "Audio paused", Toast.LENGTH_SHORT).show()
                } else {
                    isPlayingAudio = true
                    Toast.makeText(this, "🔊 Speaking medicine details...", Toast.LENGTH_SHORT).show()
                    TtsManager.speak(this, speech) {
                        runOnUiThread { isPlayingAudio = false }
                    }
                }
            } else {
                lastClickTime = now
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (isPlayingAudio) {
            TtsManager.stop()
            AnimationHelper.stopPulse(binding.btnReadAloud)
            isPlayingAudio = false
        }
    }
}
