package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityResetLinkSentBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class ResetLinkSentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResetLinkSentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetLinkSentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val email = intent.getStringExtra("email_address") ?: ""
        val fullText = if (email.isNotBlank()) {
            "We have sent a password reset link\nto $email.\nPlease check your inbox."
        } else {
            "We have sent a password reset link\nto your email address.\nPlease check your inbox."
        }
        val spannable = SpannableString(fullText)
        if (email.isNotBlank()) {
            val startIdx = fullText.indexOf(email)
            if (startIdx >= 0) {
                val endIdx = startIdx + email.length
                spannable.setSpan(StyleSpan(Typeface.BOLD), startIdx, endIdx, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                spannable.setSpan(ForegroundColorSpan(android.graphics.Color.parseColor("#0C2340")), startIdx, endIdx, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        binding.tvSubtitle.text = spannable

        // Scale-pop on success checkmark
        AnimationHelper.scalePop(binding.ivSuccessCheck)

        // Staggered cascade entrance
        val views = listOf(
            binding.tvTitle,
            binding.tvSubtitle,
            binding.btnOpenEmail,
            binding.btnBackToLogin
        )
        AnimationHelper.animateStaggeredCascade(views, initialDelay = 150L, stepDelay = 70L, translationDistanceDp = 18f)

        binding.btnBack.applyBouncyClick {
            finish()
        }

        binding.btnBackToLogin.applyBouncyClick {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // Open Email App proceeds to Set New Password screen to complete simulation
        binding.btnOpenEmail.applyBouncyClick {
            val intent = Intent(this, SetNewPasswordActivity::class.java)
            startActivity(intent)
        }
    }
}
