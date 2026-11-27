package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityPasswordUpdatedBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class PasswordUpdatedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPasswordUpdatedBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPasswordUpdatedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Scale pop entrance on large checkmark
        AnimationHelper.scalePop(binding.ivSuccessCheck)

        // Staggered cascade animation
        val views = listOf(
            binding.layoutBrandHeader,
            binding.tvTitle,
            binding.tvSubtitle,
            binding.btnGoToLogin
        )
        AnimationHelper.animateStaggeredCascade(
            views = views,
            initialDelay = 120L,
            stepDelay = 70L,
            translationDistanceDp = 18f
        )

        binding.btnBack.applyBouncyClick {
            navigateToLogin()
        }

        binding.btnGoToLogin.applyBouncyClick {
            navigateToLogin()
        }

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToLogin()
            }
        })
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }
}
