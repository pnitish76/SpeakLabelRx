package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.marwadiuniversity.speaklabelrx1.databinding.ActivitySetNewPasswordBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class SetNewPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetNewPasswordBinding

    private var isNewPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetNewPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPasswordToggles()
        setupValidationListeners()
        setupActions()
        startEntranceAnimations()
    }

    private fun setupPasswordToggles() {
        binding.btnNewPasswordToggle.applyBouncyClick {
            isNewPasswordVisible = !isNewPasswordVisible
            if (isNewPasswordVisible) {
                binding.etNewPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                binding.btnNewPasswordToggle.setImageResource(R.drawable.ic_eye)
            } else {
                binding.etNewPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                binding.btnNewPasswordToggle.setImageResource(R.drawable.ic_eye_off)
            }
            binding.etNewPassword.setSelection(binding.etNewPassword.text?.length ?: 0)
        }

        binding.btnConfirmPasswordToggle.applyBouncyClick {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            if (isConfirmPasswordVisible) {
                binding.etConfirmPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                binding.btnConfirmPasswordToggle.setImageResource(R.drawable.ic_eye)
            } else {
                binding.etConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                binding.btnConfirmPasswordToggle.setImageResource(R.drawable.ic_eye_off)
            }
            binding.etConfirmPassword.setSelection(binding.etConfirmPassword.text?.length ?: 0)
        }
    }

    private fun setupValidationListeners() {
        binding.etNewPassword.doAfterTextChanged { text ->
            val password = text?.toString().orEmpty()
            val hasMinLength = password.length >= 8
            val hasUppercase = password.any { it.isUpperCase() }
            val hasSpecial = password.any { !it.isLetterOrDigit() }

            updateRequirementStatus(binding.ivReqLengthCheck, binding.tvReqLength, hasMinLength)
            updateRequirementStatus(binding.ivReqUppercaseCheck, binding.tvReqUppercase, hasUppercase)
            updateRequirementStatus(binding.ivReqSpecialCheck, binding.tvReqSpecial, hasSpecial)
        }
    }

    private fun updateRequirementStatus(
        icon: android.widget.ImageView,
        label: android.widget.TextView,
        isValid: Boolean
    ) {
        val color = if (isValid) Color.parseColor("#10B981") else Color.parseColor("#94A3B8")
        icon.imageTintList = ColorStateList.valueOf(color)
        label.setTextColor(color)
    }

    private fun setupActions() {
        binding.btnBack.applyBouncyClick {
            finish()
        }

        binding.btnBackToLogin.applyBouncyClick {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        binding.btnResetPassword.applyBouncyClick {
            val pass = binding.etNewPassword.text.toString().trim()
            val confirm = binding.etConfirmPassword.text.toString().trim()

            if (pass.isNotEmpty() && confirm.isNotEmpty() && pass != confirm) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@applyBouncyClick
            }

            // Launch Screen 9: Password Updated
            val intent = Intent(this, PasswordUpdatedActivity::class.java)
            startActivity(intent)
        }
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            binding.layoutBrandHeader,
            binding.tvTitle,
            binding.tvSubtitle,
            binding.layoutInputCards,
            binding.layoutRequirements,
            binding.btnResetPassword,
            binding.btnBackToLogin
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 80L,
            stepDelay = 60L,
            translationDistanceDp = 18f
        )
    }
}
