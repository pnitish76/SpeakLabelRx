package com.marwadiuniversity.speaklabelrx1

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.marwadiuniversity.speaklabelrx1.data.Medicine
import com.marwadiuniversity.speaklabelrx1.data.MedicineDatabase
import com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityAddReminderBinding
import com.marwadiuniversity.speaklabelrx1.databinding.ItemManualTimeSlotBinding
import com.marwadiuniversity.speaklabelrx1.utils.AlarmSchedulerHelper
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddReminderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddReminderBinding

    data class ManualDoseSlot(
        var label: String,
        var timeString: String = "",
        val isRemovable: Boolean = false
    )

    private val manualDoseSlots = mutableListOf<ManualDoseSlot>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddReminderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val passedMedName = intent.getStringExtra("med_name")
        val brand = intent.getStringExtra("brand") ?: ""

        setupMedicineNameInput(passedMedName, brand)

        // Initialize Start & End dates dynamically based on current device date
        val dateDisplayFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        val startCal = Calendar.getInstance()
        binding.tvStartDate.text = dateDisplayFormat.format(startCal.time)

        val endCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 5) }
        binding.tvEndDate.text = dateDisplayFormat.format(endCal.time)

        startEntranceAnimations()

        binding.btnBack.applyBouncyClick {
            finish()
        }

        // Dose Spinner (White dropdown styling)
        val popupContext = androidx.appcompat.view.ContextThemeWrapper(this, R.style.ThemeOverlay_SpeakLabel_LightPopup)
        val doseOptions = arrayOf("1 tablet (After food)", "1 tablet (Before food)", "2 tablets", "1/2 tablet", "1 capsule", "5 ml syrup")
        val doseAdapter = ArrayAdapter(popupContext, R.layout.item_reminder_spinner, doseOptions).apply {
            setDropDownViewResource(R.layout.item_reminder_spinner_dropdown)
        }
        binding.spinnerDose.adapter = doseAdapter

        // Frequency Spinner: Controls dynamic manual time slots
        val freqOptions = arrayOf(
            "Once daily (1 dose)",
            "Twice daily (2 doses)",
            "Three times daily (3 doses)",
            "Every 6 hours (4 doses)",
            "Every 4 hours (6 doses)",
            "As needed (Custom)"
        )
        val freqAdapter = ArrayAdapter(popupContext, R.layout.item_reminder_spinner, freqOptions).apply {
            setDropDownViewResource(R.layout.item_reminder_spinner_dropdown)
        }
        binding.spinnerFrequency.adapter = freqAdapter

        binding.spinnerFrequency.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedFreq = freqOptions[position]
                updateSlotsForFrequency(selectedFreq)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Default initial slots for "Once daily"
        updateSlotsForFrequency(freqOptions[0])

        // Date Pickers
        binding.cardStartDate.applyBouncyClick {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                binding.tvStartDate.text = dateDisplayFormat.format(picked.time)
                AnimationHelper.scalePop(binding.tvStartDate)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.cardEndDate.applyBouncyClick {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                binding.tvEndDate.text = dateDisplayFormat.format(picked.time)
                AnimationHelper.scalePop(binding.tvEndDate)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH) + 5).show()
        }

        // + Add Extra Reminder Time
        binding.btnAddTime.applyBouncyClick {
            AnimationHelper.scalePop(binding.btnAddTime)
            val newSlot = ManualDoseSlot(
                label = "Extra Dose ${manualDoseSlots.size + 1}",
                timeString = "",
                isRemovable = true
            )
            manualDoseSlots.add(newSlot)
            renderManualTimeSlots()
            promptTimePickerForSlot(newSlot)
        }

        // Test Alarm Button
        binding.btnTestAlarmNow.applyBouncyClick {
            checkAndRequestNotificationPermission()
            val currentName = binding.etMedicineName.text.toString().trim().ifEmpty { "My Medication" }
            val selectedDose = binding.spinnerDose.selectedItem?.toString() ?: "1 tablet (After food)"
            AlarmSchedulerHelper.scheduleTestAlarm(this, currentName, selectedDose, 5)
            Toast.makeText(this, "🔔 Test Alarm scheduled! Continuous tone will ring in 5 seconds.", Toast.LENGTH_LONG).show()
            AnimationHelper.shake(binding.btnTestAlarmNow)
        }

        // Save Reminder Button
        binding.btnSaveReminder.applyBouncyClick {
            val finalMedName = binding.etMedicineName.text.toString().trim()
            if (finalMedName.isBlank()) {
                Toast.makeText(this, "Please enter a medicine name", Toast.LENGTH_SHORT).show()
                binding.etMedicineName.requestFocus()
                AnimationHelper.shake(binding.cardMedicineNameInput)
                return@applyBouncyClick
            }

            // Verify that user has manually set times for each required slot
            val unsetSlot = manualDoseSlots.firstOrNull { it.timeString.isBlank() || it.timeString == "Tap to set time" }
            if (unsetSlot != null) {
                Toast.makeText(this, "Please tap to set time for ${unsetSlot.label}", Toast.LENGTH_LONG).show()
                promptTimePickerForSlot(unsetSlot)
                return@applyBouncyClick
            }

            val validTimes = manualDoseSlots.map { it.timeString.trim() }.filter { it.isNotBlank() }

            checkAndRequestNotificationPermission()

            val selectedDose = binding.spinnerDose.selectedItem?.toString() ?: "1 tablet (After food)"
            val selectedFreq = binding.spinnerFrequency.selectedItem?.toString() ?: "Once daily"
            val startDate = binding.tvStartDate.text.toString()
            val endDate = binding.tvEndDate.text.toString()

            val medicine = Medicine(
                id = System.currentTimeMillis().toString(),
                name = finalMedName,
                brand = brand.ifEmpty { finalMedName },
                dose = selectedDose,
                frequency = selectedFreq,
                duration = "$startDate – $endDate",
                instructions = selectedDose,
                isActive = true,
                reminderTimes = validTimes
            )

            // Save in user store
            UserMedicineStore.addMedicine(this, medicine)

            // Schedule actual system alarms with AlarmManager
            AlarmSchedulerHelper.scheduleMedicineAlarms(this, medicine)

            val timeListSummary = validTimes.joinToString(", ")
            Toast.makeText(this, "✓ Saved $finalMedName! Reminders set for $timeListSummary", Toast.LENGTH_LONG).show()

            binding.root.postDelayed({
                finish()
            }, 300)
        }
    }

    private fun updateSlotsForFrequency(frequency: String) {
        // Save any already-entered times to preserve them when user changes frequency
        val existingTimes = manualDoseSlots.map { it.timeString }.filter { it.isNotBlank() }
        manualDoseSlots.clear()

        when {
            frequency.contains("Once", ignoreCase = true) -> {
                manualDoseSlots.add(ManualDoseSlot("Dose 1 (Daily)", existingTimes.getOrNull(0) ?: ""))
            }
            frequency.contains("Twice", ignoreCase = true) -> {
                manualDoseSlots.add(ManualDoseSlot("Dose 1 (Morning)", existingTimes.getOrNull(0) ?: ""))
                manualDoseSlots.add(ManualDoseSlot("Dose 2 (Night)", existingTimes.getOrNull(1) ?: ""))
            }
            frequency.contains("Three", ignoreCase = true) -> {
                manualDoseSlots.add(ManualDoseSlot("Dose 1 (Morning)", existingTimes.getOrNull(0) ?: ""))
                manualDoseSlots.add(ManualDoseSlot("Dose 2 (Afternoon)", existingTimes.getOrNull(1) ?: ""))
                manualDoseSlots.add(ManualDoseSlot("Dose 3 (Night)", existingTimes.getOrNull(2) ?: ""))
            }
            frequency.contains("6 hours", ignoreCase = true) -> {
                manualDoseSlots.add(ManualDoseSlot("Dose 1", existingTimes.getOrNull(0) ?: ""))
                manualDoseSlots.add(ManualDoseSlot("Dose 2", existingTimes.getOrNull(1) ?: ""))
                manualDoseSlots.add(ManualDoseSlot("Dose 3", existingTimes.getOrNull(2) ?: ""))
                manualDoseSlots.add(ManualDoseSlot("Dose 4", existingTimes.getOrNull(3) ?: ""))
            }
            frequency.contains("4 hours", ignoreCase = true) -> {
                for (i in 1..6) {
                    manualDoseSlots.add(ManualDoseSlot("Dose $i", existingTimes.getOrNull(i - 1) ?: ""))
                }
            }
            else -> {
                manualDoseSlots.add(ManualDoseSlot("Dose 1 (As needed)", existingTimes.getOrNull(0) ?: ""))
            }
        }

        renderManualTimeSlots()
    }

    private fun renderManualTimeSlots() {
        binding.containerManualTimeSlots.removeAllViews()

        for (slot in manualDoseSlots) {
            val slotBinding = ItemManualTimeSlotBinding.inflate(layoutInflater, binding.containerManualTimeSlots, false)

            slotBinding.tvSlotLabel.text = slot.label

            if (slot.timeString.isNotBlank()) {
                slotBinding.tvPickedTime.text = slot.timeString
                slotBinding.tvPickedTime.setTextColor(ContextCompat.getColor(this, R.color.primary_blue))
            } else {
                slotBinding.tvPickedTime.text = "Tap to set time"
                slotBinding.tvPickedTime.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            }

            slotBinding.btnPickTime.applyBouncyClick {
                promptTimePickerForSlot(slot)
            }

            if (slot.isRemovable) {
                slotBinding.btnRemoveSlot.visibility = View.VISIBLE
                slotBinding.btnRemoveSlot.applyBouncyClick {
                    manualDoseSlots.remove(slot)
                    renderManualTimeSlots()
                }
            } else {
                slotBinding.btnRemoveSlot.visibility = View.GONE
            }

            binding.containerManualTimeSlots.addView(slotBinding.root)
        }
    }

    private fun promptTimePickerForSlot(slot: ManualDoseSlot) {
        val now = Calendar.getInstance()
        var defaultHour = now.get(Calendar.HOUR_OF_DAY)
        var defaultMinute = now.get(Calendar.MINUTE)

        if (slot.timeString.isNotBlank()) {
            try {
                val parsed = SimpleDateFormat("h:mm a", Locale.getDefault()).parse(slot.timeString)
                if (parsed != null) {
                    val cal = Calendar.getInstance().apply { time = parsed }
                    defaultHour = cal.get(Calendar.HOUR_OF_DAY)
                    defaultMinute = cal.get(Calendar.MINUTE)
                }
            } catch (_: Exception) {}
        } else {
            // Suggest friendly default hour based on slot label
            when {
                slot.label.contains("Morning", ignoreCase = true) -> { defaultHour = 8; defaultMinute = 0 }
                slot.label.contains("Afternoon", ignoreCase = true) -> { defaultHour = 14; defaultMinute = 0 }
                slot.label.contains("Night", ignoreCase = true) -> { defaultHour = 20; defaultMinute = 0 }
            }
        }

        TimePickerDialog(this, { _, hourOfDay, minute ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hourOfDay)
                set(Calendar.MINUTE, minute)
            }
            val formatted = SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
            slot.timeString = formatted
            renderManualTimeSlots()
            Toast.makeText(this, "Set ${slot.label} to $formatted", Toast.LENGTH_SHORT).show()
        }, defaultHour, defaultMinute, false).show()
    }

    private fun setupMedicineNameInput(passedMedName: String?, brand: String) {
        val suggestions = MedicineDatabase.getAllMedicineNames()
        val autoAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, suggestions)
        binding.etMedicineName.setAdapter(autoAdapter)

        if (!passedMedName.isNullOrBlank()) {
            binding.etMedicineName.setText(passedMedName)
            binding.tvReminderMedName.text = passedMedName
        } else {
            binding.tvReminderMedName.text = "Medicine Name"
            binding.etMedicineName.requestFocus()
        }

        if (brand.isNotBlank() && brand != passedMedName) {
            binding.tvReminderMedBrand.text = brand
            binding.tvReminderMedBrand.visibility = View.VISIBLE
        } else {
            binding.tvReminderMedBrand.visibility = View.GONE
        }

        // Synchronize live preview card as the user types
        binding.etMedicineName.doAfterTextChanged { text ->
            val input = text?.toString()?.trim().orEmpty()
            if (input.isNotEmpty()) {
                binding.tvReminderMedName.text = input
            } else {
                binding.tvReminderMedName.text = "Medicine Name"
            }
        }
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            binding.cardMedicineNameInput,
            binding.tvReminderMedName.parent.parent as? View,
            binding.spinnerDose.parent as? View,
            binding.cardStartDate.parent as? View,
            binding.btnAddTime,
            binding.btnSaveReminder
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 100L,
            stepDelay = 65L,
            translationDistanceDp = 20f
        )
    }
}
