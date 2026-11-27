package com.marwadiuniversity.speaklabelrx1.data

object SampleData {
    val medicinesList = mutableListOf<Medicine>()

    val defaultChatMessages = mutableListOf(
        ChatMessage(
            id = "c1",
            message = "Hello! I am SpeakLabel AI. Ask me any question about your medicines, dosages, side effects, or drug interactions.",
            isUser = false
        )
    )

    val healthTips = listOf(
        HealthTip("t1", "General", "Take medicines on time", "Set reminders and never miss a dose.", "clock"),
        HealthTip("t2", "General", "Complete the full course", "Especially for prescribed antibiotics.", "check"),
        HealthTip("t3", "Storage", "Store medicines properly", "Keep in a cool, dry place away from direct sunlight.", "store"),
        HealthTip("t4", "Safety", "Do not self-medicate", "Always follow a qualified doctor's prescription.", "warning"),
        HealthTip("t5", "Safety", "Keep away from children", "Store all medications safely out of reach.", "shield")
    )

    val languages = listOf(
        LanguageItem("en", "English", "English", "🇬🇧", isSelected = true),
        LanguageItem("hi", "Hindi", "हिन्दी", "🇮🇳"),
        LanguageItem("gu", "Gujarati", "ગુજરાતી", "🇮🇳"),
        LanguageItem("bn", "Bengali", "বাংলা", "🇮🇳"),
        LanguageItem("mr", "Marathi", "मराठी", "🇮🇳"),
        LanguageItem("ta", "Tamil", "தமிழ்", "🇮🇳")
    )
}
