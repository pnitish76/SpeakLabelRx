package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityRegisterBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false
    private var isTermsAgreed = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Floating animation on 3D capsule logo
        AnimationHelper.startFloating(binding.ivLogo, distanceDp = 6f, durationMs = 2200L)

        // Staggered cascade entrance
        startEntranceAnimations()

        binding.btnBack.applyBouncyClick {
            finish()
        }

        // Photo Picker
        binding.layoutPhotoPicker.applyBouncyClick {
            AnimationHelper.scalePop(binding.ivAvatarPicker)
            Toast.makeText(this, "Profile photo picker opened", Toast.LENGTH_SHORT).show()
        }

        // Password visibility toggles
        binding.btnPasswordToggle.applyBouncyClick {
            isPasswordVisible = !isPasswordVisible
            binding.etPassword.transformationMethod = if (isPasswordVisible) {
                binding.btnPasswordToggle.setImageResource(R.drawable.ic_eye)
                HideReturnsTransformationMethod.getInstance()
            } else {
                binding.btnPasswordToggle.setImageResource(R.drawable.ic_eye_off)
                PasswordTransformationMethod.getInstance()
            }
            binding.etPassword.setSelection(binding.etPassword.text.length)
        }

        binding.btnConfirmPasswordToggle.applyBouncyClick {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            binding.etConfirmPassword.transformationMethod = if (isConfirmPasswordVisible) {
                binding.btnConfirmPasswordToggle.setImageResource(R.drawable.ic_eye)
                HideReturnsTransformationMethod.getInstance()
            } else {
                binding.btnConfirmPasswordToggle.setImageResource(R.drawable.ic_eye_off)
                PasswordTransformationMethod.getInstance()
            }
            binding.etConfirmPassword.setSelection(binding.etConfirmPassword.text.length)
        }

        // Terms Checkbox Toggle
        binding.layoutTerms.applyBouncyClick {
            isTermsAgreed = !isTermsAgreed
            binding.cbTerms.setImageResource(
                if (isTermsAgreed) R.drawable.ic_checkbox_blue_checked
                else R.drawable.ic_checkbox_gray_unchecked
            )
            AnimationHelper.scalePop(binding.cbTerms)
        }

        // Create Account CTA
        binding.btnCreateAccount.applyBouncyClick {
            val fullName = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            if (fullName.isEmpty()) {
                binding.etFullName.error = "Full name is required"
                binding.etFullName.requestFocus()
                return@applyBouncyClick
            }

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

            if (password.length < 6) {
                binding.etPassword.error = "Password must be at least 6 characters"
                binding.etPassword.requestFocus()
                return@applyBouncyClick
            }

            if (password != confirmPassword) {
                binding.etConfirmPassword.error = "Passwords do not match"
                binding.etConfirmPassword.requestFocus()
                return@applyBouncyClick
            }

            if (!isTermsAgreed) {
                Toast.makeText(this, "Please agree to the Terms & Conditions to proceed.", Toast.LENGTH_SHORT).show()
                return@applyBouncyClick
            }

            // Perform Firebase Registration
            binding.btnCreateAccount.isEnabled = false
            binding.btnCreateAccount.text = "Creating Account..."

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName)
                            .build()

                        user?.updateProfile(profileUpdates)?.addOnCompleteListener {
                            onRegistrationSuccess(fullName)
                        } ?: onRegistrationSuccess(fullName)
                    } else {
                        binding.btnCreateAccount.isEnabled = true
                        binding.btnCreateAccount.text = "Create Account"
                        val errorMessage = task.exception?.localizedMessage ?: "Registration failed. Please try again."
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
        }

        // Already have an account -> Sign In
        binding.btnSignIn.applyBouncyClick {
            finish()
        }
    }

    private fun onRegistrationSuccess(userName: String) {
        binding.btnCreateAccount.isEnabled = true
        binding.btnCreateAccount.text = "Create Account"
        Toast.makeText(this, "Account created successfully! Welcome, $userName.", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            binding.layoutPhotoPicker,
            binding.etFullName.parent.parent as? android.view.View,
            binding.etEmail.parent.parent as? android.view.View,
            binding.etPassword.parent.parent as? android.view.View,
            binding.etConfirmPassword.parent.parent as? android.view.View,
            binding.layoutTerms,
            binding.btnCreateAccount
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 100L,
            stepDelay = 55L,
            translationDistanceDp = 16f
        )
    }
}
