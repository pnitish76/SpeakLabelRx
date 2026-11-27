package com.marwadiuniversity.speaklabelrx1.utils

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

object AnimationHelper {

    /**
     * Attaches an Apple/Material-style tactile bouncy click listener to any view.
     * Compresses slightly on press down, springs back with overshoot on release,
     * triggers subtle haptic feedback, and invokes [onClick].
     */
    @SuppressLint("ClickableViewAccessibility")
    fun setBouncyClick(view: View, onClick: (View) -> Unit) {
        view.isClickable = true
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate()
                        .scaleX(0.95f)
                        .scaleY(0.95f)
                        .setDuration(100)
                        .setInterpolator(DecelerateInterpolator())
                        .start()
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
                MotionEvent.ACTION_UP -> {
                    v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(220)
                        .setInterpolator(OvershootInterpolator(2.5f))
                        .start()
                    v.postDelayed({ onClick(v) }, 50)
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(180)
                        .setInterpolator(DecelerateInterpolator())
                        .start()
                }
            }
            true
        }
    }

    /**
     * Staggered cascade entrance for a group of views (e.g. cards, list rows, tabs).
     */
    fun animateStaggeredCascade(
        views: List<View?>,
        initialDelay: Long = 60L,
        stepDelay: Long = 70L,
        translationDistanceDp: Float = 30f
    ) {
        views.filterNotNull().forEachIndexed { index, view ->
            val distancePx = translationDistanceDp * view.resources.displayMetrics.density
            view.alpha = 0f
            view.translationY = distancePx

            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(360)
                .setStartDelay(initialDelay + (index * stepDelay))
                .setInterpolator(DecelerateInterpolator(1.5f))
                .start()
        }
    }

    /**
     * Continuous floating up-and-down animation (e.g. hero capsule, robot assistant).
     */
    fun startFloating(view: View, distanceDp: Float = 8f, durationMs: Long = 2200L): ObjectAnimator {
        val distancePx = distanceDp * view.resources.displayMetrics.density
        return ObjectAnimator.ofFloat(view, "translationY", -distancePx, distancePx).apply {
            duration = durationMs
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    /**
     * Continuous scanning laser beam sweeping up and down across a viewfinder container.
     */
    fun startScanningLaser(laser: View, container: View): ValueAnimator? {
        laser.visibility = View.VISIBLE
        container.post {
            val travelDistance = (container.height - laser.height).toFloat()
            if (travelDistance <= 0f) return@post

            val animator = ValueAnimator.ofFloat(0f, travelDistance).apply {
                duration = 1800L
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener { va ->
                    val pos = va.animatedValue as Float
                    laser.translationY = pos
                }
                start()
            }

            // Subtle pulsing brightness
            ObjectAnimator.ofFloat(laser, "alpha", 0.65f, 1.0f).apply {
                duration = 600L
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                start()
            }
        }
        return null
    }

    /**
     * Gentle breathing pulse (e.g. when audio is playing or a prominent CTA).
     */
    fun startPulse(view: View, targetScale: Float = 1.05f, durationMs: Long = 650L): ObjectAnimator {
        val animX = ObjectAnimator.ofFloat(view, "scaleX", 1f, targetScale).apply {
            duration = durationMs
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
        ObjectAnimator.ofFloat(view, "scaleY", 1f, targetScale).apply {
            duration = durationMs
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
        return animX
    }

    /**
     * Stop pulse and return view to original scale.
     */
    fun stopPulse(view: View) {
        view.animate().cancel()
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(150)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    /**
     * Shake / wobble animation for notification bell or alert icon.
     */
    fun shake(view: View) {
        val anim = ObjectAnimator.ofFloat(view, "rotation", 0f, 18f, -14f, 10f, -6f, 2f, 0f)
        anim.duration = 450L
        anim.interpolator = AccelerateDecelerateInterpolator()
        anim.start()
    }

    /**
     * Scale pop entrance for chips, badges, and checkmarks.
     */
    fun scalePop(view: View) {
        view.scaleX = 0.65f
        view.scaleY = 0.65f
        view.alpha = 0f
        view.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .alpha(1.0f)
            .setDuration(260)
            .setInterpolator(OvershootInterpolator(2.5f))
            .start()
    }
}

/**
 * Convenience extension for bouncy click on any View.
 */
fun View.applyBouncyClick(onClick: () -> Unit) {
    AnimationHelper.setBouncyClick(this) { onClick() }
}
