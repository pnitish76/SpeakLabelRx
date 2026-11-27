package com.marwadiuniversity.speaklabelrx1.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.widget.Toast
import java.util.Locale

object TtsManager {
    private const val TAG = "TtsManager"
    private const val PREFS_NAME = "speaklabel_tts_prefs"
    private const val KEY_LANG = "key_tts_language"
    private const val KEY_RATE = "key_tts_rate"

    private var tts: TextToSpeech? = null
    var isInitialized: Boolean = false
        private set

    var speechRate: Float = 1.0f
        private set

    var currentLanguage: String = "English"
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentOnDoneListener: (() -> Unit)? = null
    private var pendingSpeech: Pair<String, (() -> Unit)?>? = null

    /**
     * Initializes TextToSpeech engine with preference for Google TTS for superior
     * Indian language pronunciation (Hindi, Gujarati, Bengali, Marathi, Tamil, English).
     */
    fun init(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        currentLanguage = prefs.getString(KEY_LANG, "English") ?: "English"
        speechRate = prefs.getFloat(KEY_RATE, 1.0f)

        if (tts == null) {
            val preferredEngine = getBestTtsEngine(appContext)
            val initListener = TextToSpeech.OnInitListener { status ->
                if (status == TextToSpeech.SUCCESS) {
                    configureEngineSettings()
                    isInitialized = true
                    setupProgressListener()

                    // Execute any pending speech requested during initialization
                    pendingSpeech?.let { (text, onDone) ->
                        speak(appContext, text, onDone)
                        pendingSpeech = null
                    }
                } else {
                    Log.e(TAG, "TextToSpeech initialization failed with code: $status")
                    isInitialized = false
                    mainHandler.post {
                        currentOnDoneListener?.invoke()
                        currentOnDoneListener = null
                        pendingSpeech = null
                    }
                }
            }

            tts = if (preferredEngine != null) {
                TextToSpeech(appContext, initListener, preferredEngine)
            } else {
                TextToSpeech(appContext, initListener)
            }
        } else {
            setupProgressListener()
        }
    }

    private fun getBestTtsEngine(context: Context): String? {
        return try {
            val googleTtsIntent = Intent("android.intent.action.TTS_SERVICE").setPackage("com.google.android.tts")
            val pm = context.packageManager
            val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentServices(googleTtsIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentServices(googleTtsIntent, 0)
            }
            if (resolveInfo.isNotEmpty()) "com.google.android.tts" else null
        } catch (_: Exception) {
            null
        }
    }

    private fun configureEngineSettings() {
        val engine = tts ?: return
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            engine.setAudioAttributes(audioAttributes)
        } catch (_: Exception) {}

