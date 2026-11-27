package com.marwadiuniversity.speaklabelrx1

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityLanguageVoiceBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class LanguageVoiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLanguageVoiceBinding
    private var selectedLanguage = "English"
    private var isPlayingAudio = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLanguageVoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ensure TTS is initialized
        TtsManager.init(this)

        // Floating animation on globe icon
        AnimationHelper.startFloating(binding.ivGlobeGraphic, distanceDp = 6f, durationMs = 2200L)

        startEntranceAnimations()

        binding.btnBack.applyBouncyClick {
            finish()
        }

        // Initialize current language state
        selectedLanguage = TtsManager.currentLanguage
        updateRadioSelection(selectedLanguage, animate = false)

        // Row Click Listeners (6 Official Indian & Global Languages)
        binding.rowEnglish.applyBouncyClick { selectLanguage("English") }
        binding.rowHindi.applyBouncyClick { selectLanguage("Hindi") }
        binding.rowGujarati.applyBouncyClick { selectLanguage("Gujarati") }
        binding.rowBengali.applyBouncyClick { selectLanguage("Bengali") }
        binding.rowMarathi.applyBouncyClick { selectLanguage("Marathi") }
        binding.rowTamil.applyBouncyClick { selectLanguage("Tamil") }

        // Speech Rate Slider
        binding.sliderSpeechSpeed.value = TtsManager.speechRate.coerceIn(0.5f, 2.0f)
        updateSpeedLabel(binding.sliderSpeechSpeed.value)

        binding.sliderSpeechSpeed.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                TtsManager.setRate(this, value)
                updateSpeedLabel(value)
            }
        }

        // Test Voice Button with Pulse
        binding.btnTestVoice.applyBouncyClick {
            if (isPlayingAudio) {
                TtsManager.stop()
                AnimationHelper.stopPulse(binding.btnTestVoice)
                isPlayingAudio = false
            } else {
                playTestVoice()
            }
        }
    }

    private fun playTestVoice() {
        isPlayingAudio = true
        AnimationHelper.startPulse(binding.btnTestVoice, targetScale = 1.05f, durationMs = 650L)

        val speechText = when (selectedLanguage) {
            "Hindi" -> "नमस्ते! यह स्पीक लेबल आर एक्स की आवाज का परीक्षण है। आपकी स्वास्थ्य और दवा सहायक।"
            "Gujarati" -> "નમસ્તે! આ સ્પીક લેબલ આર એક્સનો અવાજ ટેસ્ટ છે. તમારી સ્વાસ્થ્ય અને દવા સહાયક."
            "Bengali" -> "নমস্কার! এটি স্পিক লেবেল আর এক্সের ভয়েস টেস্ট। আপনার স্বাস্থ্য ও ওষুধ সহকারী।"
            "Marathi" -> "नमस्कार! ही स्पीक लेबल आर एक्सची आवाज चाचणी आहे. तुमचा आरोग्य आणि औषध सहाय्यक."
            "Tamil" -> "வணக்கம்! இது ஸ்பீக் லேபிள் ஆர் எக்ஸ் குரல் சோதனை. உங்கள் ஆரோக்கிய மற்றும் மருந்து உதவியாளர்."
            else -> "Hello! This is a test voice for SpeakLabel RX. Your AI-Powered Medicine Assistant."
        }

        TtsManager.setLanguageByName(this, selectedLanguage)
        TtsManager.speak(this, speechText) {
            runOnUiThread {
                AnimationHelper.stopPulse(binding.btnTestVoice)
                isPlayingAudio = false
            }
        }
    }

    private fun startEntranceAnimations() {
        val rows = listOf(
            binding.rowEnglish,
            binding.rowHindi,
            binding.rowGujarati,
            binding.rowBengali,
            binding.rowMarathi,
            binding.rowTamil
        )
        AnimationHelper.animateStaggeredCascade(
            views = rows,
            initialDelay = 120L,
            stepDelay = 60L,
            translationDistanceDp = 18f
        )
    }

    private fun selectLanguage(language: String) {
        selectedLanguage = language
        updateRadioSelection(language, animate = true)
        TtsManager.setLanguageByName(this, language)

        val confirmationText = when (language) {
            "Hindi" -> "हिंदी भाषा सेट की गई"
            "Gujarati" -> "ગુજરાતી ભાષા સેટ થઈ ગઈ"
            "Bengali" -> "বাংলা ভাষা সেট করা হয়েছে"
            "Marathi" -> "मराठी भाषा सेट केली आहे"
            "Tamil" -> "தமிழ் மொழி அமைக்கப்பட்டது"
            else -> "Language set to English"
        }
        Toast.makeText(this, confirmationText, Toast.LENGTH_SHORT).show()

        // Give quick immediate voice feedback in selected language
        if (isPlayingAudio) {
            TtsManager.stop()
            AnimationHelper.stopPulse(binding.btnTestVoice)
            isPlayingAudio = false
        }
    }

    private fun updateRadioSelection(activeLanguage: String, animate: Boolean) {
        val radioMap = mapOf(
            "English" to binding.rbEnglish,
            "Hindi" to binding.rbHindi,
            "Gujarati" to binding.rbGujarati,
            "Bengali" to binding.rbBengali,
            "Marathi" to binding.rbMarathi,
            "Tamil" to binding.rbTamil
        )

        radioMap.forEach { (lang, imageView: ImageView) ->
            if (lang == activeLanguage) {
                imageView.setImageResource(R.drawable.ic_radio_checked_blue)
                if (animate) {
                    AnimationHelper.scalePop(imageView)
                }
            } else {
                imageView.setImageResource(R.drawable.ic_radio_unchecked_gray)
            }
        }
    }

    private fun updateSpeedLabel(rate: Float) {
        binding.tvSpeedLabel.text = when {
            rate <= 0.8f -> "Slow (${String.format("%.1fx", rate)})"
            rate >= 1.3f -> "Fast (${String.format("%.1fx", rate)})"
            else -> "Normal (${String.format("%.1fx", rate)})"
        }
    }

    override fun onPause() {
        super.onPause()
        if (isPlayingAudio) {
            TtsManager.stop()
            AnimationHelper.stopPulse(binding.btnTestVoice)
            isPlayingAudio = false
        }
    }
}
