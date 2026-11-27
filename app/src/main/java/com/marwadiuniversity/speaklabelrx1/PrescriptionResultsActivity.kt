package com.marwadiuniversity.speaklabelrx1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.data.Medicine
import com.marwadiuniversity.speaklabelrx1.data.MedicineDatabase
import com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityPrescriptionResultsBinding
import com.marwadiuniversity.speaklabelrx1.databinding.DialogEditPrescriptionMedBinding
import com.marwadiuniversity.speaklabelrx1.utils.AlarmSchedulerHelper
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class PrescriptionResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrescriptionResultsBinding
    private var isPlayingAudio = false

    private lateinit var med1: Medicine
    private lateinit var med2: Medicine
    private lateinit var med3: Medicine
    private var prescriptionDate: String = "Today"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrescriptionResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val rawDoctorName = intent.getStringExtra("doctor_name").orEmpty()
        val rawDoctorDegree = intent.getStringExtra("doctor_degree").orEmpty()
        val currentDateTime = java.text.SimpleDateFormat("d MMM yyyy, h:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        prescriptionDate = intent.getStringExtra("prescription_date") ?: currentDateTime

        val med1Name = intent.getStringExtra("med1_name") ?: "Paracetamol 500 mg"
        val med1Instr = intent.getStringExtra("med1_instr") ?: "1-0-1 (After food)"
        val med1Dur = intent.getStringExtra("med1_dur") ?: "5 days"

        val med2Name = intent.getStringExtra("med2_name") ?: "Amoxicillin 500 mg"
        val med2Instr = intent.getStringExtra("med2_instr") ?: "1-0-1"
        val med2Dur = intent.getStringExtra("med2_dur") ?: "7 days"

        val med3Name = intent.getStringExtra("med3_name") ?: "Pantoprazole 40 mg"
        val med3Instr = intent.getStringExtra("med3_instr") ?: "1-0-0"
        val med3Dur = intent.getStringExtra("med3_dur") ?: "5 days"

        // Initialize editable doctor name & degree
        if (rawDoctorName.isNotBlank() && !rawDoctorName.contains("Shah", ignoreCase = true) && !rawDoctorName.contains("Physician", ignoreCase = true)) {
            binding.etDoctorName.setText(rawDoctorName)
        } else {
            binding.etDoctorName.setText("")
        }

        if (rawDoctorDegree.isNotBlank() && !rawDoctorDegree.contains("Shah", ignoreCase = true) && !rawDoctorDegree.contains("Specialist", ignoreCase = true)) {
            binding.etDoctorDegree.setText(rawDoctorDegree)
        } else {
            binding.etDoctorDegree.setText("")
        }

        // Tap edit button to focus doctor name input and open keyboard
        binding.btnEditDoctor.applyBouncyClick {
            binding.etDoctorName.requestFocus()
            binding.etDoctorName.setSelection(binding.etDoctorName.text.length)
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showSoftInput(binding.etDoctorName, InputMethodManager.SHOW_IMPLICIT)
        }

        binding.tvDate.text = prescriptionDate

        // Initialize Medicine Objects
        med1 = createPrescriptionMedicine(med1Name, med1Instr, med1Dur, "blue")
        med2 = createPrescriptionMedicine(med2Name, med2Instr, med2Dur, "green")
        med3 = createPrescriptionMedicine(med3Name, med3Instr, med3Dur, "purple")

        updateMedicineCardViews()

        // Automatically save scanned prescription medicines to UserMedicineStore with active reminders & alarms!
        val scannedMeds = listOf(med1, med2, med3)
        UserMedicineStore.addMedicines(this, scannedMeds)
        for (med in scannedMeds) {
            AlarmSchedulerHelper.scheduleMedicineAlarms(this, med)
        }
        Toast.makeText(this, "✓ ${scannedMeds.size} Medicines Scanned & Added! Tap any medicine to edit if incorrect.", Toast.LENGTH_SHORT).show()

        startEntranceAnimations()
        setupActionButtons()
        setupMedicineEditTriggers()
    }

    private fun updateMedicineCardViews() {
        binding.tvMed1Name.text = med1.name
        binding.tvMed1Instructions.text = med1.instructions
        binding.tvMed1Duration.text = med1.duration

        binding.tvMed2Name.text = med2.name
        binding.tvMed2Instructions.text = med2.instructions
        binding.tvMed2Duration.text = med2.duration

        binding.tvMed3Name.text = med3.name
        binding.tvMed3Instructions.text = med3.instructions
        binding.tvMed3Duration.text = med3.duration
    }

    private fun setupMedicineEditTriggers() {
        // Dedicated Edit pencil buttons
        binding.btnEditMed1.applyBouncyClick { showEditMedicineDialog(1) }
        binding.btnEditMed2.applyBouncyClick { showEditMedicineDialog(2) }
        binding.btnEditMed3.applyBouncyClick { showEditMedicineDialog(3) }

        // Double-click to speak, single-click to edit
        setupCardClickAndDoubleClick(binding.cardMed1, { "Prescribed medicine 1: ${med1.name}. Instructions: ${med1.instructions}. Duration: ${med1.duration}." }) {
            showEditMedicineDialog(1)
        }
        setupCardClickAndDoubleClick(binding.cardMed2, { "Prescribed medicine 2: ${med2.name}. Instructions: ${med2.instructions}. Duration: ${med2.duration}." }) {
            showEditMedicineDialog(2)
        }
        setupCardClickAndDoubleClick(binding.cardMed3, { "Prescribed medicine 3: ${med3.name}. Instructions: ${med3.instructions}. Duration: ${med3.duration}." }) {
            showEditMedicineDialog(3)
        }

        // Double click on Doctor header speaks doctor information
        setupCardClickAndDoubleClick(binding.cardDoctorHeader, {
            val doc = binding.etDoctorName.text.toString().trim().ifEmpty { "Doctor" }
            val deg = binding.etDoctorDegree.text.toString().trim()
            "Prescribing doctor: $doc. Qualification: $deg. Date: $prescriptionDate."
        }) {
            // Focus doctor name input for easy editing
            binding.etDoctorName.requestFocus()
        }
    }

    private fun setupCardClickAndDoubleClick(cardView: View, speechProvider: () -> String, onSingleClick: () -> Unit) {
        var lastClickTime = 0L
        cardView.setOnClickListener {
            val now = System.currentTimeMillis()
            if (now - lastClickTime < 450L) {
                lastClickTime = 0L
                val speech = speechProvider()
                AnimationHelper.scalePop(cardView)
                Toast.makeText(this, "🔊 Speaking prescription details...", Toast.LENGTH_SHORT).show()
                TtsManager.speak(this, speech)
            } else {
                lastClickTime = now
                cardView.postDelayed({
                    if (lastClickTime == now) {
                        onSingleClick()
                    }
                }, 460L)
            }
        }
    }

    private fun showEditMedicineDialog(medIndex: Int) {
        val currentMed = when (medIndex) {
            1 -> med1
            2 -> med2
            else -> med3
        }

        val dialogBinding = DialogEditPrescriptionMedBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Setup autocomplete for medicine names
        val suggestions = MedicineDatabase.getAllMedicineNames()
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, suggestions)
        dialogBinding.etEditMedName.setAdapter(adapter)

        // Pre-fill existing scanned data
        dialogBinding.etEditMedName.setText(currentMed.name)
        dialogBinding.etEditMedInstructions.setText(currentMed.instructions)
        dialogBinding.etEditMedDuration.setText(currentMed.duration)

        // Quick schedule chips
        dialogBinding.chipSchedTwice.setOnClickListener {
            dialogBinding.etEditMedInstructions.setText("1-0-1 (After food)")
        }
        dialogBinding.chipSchedThrice.setOnClickListener {
            dialogBinding.etEditMedInstructions.setText("1-1-1 (After food)")
        }
        dialogBinding.chipSchedMorning.setOnClickListener {
            dialogBinding.etEditMedInstructions.setText("1-0-0 (Morning after food)")
        }
        dialogBinding.chipSchedNight.setOnClickListener {
            dialogBinding.etEditMedInstructions.setText("0-0-1 (Night before bed)")
        }

        dialogBinding.btnViewDetailsInDialog.setOnClickListener {
            val nameToInspect = dialogBinding.etEditMedName.text.toString().trim().ifEmpty { currentMed.name }
            openMedicineDetails(nameToInspect)
        }

        dialogBinding.btnCancelEdit.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSaveEdit.setOnClickListener {
            val updatedName = dialogBinding.etEditMedName.text.toString().trim()
            if (updatedName.isBlank()) {
                Toast.makeText(this, "Please enter a medicine name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updatedInstr = dialogBinding.etEditMedInstructions.text.toString().trim().ifEmpty { "1-0-1 (After food)" }
            val updatedDur = dialogBinding.etEditMedDuration.text.toString().trim().ifEmpty { "5 days" }

            val updatedMedicine = createPrescriptionMedicine(
                name = updatedName,
                instructions = updatedInstr,
                duration = updatedDur,
                defaultColor = currentMed.iconColor
            ).copy(id = currentMed.id)

            when (medIndex) {
                1 -> {
                    med1 = updatedMedicine
                    binding.tvMed1Name.text = updatedName
                    binding.tvMed1Instructions.text = updatedInstr
                    binding.tvMed1Duration.text = updatedDur
                }
                2 -> {
                    med2 = updatedMedicine
                    binding.tvMed2Name.text = updatedName
                    binding.tvMed2Instructions.text = updatedInstr
                    binding.tvMed2Duration.text = updatedDur
                }
                3 -> {
                    med3 = updatedMedicine
                    binding.tvMed3Name.text = updatedName
                    binding.tvMed3Instructions.text = updatedInstr
                    binding.tvMed3Duration.text = updatedDur
                }
            }

            // Update in storage
            UserMedicineStore.updateMedicine(this, updatedMedicine)

            // Reschedule system alarm with new dosage / timings
            AlarmSchedulerHelper.scheduleMedicineAlarms(this, updatedMedicine)

            Toast.makeText(this, "✓ Corrected to $updatedName! Alarms & schedule updated.", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun setupActionButtons() {
        // Back Button: Navigates to My Medicines so the user immediately sees all their added medicines
        binding.btnBack.applyBouncyClick {
            navigateToMyMedicines()
        }

        binding.btnShare.applyBouncyClick {
            val currentDocName = binding.etDoctorName.text.toString().trim().ifEmpty { "Doctor" }
            val currentDocDegree = binding.etDoctorDegree.text.toString().trim()
            val docDegreeStr = if (currentDocDegree.isNotBlank()) " ($currentDocDegree)" else ""

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Doctor Prescription - $currentDocName")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Prescription by $currentDocName$docDegreeStr on $prescriptionDate:\n" +
                            "1. ${med1.name} - ${med1.instructions} - ${med1.duration}\n" +
                            "2. ${med2.name} - ${med2.instructions} - ${med2.duration}\n" +
                            "3. ${med3.name} - ${med3.instructions} - ${med3.duration}"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share Prescription via"))
        }

        // Listen to Prescription with Pulse Animation
        binding.btnListenPrescription.applyBouncyClick {
            if (isPlayingAudio) {
                TtsManager.stop()
                AnimationHelper.stopPulse(binding.btnListenPrescription)
                isPlayingAudio = false
            } else {
                isPlayingAudio = true
                AnimationHelper.startPulse(binding.btnListenPrescription, targetScale = 1.04f, durationMs = 700L)
                val currentDocName = binding.etDoctorName.text.toString().trim().ifEmpty { "Doctor" }
                val currentDocDegree = binding.etDoctorDegree.text.toString().trim()

                val speechText = TtsManager.formatPrescriptionSpeech(
                    doctorName = currentDocName,
                    doctorDegree = currentDocDegree,
                    med1Name = med1.name,
                    med1Instr = med1.instructions,
                    med1Dur = med1.duration,
                    med2Name = med2.name,
                    med2Instr = med2.instructions,
                    med2Dur = med2.duration,
                    med3Name = med3.name,
                    med3Instr = med3.instructions,
                    med3Dur = med3.duration
                )
                TtsManager.speak(this, speechText) {
                    runOnUiThread {
                        AnimationHelper.stopPulse(binding.btnListenPrescription)
                        isPlayingAudio = false
                    }
                }
            }
        }

        // View in My Medicines: Navigates directly to My Medicines tab
        binding.btnSaveMedicines.applyBouncyClick {
            AnimationHelper.scalePop(binding.btnSaveMedicines)
            navigateToMyMedicines()
        }

        // View Reminders & Alerts
        binding.btnSetReminders.applyBouncyClick {
            AnimationHelper.scalePop(binding.btnSetReminders)
            val intent = Intent(this, ReminderNotificationActivity::class.java).apply {
                putExtra("med_name", med1.name)
                putExtra("dose", "${med1.dose} • ${med1.instructions}")
            }
            startActivity(intent)
        }
    }

    private fun navigateToMyMedicines() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("select_tab", R.id.nav_medicines)
        }
        startActivity(intent)
        finish()
    }

    private fun createPrescriptionMedicine(name: String, instructions: String, duration: String, defaultColor: String): Medicine {
        val analysis = MedicineDatabase.analyzeMedicineText(name)
        val baseMed = analysis.medicine

        val (times, frequency) = when {
            instructions.contains("1-1-1") || instructions.contains("thrice", ignoreCase = true) || instructions.contains("three times", ignoreCase = true) ->
                listOf("08:00 AM", "02:00 PM", "08:00 PM") to "Three times daily"
            instructions.contains("1-0-1") || instructions.contains("twice", ignoreCase = true) ->
                listOf("08:00 AM", "08:00 PM") to "Twice daily"
            instructions.contains("1-0-0") || instructions.contains("morning", ignoreCase = true) ->
                listOf("08:00 AM") to "Once daily (Morning)"
            instructions.contains("0-0-1") || instructions.contains("night", ignoreCase = true) || instructions.contains("bedtime", ignoreCase = true) ->
                listOf("08:00 PM") to "Once daily (Night)"
            else ->
                listOf("08:00 AM", "08:00 PM") to "Twice daily"
        }

        val displayName = if (baseMed.brand.isNotBlank() && !baseMed.name.contains(baseMed.brand, ignoreCase = true)) {
            "${baseMed.brand} (${baseMed.name})"
        } else {
            baseMed.name.ifEmpty { name }
        }

        return baseMed.copy(
            id = "rx_${System.currentTimeMillis()}_${(100..999).random()}",
            name = displayName,
            brand = baseMed.brand.ifEmpty { name },
            dose = baseMed.dose.ifEmpty { "1 tablet" },
            instructions = instructions,
            duration = duration,
            frequency = frequency,
            reminderTimes = times,
            isActive = true,
            isCompleted = false,
            iconColor = defaultColor
        )
    }

    private fun openMedicineDetails(name: String) {
        val analysis = MedicineDatabase.analyzeMedicineText(name)
        val med = analysis.medicine
        val intent = Intent(this, MedicineDetailsActivity::class.java).apply {
            putExtra("med_name", med.name)
            putExtra("brand", med.brand)
            putExtra("dose", med.dose)
            putExtra("form", med.form)
            putExtra("manufacturer", med.manufacturer)
            putExtra("batch_no", med.batchNo)
            putExtra("expiry_date", med.expiryDate)
            putExtra("uses", med.uses)
            putExtra("general_dose", med.generalDose)
        }
        startActivity(intent)
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            binding.cardDoctorHeader,
            binding.cardMed1,
            binding.cardMed2,
            binding.cardMed3,
            binding.btnListenPrescription,
            binding.btnSaveMedicines,
            binding.btnSetReminders
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 100L,
            stepDelay = 65L,
            translationDistanceDp = 20f
        )
    }

    override fun onPause() {
        super.onPause()
        if (isPlayingAudio) {
            TtsManager.stop()
            AnimationHelper.stopPulse(binding.btnListenPrescription)
            isPlayingAudio = false
        }
    }
}