        applyLanguage(currentLanguage)
        engine.setSpeechRate(speechRate)
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                if (utteranceId?.startsWith("SpeakLabel_Last_") == true || utteranceId == "SpeakLabelRx_TTS") {
                    mainHandler.post {
                        currentOnDoneListener?.invoke()
                        currentOnDoneListener = null
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    currentOnDoneListener?.invoke()
                    currentOnDoneListener = null
                }
            }
        })
    }

    /**
     * Maps user-facing language name to standard Locale.
     */
    fun getLocaleForLanguage(language: String): Locale {
        return when (language) {
            "Hindi" -> Locale("hi", "IN")
            "Gujarati" -> Locale("gu", "IN")
            "Bengali" -> Locale("bn", "IN")
            "Marathi" -> Locale("mr", "IN")
            "Tamil" -> Locale("ta", "IN")
            else -> Locale("en", "IN")
        }
    }

    /**
     * Applies language to current TTS engine with multi-tier fallback.
     */
    private fun applyLanguage(language: String): Int {
        val engine = tts ?: return TextToSpeech.LANG_NOT_SUPPORTED
        val targetLocale = getLocaleForLanguage(language)

        var result = engine.setLanguage(targetLocale)

        // Tier 2: Try language without country tag (e.g. "hi" instead of "hi_IN")
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            result = engine.setLanguage(Locale(targetLocale.language))
        }

        // Tier 3: Search voices directly for language match
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            try {
                val matchedVoice = engine.voices?.firstOrNull { voice ->
                    voice.locale.language.equals(targetLocale.language, ignoreCase = true) && !voice.isNetworkConnectionRequired
                } ?: engine.voices?.firstOrNull { voice ->
                    voice.locale.language.equals(targetLocale.language, ignoreCase = true)
                }
                if (matchedVoice != null) {
                    engine.voice = matchedVoice
                }
            } catch (_: Exception) {}
        } else {
            // Tier 4: Fallback to English or Hindi so TTS never stays completely mute
            if (targetLocale.language != "en") {
                engine.setLanguage(Locale.US)
            }
        }

        return result
    }

    fun setLanguageByName(context: Context, language: String): Int {
        currentLanguage = language
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANG, language).apply()

        val result = applyLanguage(language)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(
                context,
                "For the best experience in $language, enable Google Text-to-Speech in device settings.",
                Toast.LENGTH_SHORT
            ).show()
        }
        return result
    }

    fun setRate(context: Context? = null, rate: Float) {
        speechRate = rate.coerceIn(0.5f, 2.0f)
        tts?.setSpeechRate(speechRate)
        context?.let {
            val prefs = it.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putFloat(KEY_RATE, speechRate).apply()
        }
    }

    /**
     * Speaks the provided text with automatic chunking for long content
     * and seamless async queuing if engine is not yet ready.
     */
    fun speak(context: Context, text: String, onDone: (() -> Unit)? = null) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            onDone?.invoke()
            return
        }

        if (tts == null || !isInitialized) {
            pendingSpeech = Pair(cleanText, onDone)
            if (tts == null) {
                init(context)
            }
            return
        }

        currentOnDoneListener = onDone
        applyLanguage(currentLanguage)
        tts?.setSpeechRate(speechRate)

        // Split long sentences to prevent TextToSpeech input truncation
        val maxChunkLen = 900
        val chunks = splitIntoChunks(cleanText, maxChunkLen)

        tts?.stop()

        for (i in chunks.indices) {
            val chunk = chunks[i]
            val queueMode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val utteranceId = if (i == chunks.lastIndex) {
                "SpeakLabel_Last_${System.currentTimeMillis()}"
            } else {
                "SpeakLabel_Chunk_$i"
            }
            tts?.speak(chunk, queueMode, null, utteranceId)
        }
    }

    private fun splitIntoChunks(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)

        val result = mutableListOf<String>()
        val sentences = text.split(Regex("(?<=[.!?।\n])\\s+"))
        var current = StringBuilder()

        for (sentence in sentences) {
            if (current.length + sentence.length + 1 > maxLen) {
                if (current.isNotEmpty()) {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                }
                if (sentence.length > maxLen) {
                    // Split word-by-word if single sentence is exceptionally long
                    val words = sentence.split(" ")
                    for (word in words) {
                        if (current.length + word.length + 1 > maxLen) {
                            if (current.isNotEmpty()) {
                                result.add(current.toString().trim())
                                current = StringBuilder()
                            }
                        }
                        current.append(word).append(" ")
                    }
                } else {
                    current.append(sentence).append(" ")
                }
            } else {
                current.append(sentence).append(" ")
            }
        }
        if (current.isNotEmpty()) {
            result.add(current.toString().trim())
        }

        return if (result.isEmpty()) listOf(text) else result
    }

    fun isSpeaking(): Boolean {
        return tts?.isSpeaking == true
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
        mainHandler.post {
            currentOnDoneListener?.invoke()
            currentOnDoneListener = null
            pendingSpeech = null
        }
    }

    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
        isInitialized = false
    }

    // =========================================================================
    // Localized Clinical Speech Formatters
    // =========================================================================

    fun formatMedicineSpeech(
        title: String,
        dose: String,
        form: String,
        manufacturer: String,
        expiryDate: String,
        uses: String,
        generalDose: String
    ): String {
        return when (currentLanguage) {
            "Hindi" -> "$title। मात्रा: $dose। प्रकार: $form। निर्माता: $manufacturer। समाप्ति तिथि: $expiryDate। उपयोग: $uses। सेवन निर्देश: $generalDose"
            "Gujarati" -> "$title. માત્રા: $dose. પ્રકાર: $form. ઉત્પાદક: $manufacturer. સમાપ્તિ તારીખ: $expiryDate. ઉપયોગ: $uses. લેવાની રીત: $generalDose"
            "Bengali" -> "$title। মাত্রা: $dose। ফর্ম: $form। প্রস্তুতকারক: $manufacturer। মেয়াদ উত্তীর্ণের তারিখ: $expiryDate। ব্যবহার: $uses। নির্দেশাবলী: $generalDose"
            "Marathi" -> "$title. प्रमाण: $dose. प्रकार: $form. उत्पादक: $manufacturer. एक्सपायरी तारीख: $expiryDate. उपयोग: $uses. घेण्याची पद्धत: $generalDose"
            "Tamil" -> "$title. அளவு: $dose. வடிவம்: $form. உற்பத்தியாளர்: $manufacturer. காலாவதி தேதி: $expiryDate. பயன்கள்: $uses. வழிமுறைகள்: $generalDose"
            else -> "$title. Strength: $dose. Form: $form. Manufacturer: $manufacturer. Expiration Date: $expiryDate. Uses: $uses. Directions: $generalDose"
        }
    }

    fun formatPrescriptionSpeech(
        doctorName: String,
        doctorDegree: String,
        med1Name: String,
        med1Instr: String,
        med1Dur: String,
        med2Name: String,
        med2Instr: String,
        med2Dur: String,
        med3Name: String,
        med3Instr: String,
        med3Dur: String
    ): String {
        return when (currentLanguage) {
            "Hindi" -> "डॉक्टर $doctorName, $doctorDegree का पर्चा। दवा एक: $med1Name, निर्देश: $med1Instr, अवधि: $med1Dur। दवा दो: $med2Name, निर्देश: $med2Instr, अवधि: $med2Dur। दवा तीन: $med3Name, निर्देश: $med3Instr, अवधि: $med3Dur।"
            "Gujarati" -> "ડૉક્ટર $doctorName, $doctorDegree નું પ્રિસ્ક્રિપ્શન. દવા 1: $med1Name, સૂચના: $med1Instr, સમયગાળો: $med1Dur. દવા 2: $med2Name, સૂચના: $med2Instr, સમયગાળો: $med2Dur. દવા 3: $med3Name, સૂચના: $med3Instr, સમયગાળો: $med3Dur."
            "Bengali" -> "ডাক্তার $doctorName, $doctorDegree এর প্রেসক্রিপশন। ওষুধ ১: $med1Name, নির্দেশাবলী: $med1Instr, সময়কাল: $med1Dur। ওষুধ ২: $med2Name, নির্দেশাবলী: $med2Instr, সময়কাল: $med2Dur। ওষুধ ৩: $med3Name, নির্দেশাবলী: $med3Instr, সময়কাল: $med3Dur।"
            "Marathi" -> "डॉक्टर $doctorName, $doctorDegree यांची चिठ्ठी. औषध 1: $med1Name, सूचना: $med1Instr, कालावधी: $med1Dur. औषध 2: $med2Name, सूचना: $med2Instr, कालावधी: $med2Dur. औषध 3: $med3Name, सूचना: $med3Instr, कालावधी: $med3Dur."
            "Tamil" -> "மருத்துவர் $doctorName, $doctorDegree இன் மருந்துச்சீட்டு. மருந்து 1: $med1Name, அறிவுரைகள்: $med1Instr, காலம்: $med1Dur. மருந்து 2: $med2Name, அறிவுரைகள்: $med2Instr, காலம்: $med2Dur. மருந்து 3: $med3Name, அறிவுரைகள்: $med3Instr, காலம்: $med3Dur."
            else -> "Prescription from $doctorName, $doctorDegree. Medicine 1: $med1Name, Instructions: $med1Instr for $med1Dur. Medicine 2: $med2Name, Instructions: $med2Instr for $med2Dur. Medicine 3: $med3Name, Instructions: $med3Instr for $med3Dur."
        }
    }

    fun formatReminderSpeech(medName: String, dose: String): String {
        return when (currentLanguage) {
            "Hindi" -> "रिमाइंडर: आपकी दवा $medName लेने का समय हो गया है। $dose"
            "Gujarati" -> "રીમાઇન્ડર: તમારી દવા $medName લેવાનો સમય થઈ ગયો છે. $dose"
            "Bengali" -> "অনুস্মারক: আপনার ওষুধ $medName খাওয়ার সময় হয়েছে। $dose"
            "Marathi" -> "स्मरणपत्र: आपले औषध $medName घेण्याची वेळ झाली आहे. $dose"
            "Tamil" -> "நினைவூட்டல்: உங்கள் மருந்து $medName உட்கொள்ளும் நேரம் வந்துவிட்டது. $dose"
            else -> "Reminder: It is time to take your medication, $medName. $dose"
        }
    }

    fun formatDoseTakenSpeech(medName: String): String {
        return when (currentLanguage) {
            "Hindi" -> "$medName की खुराक ले ली गई है।"
            "Gujarati" -> "$medName નો ડોઝ લેવાઈ ગયો છે."
            "Bengali" -> "$medName এর ডোজ গ্রহণ করা হয়েছে।"
            "Marathi" -> "$medName चा डोस घेतला गेला आहे."
            "Tamil" -> "$medName மருந்து எடுக்கப்பட்டது என பதிவு செய்யப்பட்டது."
            else -> "Dose for $medName recorded as taken."
        }
    }
}
