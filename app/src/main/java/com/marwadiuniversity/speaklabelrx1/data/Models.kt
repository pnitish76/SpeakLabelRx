package com.marwadiuniversity.speaklabelrx1.data

data class Medicine(
    val id: String,
    val name: String,
    val brand: String = "",
    val dose: String,
    val frequency: String,
    val duration: String,
    val instructions: String = "",
    val manufacturer: String = "Cipla Ltd.",
    val batchNo: String = "A12345",
    val expiryDate: String = "Dec 2027",
    val form: String = "Tablet",
    val uses: String = "Used to reduce fever and relieve mild to moderate pain.",
    val generalDose: String = "Adults: 1 tablet (500 mg) every 4-6 hours. Do not exceed 4000 mg in 24 hours.",
    val iconColor: String = "red", // red, blue, green, purple
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val reminderTimes: List<String> = listOf("8:00 AM", "2:00 PM", "8:00 PM")
)

data class Prescription(
    val doctorName: String = "Dr. R. Shah",
    val doctorDegree: String = "MBBS, General Physician",
    val date: String = "21 Sep 2026, 10:30 AM",
    val medicines: List<Medicine>
)

data class ChatMessage(
    val id: String,
    val message: String,
    val isUser: Boolean,
    val timestamp: String = "Just now"
)

data class HealthTip(
    val id: String,
    val category: String, // General, Safety, Storage
    val title: String,
    val description: String,
    val iconType: String // clock, check, store, warning, shield
)

data class LanguageItem(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val flag: String,
    var isSelected: Boolean = false
)
