package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.marwadiuniversity.speaklabelrx1.databinding.FragmentProfileBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Subtle breathing pulse on the avatar halo ring
        AnimationHelper.startPulse(binding.avatarHaloLayout, targetScale = 1.05f, durationMs = 1200L)

        // Bind logged-in Firebase user info
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val displayName = currentUser.displayName?.ifBlank { null }
            val fallbackName = currentUser.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
            binding.tvUserName.text = displayName ?: fallbackName ?: "SpeakLabel User"
            binding.tvUserEmail.text = currentUser.email ?: ""
        }

        startEntranceAnimations()

        binding.btnTopSettings.applyBouncyClick {
            AnimationHelper.shake(binding.btnTopSettings)
            Toast.makeText(requireContext(), "SpeakLabel RX Settings: Version 1.0.0", Toast.LENGTH_SHORT).show()
        }

        // 1. My Medicines
        binding.menuMyMedicines.applyBouncyClick {
            (activity as? MainActivity)?.switchTab(R.id.nav_medicines)
        }

        // 2. Reminders
        binding.menuReminders.applyBouncyClick {
            startActivity(Intent(requireContext(), AddReminderActivity::class.java))
        }

        // 3. Prescription History
        binding.menuPrescriptionHistory.applyBouncyClick {
            startActivity(Intent(requireContext(), PrescriptionResultsActivity::class.java))
        }

        // 4. AI Assistant
        binding.menuAiAssistant.applyBouncyClick {
            (activity as? MainActivity)?.switchTab(R.id.nav_ai)
        }

        // 5. Language & Voice
        binding.menuLanguageVoice.applyBouncyClick {
            startActivity(Intent(requireContext(), LanguageVoiceActivity::class.java))
        }

        // 6. Settings
        binding.menuSettings.applyBouncyClick {
            AlertDialog.Builder(requireContext())
                .setTitle("Settings")
                .setItems(arrayOf("Speech & Voice Settings", "App Version (1.0.0)")) { _, which ->
                    when (which) {
                        0 -> startActivity(Intent(requireContext(), LanguageVoiceActivity::class.java))
                        1 -> Toast.makeText(requireContext(), "SpeakLabel RX v1.0.0 (Production)", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Close", null)
                .show()
        }

        // 7. Help & Support
        binding.menuHelp.applyBouncyClick {
            Toast.makeText(requireContext(), "SpeakLabel RX 24/7 Support: support@speaklabelrx.com", Toast.LENGTH_LONG).show()
        }

        // 8. About
        binding.menuAbout.applyBouncyClick {
            AlertDialog.Builder(requireContext())
                .setTitle("About SpeakLabel RX")
                .setMessage("SpeakLabel RX\nScan • Read • Understand • Remind\nYour AI-Powered Medicine Assistant\n\n'Medication Made Simple for Everyone'")
                .setPositiveButton("OK", null)
                .show()
        }

        // 9. About Developer
        binding.menuAboutDeveloper.applyBouncyClick {
            startActivity(Intent(requireContext(), AboutDeveloperActivity::class.java))
        }

        // 10. Logout
        binding.menuLogout.applyBouncyClick {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out from SpeakLabel RX?")
                .setPositiveButton("Logout") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun startEntranceAnimations() {
        val menuRows = listOf(
            binding.menuMyMedicines,
            binding.menuReminders,
            binding.menuPrescriptionHistory,
            binding.menuAiAssistant,
            binding.menuLanguageVoice,
            binding.menuSettings,
            binding.menuHelp,
            binding.menuAbout,
            binding.menuAboutDeveloper,
            binding.menuLogout
        )
        AnimationHelper.animateStaggeredCascade(
            views = menuRows,
            initialDelay = 100L,
            stepDelay = 50L,
            translationDistanceDp = 18f
        )
    }

    override fun onResume() {
        super.onResume()
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null && _binding != null) {
            val displayName = currentUser.displayName?.ifBlank { null }
            val fallbackName = currentUser.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
            binding.tvUserName.text = displayName ?: fallbackName ?: "SpeakLabel User"
            binding.tvUserEmail.text = currentUser.email ?: ""
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
