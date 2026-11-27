package com.marwadiuniversity.speaklabelrx1.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object UserMedicineStore {
    private const val PREFS_NAME = "user_medicines_pref"
    private const val KEY_MEDS = "saved_medicines_json"

    fun getMedicines(context: Context): List<Medicine> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = prefs.getString(KEY_MEDS, null) ?: return emptyList()
        val list = mutableListOf<Medicine>()
        try {
            val arr = JSONArray(jsonString)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val reminderTimesArray = obj.optJSONArray("reminderTimes")
                val reminderList = mutableListOf<String>()
                if (reminderTimesArray != null) {
                    for (r in 0 until reminderTimesArray.length()) {
                        reminderList.add(reminderTimesArray.getString(r))
                    }
                }
                list.add(
                    Medicine(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        name = obj.optString("name", "Medicine"),
                        brand = obj.optString("brand", ""),
                        dose = obj.optString("dose", "1 tablet"),
                        frequency = obj.optString("frequency", "Once daily"),
                        duration = obj.optString("duration", "5 days"),
                        instructions = obj.optString("instructions", "After food"),
                        manufacturer = obj.optString("manufacturer", "Pharma Ltd."),
                        batchNo = obj.optString("batchNo", "A1001"),
                        expiryDate = obj.optString("expiryDate", "Dec 2027"),
                        form = obj.optString("form", "Tablet"),
                        uses = obj.optString("uses", "General health support"),
                        generalDose = obj.optString("generalDose", "As directed"),
                        iconColor = obj.optString("iconColor", "blue"),
                        isActive = obj.optBoolean("isActive", true),
                        isCompleted = obj.optBoolean("isCompleted", false),
                        reminderTimes = if (reminderList.isNotEmpty()) reminderList else listOf("08:00 AM", "08:00 PM")
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun addMedicine(context: Context, med: Medicine) {
        val current = getMedicines(context).toMutableList()
        current.removeAll { it.name.equals(med.name, ignoreCase = true) || (it.brand.isNotBlank() && it.brand.equals(med.brand, ignoreCase = true)) }
        current.add(0, med)
        saveMedicines(context, current)
    }

    fun addMedicines(context: Context, meds: List<Medicine>) {
        val current = getMedicines(context).toMutableList()
        for (med in meds) {
            current.removeAll { it.name.equals(med.name, ignoreCase = true) || (it.brand.isNotBlank() && it.brand.equals(med.brand, ignoreCase = true)) }
            current.add(0, med)
        }
        saveMedicines(context, current)
    }

    fun removeMedicine(context: Context, id: String) {
        val current = getMedicines(context).toMutableList()
        current.removeAll { it.id == id }
        saveMedicines(context, current)
    }

    fun updateMedicine(context: Context, med: Medicine) {
        val current = getMedicines(context).toMutableList()
        val index = current.indexOfFirst { it.id == med.id }
        if (index != -1) {
            current[index] = med
            saveMedicines(context, current)
        } else {
            addMedicine(context, med)
        }
    }

    fun recordDoseTaken(context: Context, medName: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val timestamp = java.text.SimpleDateFormat("dd MMM yyyy, h:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        val logEntry = "$medName - Taken at $timestamp"
        
        val currentLogs = prefs.getString("dose_taken_history", "") ?: ""
        val updatedLogs = if (currentLogs.isBlank()) logEntry else "$logEntry\n$currentLogs"
        prefs.edit().putString("dose_taken_history", updatedLogs).apply()
    }

    fun clearAll(context: Context) {
        saveMedicines(context, emptyList())
    }

    private fun saveMedicines(context: Context, list: List<Medicine>) {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("brand", item.brand)
                put("dose", item.dose)
                put("frequency", item.frequency)
                put("duration", item.duration)
                put("instructions", item.instructions)
                put("manufacturer", item.manufacturer)
                put("batchNo", item.batchNo)
                put("expiryDate", item.expiryDate)
                put("form", item.form)
                put("uses", item.uses)
                put("generalDose", item.generalDose)
                put("iconColor", item.iconColor)
                put("isActive", item.isActive)
                put("isCompleted", item.isCompleted)

                val reminderArr = JSONArray()
                for (time in item.reminderTimes) {
                    reminderArr.put(time)
                }
                put("reminderTimes", reminderArr)
            }
            arr.put(obj)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_MEDS, arr.toString()).apply()
    }
}
