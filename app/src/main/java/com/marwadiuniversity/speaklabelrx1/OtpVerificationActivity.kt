package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityOtpVerificationBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class OtpVerificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpVerificationBinding
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpVerificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val phone = intent.getStringExtra("phone_number") ?: "+91 98765 43210"
        binding.tvSubtitle.text = "We have sent a 6-digit verification code\nto $phone"

        // Floating animation on the phone illustration
        AnimationHelper.startFloating(binding.ivPhoneIllustration, distanceDp = 5f, durationMs = 2400L)

        // Staggered cascade entrance
        val views = listOf(
            binding.ivPhoneIllustration,
            binding.layoutOtpBoxes,
            binding.tvResendTimer.parent as? android.view.View,
            binding.btnVerify
        )
        AnimationHelper.animateStaggeredCascade(views, initialDelay = 100L, stepDelay = 60L, translationDistanceDp = 18f)

        binding.btnBack.applyBouncyClick {
            finish()
        }

        setupOtpAutoAdvance()
        startResendTimer()

        binding.tvResendTimer.applyBouncyClick {
            if (binding.tvResendTimer.text == "Resend Code") {
                Toast.makeText(this, "New 6-digit OTP sent to $phone", Toast.LENGTH_SHORT).show()
                startResendTimer()
            }
        }

        binding.btnVerify.applyBouncyClick {
            val code = "${binding.etOtp1.text}${binding.etOtp2.text}${binding.etOtp3.text}${binding.etOtp4.text}${binding.etOtp5.text}${binding.etOtp6.text}"
            Toast.makeText(this, "OTP $code Verified! Welcome to SpeakLabel RX.", Toast.LENGTH_SHORT).show()
            binding.root.postDelayed({
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }, 300)
        }
    }

    private fun setupOtpAutoAdvance() {
        val otpBoxes = listOf(
            binding.etOtp1,
            binding.etOtp2,
            binding.etOtp3,
            binding.etOtp4,
            binding.etOtp5,
            binding.etOtp6
        )

        for (i in 0 until otpBoxes.size) {
            otpBoxes[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && i < otpBoxes.size - 1) {
                        otpBoxes[i + 1].requestFocus()
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
    }

    private fun startResendTimer() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(45000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000)
                binding.tvResendTimer.text = String.format("Resend in 00:%02d", seconds)
            }

            override fun onFinish() {
                binding.tvResendTimer.text = "Resend Code"
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
