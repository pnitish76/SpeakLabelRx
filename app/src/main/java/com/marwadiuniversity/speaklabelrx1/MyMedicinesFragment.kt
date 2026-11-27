package com.marwadiuniversity.speaklabelrx1

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.marwadiuniversity.speaklabelrx1.data.Medicine
import com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore
import com.marwadiuniversity.speaklabelrx1.databinding.FragmentMyMedicinesBinding
import com.marwadiuniversity.speaklabelrx1.databinding.ItemMedicineCardBinding
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick

class MyMedicinesFragment : Fragment() {

    private var _binding: FragmentMyMedicinesBinding? = null
    private val binding get() = _binding!!
    private var currentFilter = "All"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyMedicinesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.applyBouncyClick {
            (activity as? MainActivity)?.switchTab(R.id.nav_home)
        }

        binding.btnNotificationBell.applyBouncyClick {
            AnimationHelper.shake(binding.btnNotificationBell)
            val count = UserMedicineStore.getMedicines(requireContext()).count { it.isActive && !it.isCompleted }
            val msg = if (count > 0) "You have $count active medicine reminder(s)" else "No active reminders"
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        setupTabs()

        binding.btnAddMedicine.applyBouncyClick {
            startActivity(Intent(requireContext(), AddReminderActivity::class.java))
        }

        loadMedicines()
    }

    override fun onResume() {
        super.onResume()
        loadMedicines()
    }

    private fun loadMedicines() {
        if (_binding == null) return
        val allMedicines = UserMedicineStore.getMedicines(requireContext())
        val filtered = when (currentFilter) {
            "Active" -> allMedicines.filter { it.isActive && !it.isCompleted }
            "Completed" -> allMedicines.filter { it.isCompleted }
            else -> allMedicines
        }

        binding.containerMedicines.removeAllViews()

        if (filtered.isEmpty()) {
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.layoutEmptyState.alpha = 0f
            binding.layoutEmptyState.animate().alpha(1f).setDuration(250).start()
        } else {
            binding.layoutEmptyState.visibility = View.GONE
            val cardViews = mutableListOf<View>()

            for (med in filtered) {
                val cardBinding = ItemMedicineCardBinding.inflate(layoutInflater, binding.containerMedicines, false)

                cardBinding.tvCardMedicineName.text = med.name
                val doseInfo = if (med.instructions.isNotBlank()) "${med.dose} – ${med.instructions}" else "${med.dose} – ${med.frequency}"
                cardBinding.tvCardMedicineDose.text = doseInfo
                val timesStr = if (med.reminderTimes.isNotEmpty()) "⏰ ${med.reminderTimes.joinToString(", ")}" else "Active"
                val durationStr = if (med.duration.isNotBlank()) "Course: ${med.duration}" else "Ongoing"
                cardBinding.tvCardMedicineDuration.text = "$durationStr  •  $timesStr"

                cardBinding.ivCardReminderIcon.applyBouncyClick {
                    AnimationHelper.shake(cardBinding.ivCardReminderIcon)
                    val intent = Intent(requireContext(), ReminderNotificationActivity::class.java).apply {
                        putExtra("med_name", med.name)
                        putExtra("dose", "${med.dose} • ${med.instructions}")
                    }
                    startActivity(intent)
                }

                cardBinding.cardMedicine.applyBouncyClick {
                    openDetails(med)
                }

                cardBinding.btnDeleteMedicine.applyBouncyClick {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Remove Medicine")
                        .setMessage("Are you sure you want to remove '${med.name}' from My Medicines?")
                        .setPositiveButton("Remove") { _, _ ->
                            UserMedicineStore.removeMedicine(requireContext(), med.id)
                            Toast.makeText(requireContext(), "${med.name} removed", Toast.LENGTH_SHORT).show()
                            loadMedicines()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }

                binding.containerMedicines.addView(cardBinding.root)
                cardViews.add(cardBinding.root)
            }

            AnimationHelper.animateStaggeredCascade(
                views = cardViews,
                initialDelay = 80L,
                stepDelay = 60L,
                translationDistanceDp = 20f
            )
        }
    }

    private fun openDetails(med: Medicine) {
        val intent = Intent(requireContext(), MedicineDetailsActivity::class.java).apply {
            putExtra("med_name", med.name)
            putExtra("brand", med.brand)
            putExtra("dose", med.dose)
            putExtra("form", med.form)
            putExtra("manufacturer", med.manufacturer)
            putExtra("batch_no", med.batchNo)
            putExtra("expiry_date", med.expiryDate)
            putExtra("uses", med.uses)
            putExtra("general_dose", med.generalDose)
            putExtra("instructions", med.instructions)
        }
        startActivity(intent)
    }

    private fun setupTabs() {
        val tabs = listOf(binding.tabAll, binding.tabActive, binding.tabCompleted)
        fun selectTab(selected: TextView, mode: String) {
            currentFilter = mode
            tabs.forEach {
                it.setBackgroundResource(R.drawable.bg_tab_unselected)
                it.setTextColor(android.graphics.Color.parseColor("#4A6999"))
                it.setTypeface(null, android.graphics.Typeface.NORMAL)
            }
            selected.setBackgroundResource(R.drawable.bg_tab_selected)
            selected.setTextColor(requireContext().getColor(R.color.white))
            selected.setTypeface(null, android.graphics.Typeface.BOLD)
            AnimationHelper.scalePop(selected)

            loadMedicines()
        }

        binding.tabAll.applyBouncyClick { selectTab(binding.tabAll, "All") }
        binding.tabActive.applyBouncyClick { selectTab(binding.tabActive, "Active") }
        binding.tabCompleted.applyBouncyClick { selectTab(binding.tabCompleted, "Completed") }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
