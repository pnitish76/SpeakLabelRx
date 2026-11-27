package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore
import com.marwadiuniversity.speaklabelrx1.databinding.FragmentHomeBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        startEntranceAnimations()

        // 1. Scan Prescription
        binding.cardScanPrescription.applyBouncyClick {
            startActivity(Intent(requireContext(), ScanPrescriptionActivity::class.java))
        }

        // 2. Scan Medicine
        binding.cardScanMedicine.applyBouncyClick {
            startActivity(Intent(requireContext(), ScanMedicineActivity::class.java))
        }

        // 3. Speak & Ask
        binding.cardSpeakAsk.applyBouncyClick {
            (activity as? MainActivity)?.switchTab(R.id.nav_ai)
        }

        // 4. My Medicines
        binding.cardMyMedicines.applyBouncyClick {
            (activity as? MainActivity)?.switchTab(R.id.nav_medicines)
        }

        // Top Hamburger Menu - Opens Side Plane / Navigation Drawer
        binding.btnMenu.applyBouncyClick {
            (activity as? MainActivity)?.openDrawer()
        }

        // Profile Avatar
        binding.ivUserAvatar.applyBouncyClick {
            (activity as? MainActivity)?.switchTab(R.id.nav_profile)
        }

        updateDynamicViews()
    }

    override fun onResume() {
        super.onResume()
        updateDynamicViews()
    }

    private fun updateDynamicViews() {
        if (_binding == null) return

        // 1. Dynamic Greeting
        val currentUser = FirebaseAuth.getInstance().currentUser
        val displayName = currentUser?.displayName?.ifBlank { null }
            ?: currentUser?.email?.substringBefore("@")?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greetingPrefix = when (hour) {
            in 4..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }

        binding.tvGreeting.text = if (!displayName.isNullOrBlank()) {
            "$greetingPrefix, $displayName! 👋"
        } else {
            "$greetingPrefix! 👋"
        }

        // 2. Today's Reminder Card
        val savedMeds = UserMedicineStore.getMedicines(requireContext())
        val activeMeds = savedMeds.filter { it.isActive && !it.isCompleted }

        if (activeMeds.isNotEmpty()) {
            val topMed = activeMeds.first()
            binding.tvHomeReminderMedName.text = topMed.name
            val reminderTime = topMed.reminderTimes.firstOrNull() ?: SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            binding.tvHomeReminderTime.text = "${topMed.dose} • $reminderTime"

            binding.cardTodayReminder.applyBouncyClick {
                val intent = Intent(requireContext(), ReminderNotificationActivity::class.java).apply {
                    putExtra("med_name", topMed.name)
                    putExtra("dose", topMed.dose)
                }
                startActivity(intent)
            }

            binding.btnReminder.applyBouncyClick {
                val intent = Intent(requireContext(), ReminderNotificationActivity::class.java).apply {
                    putExtra("med_name", topMed.name)
                    putExtra("dose", topMed.dose)
                }
                startActivity(intent)
            }
        } else {
            binding.tvHomeReminderMedName.text = "No Reminders Scheduled"
            binding.tvHomeReminderTime.text = "Tap to add your first medicine"

            binding.cardTodayReminder.applyBouncyClick {
                startActivity(Intent(requireContext(), AddReminderActivity::class.java))
            }

            binding.btnReminder.applyBouncyClick {
                startActivity(Intent(requireContext(), AddReminderActivity::class.java))
            }
        }
    }

    private fun startEntranceAnimations() {
        binding.tvGreeting.alpha = 0f
        binding.tvGreeting.translationY = -20f
        binding.tvGreeting.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(400)
            .setInterpolator(DecelerateInterpolator())
            .start()

        binding.btnReminder.alpha = 0f
        binding.btnReminder.scaleX = 0.8f
        binding.btnReminder.scaleY = 0.8f
        binding.btnReminder.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(400)
            .setInterpolator(DecelerateInterpolator())
            .start()

        binding.ivUserAvatar.alpha = 0f
        binding.ivUserAvatar.scaleX = 0.8f
        binding.ivUserAvatar.scaleY = 0.8f
        binding.ivUserAvatar.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(400)
            .setInterpolator(DecelerateInterpolator())
            .start()

        binding.layoutSearchBar.alpha = 0f
        binding.layoutSearchBar.translationY = 20f
        binding.layoutSearchBar.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(350)
            .setStartDelay(80)
            .setInterpolator(DecelerateInterpolator())
            .start()

        val actionCards = listOf(
            binding.cardScanPrescription,
            binding.cardScanMedicine,
            binding.cardSpeakAsk,
            binding.cardMyMedicines
        )
        AnimationHelper.animateStaggeredCascade(
            views = actionCards,
            initialDelay = 150L,
            stepDelay = 80L,
            translationDistanceDp = 28f
        )

        binding.cardTodayReminder.alpha = 0f
        binding.cardTodayReminder.translationY = 40f
        binding.cardTodayReminder.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(450)
            .setStartDelay(450)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
