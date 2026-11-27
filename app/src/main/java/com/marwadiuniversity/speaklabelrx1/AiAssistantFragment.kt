package com.marwadiuniversity.speaklabelrx1

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.marwadiuniversity.speaklabelrx1.databinding.FragmentAiAssistantBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.SpeakLabelAiService
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class AiAssistantFragment : Fragment() {

    private var _binding: FragmentAiAssistantBinding? = null
    private val binding get() = _binding!!
    private var lastBotMessage = "Hello! I am SpeakLabel AI. I can help you understand your prescription, medicines, doses, side effects, and more."
    private var typingView: View? = null
    private var inAppSpeechRecognizer: SpeechRecognizer? = null
    private var isListening = false

    private val requestAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startSpeechRecognition()
        } else {
            Toast.makeText(
                requireContext(),
                "Microphone permission is required to use Voice Assistant.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val speechRecognitionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        stopListeningState()
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                binding.etMessage.setText(spoken)
                askQuestion(spoken)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Floating Robot Avatar in Top Bar
        AnimationHelper.startFloating(binding.ivHeaderAvatar, distanceDp = 5f, durationMs = 2000L)

        // 2. Double-Click to Speak on Initial Welcome Bubble
        val welcomeText = binding.tvWelcomeBotBubble.text.toString()
        attachDoubleClickToSpeak(binding.tvWelcomeBotBubble, welcomeText, binding.tvWelcomeSpeakerHint)
        binding.rowWelcomeSpeaker.applyBouncyClick {
            toggleSpeakBotText(welcomeText, binding.tvWelcomeBotBubble, binding.tvWelcomeSpeakerHint)
        }

        // 3. Send Message Button
        binding.btnSend.applyBouncyClick {
            handleSendMessage()
        }

        // 4. Voice Input (Microphone Button)
        binding.btnMic.applyBouncyClick {
            startVoiceInput()
        }

        // 5. IME Send Action on Keyboard
        binding.etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                handleSendMessage()
                true
            } else {
                false
            }
        }

        // 6. Quick Suggestion Chips
        binding.chipSideEffects.applyBouncyClick {
            askQuestion("What are the common side effects of my medicines?")
        }
        binding.chipWhenToTake.applyBouncyClick {
            askQuestion("When is the best time to take my medicines?")
        }
        binding.chipPregnancy.applyBouncyClick {
            askQuestion("Is it safe to take medicines during pregnancy?")
        }
    }

    private fun startVoiceInput() {
        // Stop any ongoing TTS audio immediately so mic does not record speaker output
        TtsManager.stop()

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startSpeechRecognition()
        } else {
            requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startSpeechRecognition() {
        startListeningState()

        val currentLocale = TtsManager.getLocaleForLanguage(TtsManager.currentLanguage)
        val promptText = when (TtsManager.currentLanguage) {
            "Hindi" -> "अपनी दवाइयों या बीमारी के बारे में बोलें..."
            "Gujarati" -> "તમારી દવાઓ અથવા લક્ષણો વિશે બોલો..."
            "Bengali" -> "আপনার ওষুধ বা লক্ষণ সম্পর্কে বলুন..."
            "Marathi" -> "आपल्या औषधांबद्दल किंवा आजाराबद्दल बोला..."
            "Tamil" -> "உங்கள் மருந்துகள் பற்றி பேசுங்கள்..."
            else -> "Ask SpeakLabel Voice Assistant..."
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLocale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, promptText)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        try {
            speechRecognitionLauncher.launch(intent)
        } catch (_: Exception) {
            // Fallback to in-app SpeechRecognizer if system dialog activity is unavailable
            startInAppSpeechRecognizer(intent)
        }
    }

    private fun startInAppSpeechRecognizer(intent: Intent) {
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            stopListeningState()
            Toast.makeText(requireContext(), "Speech recognition not available on this device", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            inAppSpeechRecognizer?.destroy()
            inAppSpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext()).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        Toast.makeText(requireContext(), "Listening... Speak now", Toast.LENGTH_SHORT).show()
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        stopListeningState()
                    }
                    override fun onError(error: Int) {
                        stopListeningState()
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "No speech heard. Please try speaking again."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timed out. Tap mic to speak."
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue."
                            else -> "Voice assistant paused."
                        }
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    }
                    override fun onResults(results: Bundle?) {
                        stopListeningState()
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()
                        if (!text.isNullOrBlank()) {
                            binding.etMessage.setText(text)
                            askQuestion(text)
                        }
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                startListening(intent)
            }
        } catch (e: Exception) {
            stopListeningState()
            Toast.makeText(requireContext(), "Voice input error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startListeningState() {
        isListening = true
        AnimationHelper.startPulse(binding.btnMic, targetScale = 1.18f, durationMs = 600L)
        binding.btnMic.setColorFilter(Color.parseColor("#EF4444")) // Red tint while recording
        binding.etMessage.hint = "Listening... Speak your question now"
    }

    private fun stopListeningState() {
        isListening = false
        AnimationHelper.stopPulse(binding.btnMic)
        binding.btnMic.setColorFilter(Color.parseColor("#007AFF")) // Blue tint when idle
        binding.etMessage.hint = "Type or speak your question..."
    }

    private fun handleSendMessage() {
        val query = binding.etMessage.text.toString().trim()
        if (query.isNotEmpty()) {
            askQuestion(query)
            binding.etMessage.text.clear()
        }
    }

    private fun askQuestion(question: String) {
        addUserBubble(question)

        // Show animated typing indicator
        showTypingIndicator()

        // Generate response using SpeakLabel AI
        SpeakLabelAiService.askAssistant(requireContext(), question) { answer ->
            if (isAdded && _binding != null) {
                hideTypingIndicator()
                addBotBubble(answer)
                lastBotMessage = answer

                // Voice Assistant automatically speaks the response aloud
                val speechText = cleanMarkdownForSpeech(answer)
                TtsManager.speak(requireContext(), speechText)
            }
        }
    }

    private fun showTypingIndicator() {
        if (typingView != null) return
        val density = resources.displayMetrics.density
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP or Gravity.START
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (12 * density).toInt()
            }
        }

        val iv = ImageView(requireContext()).apply {
            setImageResource(R.drawable.img_ai_robot_avatar)
            val iconSize = (26 * density).toInt()
            layoutParams = LinearLayout.LayoutParams(iconSize, iconSize).apply {
                rightMargin = (8 * density).toInt()
                topMargin = (2 * density).toInt()
            }
        }

        val tv = TextView(requireContext()).apply {
            text = "SpeakLabel AI is thinking..."
            setTextColor(Color.parseColor("#64748B"))
            textSize = 12f
            setBackgroundResource(R.drawable.bg_chat_bot)
            val hPadding = (14 * density).toInt()
            val vPadding = (10 * density).toInt()
            setPadding(hPadding, vPadding, hPadding, vPadding)
        }

        row.addView(iv)
        row.addView(tv)
        row.alpha = 0f
        row.translationY = 20f
        row.animate().alpha(1f).translationY(0f).setDuration(200).start()

        AnimationHelper.startPulse(tv, targetScale = 1.03f, durationMs = 500L)

        typingView = row
        binding.chatContainer.addView(row)
        binding.scrollChat.post { binding.scrollChat.fullScroll(View.FOCUS_DOWN) }
    }

    private fun hideTypingIndicator() {
        typingView?.let {
            binding.chatContainer.removeView(it)
            typingView = null
        }
    }

    private fun addUserBubble(text: String) {
        val density = resources.displayMetrics.density
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (12 * density).toInt()
            }
            layoutParams = params
        }

        val tv = TextView(requireContext()).apply {
            this.text = text
            setTextColor(Color.parseColor("#0C47CB"))
            textSize = 13f
            setBackgroundResource(R.drawable.bg_chat_user)
            val hPadding = (14 * density).toInt()
            val vPadding = (10 * density).toInt()
            setPadding(hPadding, vPadding, hPadding, vPadding)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                leftMargin = (44 * density).toInt()
            }
            layoutParams = params
        }

        row.addView(tv)
        row.alpha = 0f
        row.translationY = 30f
        binding.chatContainer.addView(row)
        row.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(260)
            .setInterpolator(OvershootInterpolator(1.4f))
            .start()

        binding.scrollChat.post { binding.scrollChat.fullScroll(View.FOCUS_DOWN) }
    }

    private fun addBotBubble(text: String) {
        val density = resources.displayMetrics.density
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP or Gravity.START
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (14 * density).toInt()
            }
            layoutParams = params
        }

        val iv = ImageView(requireContext()).apply {
            setImageResource(R.drawable.img_ai_robot_avatar)
            val iconSize = (26 * density).toInt()
            val params = LinearLayout.LayoutParams(iconSize, iconSize).apply {
                rightMargin = (8 * density).toInt()
                topMargin = (2 * density).toInt()
            }
            layoutParams = params
        }

        val bubbleContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                rightMargin = (28 * density).toInt()
            }
            layoutParams = params
        }

        val tv = TextView(requireContext()).apply {
            this.text = text
            setTextColor(Color.parseColor("#1E293B"))
            textSize = 13f
            setLineSpacing(2 * density, 1f)
            setBackgroundResource(R.drawable.bg_chat_bot)
            val hPadding = (14 * density).toInt()
            val vPadding = (10 * density).toInt()
            setPadding(hPadding, vPadding, hPadding, vPadding)
        }

        // Speaker action row below the AI response bubble
        val actionRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (3 * density).toInt()
                leftMargin = (6 * density).toInt()
            }
            layoutParams = params
        }

        val speakerIcon = ImageView(requireContext()).apply {
            setImageResource(R.drawable.ic_volume_up)
            val iconSize = (15 * density).toInt()
            layoutParams = LinearLayout.LayoutParams(iconSize, iconSize)
            setColorFilter(Color.parseColor("#007AFF"))
        }

        val tvHint = TextView(requireContext()).apply {
            this.text = "Double-tap to listen"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 10.5f
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                leftMargin = (4 * density).toInt()
            }
            layoutParams = params
        }

        actionRow.addView(speakerIcon)
        actionRow.addView(tvHint)

        bubbleContainer.addView(tv)
        bubbleContainer.addView(actionRow)

        row.addView(iv)
        row.addView(bubbleContainer)

        // Attach double-click listener on the bubble AND tap on action row
        attachDoubleClickToSpeak(tv, text, tvHint)
        actionRow.applyBouncyClick {
            toggleSpeakBotText(text, tv, tvHint)
        }

        row.alpha = 0f
        row.translationY = 30f
        binding.chatContainer.addView(row)
        row.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(280)
            .setInterpolator(OvershootInterpolator(1.4f))
            .start()

        binding.scrollChat.post { binding.scrollChat.fullScroll(View.FOCUS_DOWN) }
    }

    /**
     * Attaches a reliable double-click listener to an AI result bubble to trigger speech.
     */
    private fun attachDoubleClickToSpeak(view: View, rawText: String, hintView: TextView? = null) {
        var lastClickTime = 0L
        view.setOnClickListener {
            val now = System.currentTimeMillis()
            if (now - lastClickTime < 450L) {
                lastClickTime = 0L
                toggleSpeakBotText(rawText, view, hintView)
            } else {
                lastClickTime = now
            }
        }
    }

    /**
     * Toggles speech playback of an AI response with animation and haptic feedback.
     */
    private fun toggleSpeakBotText(rawText: String, bubbleView: View, hintView: TextView? = null) {
        AnimationHelper.scalePop(bubbleView)
        triggerHaptic()

        if (TtsManager.isSpeaking()) {
            TtsManager.stop()
            hintView?.text = "Double-tap to listen"
            hintView?.setTextColor(Color.parseColor("#94A3B8"))
            Toast.makeText(requireContext(), "Audio paused", Toast.LENGTH_SHORT).show()
        } else {
            val speechText = cleanMarkdownForSpeech(rawText)
            hintView?.text = "🔊 Speaking..."
            hintView?.setTextColor(Color.parseColor("#007AFF"))
            Toast.makeText(requireContext(), "🔊 Speaking AI response...", Toast.LENGTH_SHORT).show()

            TtsManager.speak(requireContext(), speechText) {
                if (isAdded && _binding != null) {
                    activity?.runOnUiThread {
                        hintView?.text = "Double-tap to listen"
                        hintView?.setTextColor(Color.parseColor("#94A3B8"))
                    }
                }
            }
        }
    }

    private fun cleanMarkdownForSpeech(text: String): String {
        return text
            .replace(Regex("""[*#_~`]"""), "")
            .replace(Regex("""^[ \t]*[-•*]\s+""", RegexOption.MULTILINE), "")
            .replace(Regex("""\n+"""), ". ")
            .trim()
    }

    private fun triggerHaptic() {
        try {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(50)
            }
        } catch (_: Exception) {}
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try {
            inAppSpeechRecognizer?.destroy()
            inAppSpeechRecognizer = null
        } catch (_: Exception) {}
        TtsManager.stop()
        _binding = null
    }
}
