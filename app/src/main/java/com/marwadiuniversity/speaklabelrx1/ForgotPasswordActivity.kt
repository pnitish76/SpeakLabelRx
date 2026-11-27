package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityForgotPasswordBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Floating animation on the envelope illustration
        AnimationHelper.startFloating(binding.ivEnvelopeIllustration, distanceDp = 6f, durationMs = 2400L)

        // Staggered cascade entrance
        val views = listOf(
            binding.ivEnvelopeIllustration,
            binding.layoutEmailField,
            binding.btnSendResetLink,
            binding.btnBackToLogin
        )
        AnimationHelper.animateStaggeredCascade(views, initialDelay = 100L, stepDelay = 60L, translationDistanceDp = 18f)

        binding.btnBack.applyBouncyClick {
            finish()
        }

        binding.btnBackToLogin.applyBouncyClick {
            finish()
        }

        binding.btnSendResetLink.applyBouncyClick {
            val email = binding.etEmail.text.toString().trim()

            if (email.isEmpty()) {
                binding.etEmail.error = "Email address is required"
                binding.etEmail.requestFocus()
                return@applyBouncyClick
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etEmail.error = "Please enter a valid email address"
                binding.etEmail.requestFocus()
                return@applyBouncyClick
            }

            binding.btnSendResetLink.isEnabled = false
            binding.btnSendResetLink.text = "Sending..."

            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    binding.btnSendResetLink.isEnabled = true
                    binding.btnSendResetLink.text = "Send Reset Link"

                    if (task.isSuccessful) {
                        Toast.makeText(this, "Password reset link sent to $email", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, ResetLinkSentActivity::class.java)
                        intent.putExtra("email_address", email)
                        startActivity(intent)
                        finish()
                    } else {
                        val message = task.exception?.localizedMessage
                            ?: "Failed to send reset email. Please try again."
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}
