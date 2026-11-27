package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityLoginBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private var isPasswordVisible = false
    private var isRememberMeChecked = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Floating animation on 3D capsule logo
        AnimationHelper.startFloating(binding.ivLogo, distanceDp = 6f, durationMs = 2200L)

        // Staggered entrance animation
        startEntranceAnimations()

        binding.btnBack.applyBouncyClick {
            finish()
        }

        // Toggle Password Visibility
        binding.btnPasswordToggle.applyBouncyClick {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                binding.btnPasswordToggle.setImageResource(R.drawable.ic_eye)
            } else {
                binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                binding.btnPasswordToggle.setImageResource(R.drawable.ic_eye_off)
            }
            binding.etPassword.setSelection(binding.etPassword.text.length)
        }

        // Remember Me Toggle
        binding.layoutRememberMe.applyBouncyClick {
            isRememberMeChecked = !isRememberMeChecked
            binding.cbRememberMe.setImageResource(
                if (isRememberMeChecked) R.drawable.ic_checkbox_blue_checked
                else R.drawable.ic_checkbox_gray_unchecked
            )
            AnimationHelper.scalePop(binding.cbRememberMe)
        }

        // Forgot Password
        binding.btnForgotPassword.applyBouncyClick {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Sign In CTA
        binding.btnSignIn.applyBouncyClick {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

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

            if (password.isEmpty()) {
                binding.etPassword.error = "Password is required"
                binding.etPassword.requestFocus()
                return@applyBouncyClick
            }

            // Perform Firebase Sign-In
            binding.btnSignIn.isEnabled = false
            binding.btnSignIn.text = "Signing In..."

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    binding.btnSignIn.isEnabled = true
                    binding.btnSignIn.text = "Sign In"

                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        val displayName = user?.displayName?.ifBlank { null }
                            ?: email.substringBefore("@")

                        Toast.makeText(this, "Signed in successfully! Welcome, $displayName.", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        val errorMessage = task.exception?.localizedMessage
                            ?: "Sign in failed. Please check your credentials."
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
        }

        // Sign Up Link
        binding.btnSignUp.applyBouncyClick {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            binding.etEmail.parent.parent as? android.view.View,
            binding.etPassword.parent.parent as? android.view.View,
            binding.layoutRememberMe.parent as? android.view.View,
            binding.btnSignIn
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 120L,
            stepDelay = 60L,
            translationDistanceDp = 18f
        )
    }
}
