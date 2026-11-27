package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityAiExplanationBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.SpeakLabelAiService
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class AiExplanationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiExplanationBinding
    private var selectedTab = "Dose"
    private var isPlayingAudio = false
    private var currentMedName = "Paracetamol (Dolo-500)"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiExplanationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentMedName = intent.getStringExtra("med_name") ?: "Paracetamol (Dolo-500)"

        startEntranceAnimations()

        binding.btnBack.applyBouncyClick {
            finish()
        }

        binding.btnShare.applyBouncyClick {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "SpeakLabel AI Explanation - $currentMedName")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "SpeakLabel AI Explanation for $currentMedName ($selectedTab):\n" +
                            "${binding.tvSectionTitle.text}\n" +
                            "Adults: ${binding.tvAdultsDose.text}\n" +
                            "Children: ${binding.tvChildrenDose.text}"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share Explanation"))
        }

        setupTabs()

        binding.btnListenExplanation.applyBouncyClick {
            if (isPlayingAudio) {
                TtsManager.stop()
                AnimationHelper.stopPulse(binding.btnListenExplanation)
                isPlayingAudio = false
            } else {
                isPlayingAudio = true
                AnimationHelper.startPulse(binding.btnListenExplanation, targetScale = 1.04f, durationMs = 700L)
                val spokenText = "SpeakLabel AI Explanation for $currentMedName. ${binding.tvSectionTitle.text}. " +
                        "For Adults: ${binding.tvAdultsDose.text}. " +
                        "For Children: ${binding.tvChildrenDose.text}. " +
                        "Always follow your healthcare provider's advice."
                TtsManager.speak(this, spokenText) {
                    runOnUiThread {
                        AnimationHelper.stopPulse(binding.btnListenExplanation)
                        isPlayingAudio = false
                    }
                }
            }
        }
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            binding.tvSectionTitle,
            binding.tvAdultsDose.parent as? android.view.View,
            binding.tvChildrenDose.parent as? android.view.View,
            binding.btnListenExplanation
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 120L,
            stepDelay = 80L,
            translationDistanceDp = 22f
        )
    }

    private fun setupTabs() {
        val tabs = listOf(binding.tabOverview, binding.tabUses, binding.tabDose, binding.tabSideEffects)

        fun selectTab(active: TextView, tabName: String) {
            selectedTab = tabName
            tabs.forEach {
                it.setBackgroundResource(R.drawable.bg_tab_unselected)
                it.setTextColor(android.graphics.Color.parseColor("#4A6999"))
                it.setTypeface(null, android.graphics.Typeface.NORMAL)
            }
            active.setBackgroundResource(R.drawable.bg_tab_selected)
            active.setTextColor(getColor(R.color.white))
            active.setTypeface(null, android.graphics.Typeface.BOLD)
            AnimationHelper.scalePop(active)

            // Content transition with fade
            binding.tvSectionTitle.alpha = 0.4f
            binding.tvAdultsDose.alpha = 0.4f
            binding.tvChildrenDose.alpha = 0.4f

            val (title, content) = SpeakLabelAiService.getMedicineExplanation(currentMedName, tabName)
            binding.tvSectionTitle.text = title
            binding.tvAdultsDose.text = content.first
            binding.tvChildrenDose.text = content.second

            binding.tvSectionTitle.animate().alpha(1f).setDuration(220).start()
            binding.tvAdultsDose.animate().alpha(1f).setDuration(220).start()
            binding.tvChildrenDose.animate().alpha(1f).setDuration(220).start()
        }

        binding.tabOverview.applyBouncyClick { selectTab(binding.tabOverview, "Overview") }
        binding.tabUses.applyBouncyClick { selectTab(binding.tabUses, "Uses") }
        binding.tabDose.applyBouncyClick { selectTab(binding.tabDose, "Dose") }
        binding.tabSideEffects.applyBouncyClick { selectTab(binding.tabSideEffects, "Side Effects") }

        // Initial default selection
        selectTab(binding.tabDose, "Dose")
    }

    override fun onPause() {
        super.onPause()
        if (isPlayingAudio) {
            TtsManager.stop()
            AnimationHelper.stopPulse(binding.btnListenExplanation)
            isPlayingAudio = false
        }
    }
}
