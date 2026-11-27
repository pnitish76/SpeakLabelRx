package com.marwadiuniversity.speaklabelrx1.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.util.Log
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.marwadiuniversity.speaklabelrx1.data.MedicineDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SpeakLabelAiService {

    private const val PREFS_NAME = "speaklabel_ai_prefs"
    private const val KEY_GEMINI_API_KEY = "gemini_api_key"

    /**
     * User's Google Gemini API Key.
     */
    var defaultApiKey: String = "apikey"

    fun getApiKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GEMINI_API_KEY, "") ?: ""
        return if (saved.isNotBlank()) saved.trim() else defaultApiKey.trim()
    }

    fun saveApiKey(context: Context, key: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_GEMINI_API_KEY, key.trim()).apply()
    }

    fun isAiConfigured(context: Context): Boolean {
        val key = getApiKey(context)
        return key.isNotBlank() && (key.startsWith("AQ.") || key.startsWith("AIzaSy") || key.length >= 20)
    }

    private const val SYSTEM_PROMPT = """
You are SpeakLabel AI, an expert, empathetic, and clinically verified medication and health assistant for the SpeakLabel RX app.
Your mission is to answer ANY medical, pharmaceutical, health symptom, or prescription question accurately, safely, and helpfully.

IMPORTANT RULE - ALWAYS PROVIDE MULTIPLE MEDICINE CHOICES & ALTERNATIVES (NEVER ONLY ONE MEDICINE):
1. When asked about ANY condition, symptom, or treatment (e.g. fever, headache, cold, cough, acidity, pain, infection, allergies, diarrhea):
   - ALWAYS provide MULTIPLE medicine choices and categories (never just a single medicine).
   - Group them clearly (e.g. First-line standard options, Fast-acting vs Sustained-release, Non-drowsy vs Bedtime options, and Combination choices).
   - Include 2 to 3 well-known popular brand names for each option (e.g., for Paracetamol: Dolo-650, Crocin Advance, Calpol 650; for Cold: Sinarest, Solvin Cold, Allegra; for Acidity: Pan-40, Omez, Digene).
2. When asked about a SPECIFIC medicine (e.g. "What is Dolo?", "Tell me about Augmentin"):
   - Explain that specific medicine: active salt, indications, dosage, and food timing.
   - In addition, ALWAYS list 3 to 4 popular EQUIVALENT BRANDS and SUBSTITUTE MEDICINE ALTERNATIVES (in case the requested medicine is unavailable or unsuitable).
3. Always provide clear food timing rules (e.g., take strictly after food to protect stomach, or 30 minutes before breakfast on an empty stomach).
4. Include essential precautions, contraindications, and red-flag symptoms requiring emergency medical evaluation.
5. Keep your answer structured with clean bullet points so it is effortless to read on screen and pleasant to listen to via Text-to-Speech.
"""

    /**
     * Asks an AI health query and returns the response callback on Main Thread.
     */
    fun askAssistant(
        context: Context,
        userQuery: String,
        onResponse: (String) -> Unit
    ) {
        val currentLang = TtsManager.currentLanguage
        val langInstruction = if (currentLang != "English") {
            "\n- IMPORTANT: The user has selected $currentLang as their language. Provide your concise answer fluently in $currentLang script so it sounds natural when spoken by Text-to-Speech."
        } else ""

        val apiKey = getApiKey(context)

        if (apiKey.isNotBlank()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val generativeModel = GenerativeModel(
                        modelName = "gemini-1.5-flash",
                        apiKey = apiKey,
                        systemInstruction = content { text(SYSTEM_PROMPT + langInstruction) }
                    )
                    val response = generativeModel.generateContent(userQuery)
                    val text = response.text?.trim()

                    withContext(Dispatchers.Main) {
                        if (!text.isNullOrEmpty()) {
                            onResponse(text)
                        } else {
                            onResponse(ClinicalKnowledgeEngine.answerQuestion(userQuery))
                        }
                    }
                } catch (e: Exception) {
                    Log.w("SpeakLabelAI", "Gemini 1.5 Flash failed: ${e.localizedMessage}. Trying fallback model...")
                    try {
                        val fallbackModel = GenerativeModel(
                            modelName = "gemini-2.0-flash",
                            apiKey = apiKey,
                            systemInstruction = content { text(SYSTEM_PROMPT + langInstruction) }
                        )
                        val response = fallbackModel.generateContent(userQuery)
                        val text = response.text?.trim()

                        withContext(Dispatchers.Main) {
                            if (!text.isNullOrEmpty()) {
                                onResponse(text)
                            } else {
                                onResponse(ClinicalKnowledgeEngine.answerQuestion(userQuery))
                            }
                        }
                    } catch (e2: Exception) {
                        Log.e("SpeakLabelAI", "Gemini fallback failed: ${e2.localizedMessage}", e2)
                        withContext(Dispatchers.Main) {
                            onResponse(ClinicalKnowledgeEngine.answerQuestion(userQuery))
                        }
                    }
                }
            }
        } else {
            // Local high-speed verified clinical engine
            val answer = ClinicalKnowledgeEngine.answerQuestion(userQuery)
            onResponse(answer)
        }
    }

    /**
     * Tests an API key live with a lightweight ping to verify it works.
     */
    suspend fun testApiKey(apiKey: String): Pair<Boolean, String> {
        return withContext(Dispatchers.IO) {
            try {
                val model = GenerativeModel(
                    modelName = "gemini-1.5-flash",
                    apiKey = apiKey.trim()
                )
                val response = model.generateContent("Reply with 'OK' if you can read this.")
                val reply = response.text?.trim()
                if (!reply.isNullOrEmpty()) {
                    Pair(true, "Connected successfully to Google Gemini 1.5 Flash!")
                } else {
                    Pair(false, "Gemini responded with empty text.")
                }
            } catch (e: Exception) {
                try {
                    val fallback = GenerativeModel(
                        modelName = "gemini-2.0-flash",
                        apiKey = apiKey.trim()
                    )
                    val response = fallback.generateContent("Reply with 'OK'")
                    val reply = response.text?.trim()
                    if (!reply.isNullOrEmpty()) {
                        Pair(true, "Connected successfully to Google Gemini 2.0 Flash!")
                    } else {
                        Pair(false, e.localizedMessage ?: "Connection failed.")
                    }
                } catch (e2: Exception) {
                    Pair(false, e2.localizedMessage ?: "Invalid API key or network error.")
                }
            }
        }
    }

    /**
     * Shows an in-app setup dialog to enter, test, or clear the Gemini API key.
     */
    fun showAiSetupDialog(context: Context, onUpdated: (() -> Unit)? = null) {
        val currentKey = getApiKey(context)

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 10)
        }

        val desc = TextView(context).apply {
            text = "SpeakLabel AI connects to Google Gemini 1.5 Flash for live conversational health answers.\n\nFree tier includes 1,500 free requests/day with no credit card required."
            textSize = 13.5f
            setTextColor(Color.parseColor("#475569"))
            setLineSpacing(4f, 1f)
        }
        container.addView(desc)

        val btnGetKey = TextView(context).apply {
            text = "🔗 Tap here to get a free API key from Google AI Studio"
            textSize = 13f
            setTextColor(Color.parseColor("#1976D2"))
            setPadding(0, 24, 0, 24)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/apikey"))
                    context.startActivity(browserIntent)
                } catch (_: Exception) {
                    Toast.makeText(context, "Visit https://aistudio.google.com/apikey in your browser", Toast.LENGTH_LONG).show()
                }
            }
        }
        container.addView(btnGetKey)

        val inputLayout = TextInputLayout(context).apply {
            hint = "Gemini API Key (starts with AQ... or AIza...)"
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(12f, 12f, 12f, 12f)
        }

        val editText = TextInputEditText(inputLayout.context).apply {
            setText(currentKey)
            textSize = 13.5f
            maxLines = 1
        }
        inputLayout.addView(editText)
        container.addView(inputLayout)

        MaterialAlertDialogBuilder(context)
            .setTitle("Google Gemini AI Setup")
            .setView(container)
            .setPositiveButton("Save & Test") { _, _ ->
                val newKey = editText.text?.toString()?.trim().orEmpty()
                if (newKey.isBlank()) {
                    saveApiKey(context, "")
                    onUpdated?.invoke()
                    Toast.makeText(context, "Switched to built-in Clinical Knowledge Engine", Toast.LENGTH_SHORT).show()
                } else {
                    saveApiKey(context, newKey)
                    onUpdated?.invoke()
                    Toast.makeText(context, "Connecting to Google Gemini...", Toast.LENGTH_SHORT).show()
                    CoroutineScope(Dispatchers.Main).launch {
                        val (success, message) = testApiKey(newKey)
                        if (success) {
                            Toast.makeText(context, "✓ $message", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Note: $message", Toast.LENGTH_LONG).show()
                        }
                        onUpdated?.invoke()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Clear Key") { _, _ ->
                saveApiKey(context, "")
                onUpdated?.invoke()
                Toast.makeText(context, "Using built-in Clinical Engine", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    /**
     * Generates a dynamic explanation for a specific medicine and category tab.
     */
    fun getMedicineExplanation(
        medName: String,
        tabName: String
    ): Pair<String, Pair<String, String>> {
        val analysis = MedicineDatabase.analyzeMedicineText(medName)
        val med = analysis.medicine

        return when (tabName) {
            "Overview" -> {
                val title = "${med.brand.ifEmpty { med.name }} Overview"
                val adultText = "${med.name} is a ${med.form.lowercase()} formulation manufactured by ${med.manufacturer}. ${med.uses}"
                val childText = "Pediatric dosing varies significantly. Consult a pediatrician before giving to infants or children."
                title to (adultText to childText)
            }
            "Uses" -> {
                val title = "Clinical Indications"
                val adultText = "${med.uses} Always complete the prescribed duration (${med.duration})."
                val childText = ""
                title to (adultText to childText)
            }
            "Dose" -> {
                val title = "Recommended Dosage"
                val adultText = "Adults: ${med.dose}. Directions: ${med.instructions}. ${med.generalDose}"
                val childText = "Pediatric dosage is strictly weight-dependent. Use an oral syringe or measuring cup for accurate liquid measurement."
                title to (adultText to childText)
            }
            "Side Effects" -> {
                val title = "Possible Side Effects & Precautions"
                val adultText = "Most patients tolerate this well. Mild gastrointestinal discomfort or mild dizziness can occur. Take with food if stomach upset happens."
                val childText = "Discontinue immediately and seek emergency care if allergic rash, wheezing, or facial swelling occurs."
                title to (adultText to childText)
            }
            else -> {
                val title = med.brand.ifEmpty { med.name }
                val adultText = med.generalDose
                val childText = "Follow pediatric guidance."
                title to (adultText to childText)
            }
        }
    }
}
