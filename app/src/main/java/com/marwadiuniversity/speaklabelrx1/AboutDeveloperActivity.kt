package com.marwadiuniversity.speaklabelrx1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityAboutDeveloperBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class AboutDeveloperActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutDeveloperBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityAboutDeveloperBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.applyBouncyClick {
            finish()
        }

        startEntranceAnimations()
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            binding.sectionTagDeveloper,
            binding.cardDeveloper,
            binding.sectionTagMentor,
            binding.cardMentor,
            binding.sectionTagCredit,
            binding.cardCredit
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 100L,
            stepDelay = 60L,
            translationDistanceDp = 20f
        )
    }
}
