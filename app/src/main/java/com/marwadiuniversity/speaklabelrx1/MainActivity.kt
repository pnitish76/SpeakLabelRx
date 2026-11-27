package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityMainBinding
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure window fits system bars (NOT full screen)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pre-initialize TTS
        TtsManager.init(this)

        // Default screen or selected tab from intent
        if (savedInstanceState == null) {
            val initialTab = intent.getIntExtra("select_tab", R.id.nav_home)
            if (initialTab != R.id.nav_home) {
                switchTab(initialTab)
            } else {
                loadFragment(HomeFragment())
            }
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_medicines -> {
                    loadFragment(MyMedicinesFragment())
                    true
                }
                R.id.nav_ai -> {
                    loadFragment(AiAssistantFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        setupSideDrawer()
        updateDrawerUserInfo()

        // Handle back press to close drawer if open
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val targetTab = intent.getIntExtra("select_tab", R.id.nav_home)
        switchTab(targetTab)
    }

    private fun setupSideDrawer() {
        binding.sideDrawer.btnCloseDrawer.applyBouncyClick {
            closeDrawer()
        }

        binding.sideDrawer.drawerItemHome.applyBouncyClick {
            closeDrawer()
            switchTab(R.id.nav_home)
        }

        binding.sideDrawer.drawerItemMedicines.applyBouncyClick {
            closeDrawer()
            switchTab(R.id.nav_medicines)
        }

        binding.sideDrawer.drawerItemReminders.applyBouncyClick {
            closeDrawer()
            startActivity(Intent(this, AddReminderActivity::class.java))
        }

        binding.sideDrawer.drawerItemScanPrescription.applyBouncyClick {
            closeDrawer()
            startActivity(Intent(this, ScanPrescriptionActivity::class.java))
        }

        binding.sideDrawer.drawerItemScanMedicine.applyBouncyClick {
            closeDrawer()
            startActivity(Intent(this, ScanMedicineActivity::class.java))
        }

        binding.sideDrawer.drawerItemHistory.applyBouncyClick {
            closeDrawer()
            startActivity(Intent(this, PrescriptionResultsActivity::class.java))
        }

        binding.sideDrawer.drawerItemAiAssistant.applyBouncyClick {
            closeDrawer()
            switchTab(R.id.nav_ai)
        }

        binding.sideDrawer.drawerItemHealthTips.applyBouncyClick {
            closeDrawer()
            startActivity(Intent(this, HealthTipsActivity::class.java))
        }

        binding.sideDrawer.drawerItemLanguageVoice.applyBouncyClick {
            closeDrawer()
            startActivity(Intent(this, LanguageVoiceActivity::class.java))
        }

        binding.sideDrawer.drawerItemProfile.applyBouncyClick {
            closeDrawer()
            switchTab(R.id.nav_profile)
        }

        binding.sideDrawer.drawerItemAboutDeveloper.applyBouncyClick {
            closeDrawer()
            startActivity(Intent(this, AboutDeveloperActivity::class.java))
        }

        binding.sideDrawer.drawerItemLogout.applyBouncyClick {
            closeDrawer()
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out from SpeakLabel RX?")
                .setPositiveButton("Logout") { _, _ ->
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        updateDrawerUserInfo()
    }

    private fun updateDrawerUserInfo() {
        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val name = user.displayName?.ifBlank { null }
                ?: user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
                ?: "SpeakLabel User"
            binding.sideDrawer.tvDrawerUserName.text = name
            binding.sideDrawer.tvDrawerUserEmail.text = user.email ?: ""
        } else {
            binding.sideDrawer.tvDrawerUserName.text = "SpeakLabel User"
            binding.sideDrawer.tvDrawerUserEmail.text = ""
        }
    }

    fun openDrawer() {
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    fun closeDrawer() {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
    }

    fun switchTab(menuId: Int) {
        binding.bottomNavigation.selectedItemId = menuId
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}