package com.marwadiuniversity.speaklabelrx1

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.marwadiuniversity.speaklabelrx1.databinding.ActivitySplashBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private var progressAnimator: ValueAnimator? = null
    private var glowPulseAnimator: ObjectAnimator? = null
    private var textPulseAnimator: ObjectAnimator? = null
    private var isNavigating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pre-initialize TTS in background
        TtsManager.init(this)

        startAnimations()
        setupInteractions()
    }

    private fun startAnimations() {
        // 1. Continuous Floating Animation on 3D Hero Emblem
        AnimationHelper.startFloating(binding.ivHeroEmblem, distanceDp = 5f, durationMs = 2400L)

        // 2. Radial Glow Breathing Pulse on Podium
        glowPulseAnimator = ObjectAnimator.ofPropertyValuesHolder(
            binding.viewPodiumGlow,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 0.94f, 1.12f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.94f, 1.12f),
            PropertyValuesHolder.ofFloat(View.ALPHA, 0.35f, 0.75f)
        ).apply {
            duration = 1800L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        // 3. Subtitle text breathing opacity
        textPulseAnimator = ObjectAnimator.ofFloat(
            binding.tvLoadingStatus,
            View.ALPHA,
            0.65f, 1.0f
        ).apply {
            duration = 900L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        // 4. Smooth Loading Progress Animation (0 -> 100)
        progressAnimator = ValueAnimator.ofInt(0, 100).apply {
            duration = 2600L
            interpolator = DecelerateInterpolator(1.2f)
            addUpdateListener { animator ->
                val progress = animator.animatedValue as Int
                binding.progressBarLoading.progress = progress
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (!isNavigating) {
                        binding.root.postDelayed({
                            navigateToLogin()
                        }, 120L)
                    }
                }
            })
            start()
        }
    }

    private fun setupInteractions() {
        // Tap anywhere on screen to skip splash and proceed immediately
        binding.viewTouchSkip.setOnClickListener {
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        if (isNavigating) return
        isNavigating = true

        progressAnimator?.cancel()
        glowPulseAnimator?.cancel()
        textPulseAnimator?.cancel()

        val currentUser = FirebaseAuth.getInstance().currentUser
        val targetClass = if (currentUser != null) {
            MainActivity::class.java
        } else {
            LoginActivity::class.java
        }
        val intent = Intent(this, targetClass)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        progressAnimator?.cancel()
        glowPulseAnimator?.cancel()
        textPulseAnimator?.cancel()
    }
}
