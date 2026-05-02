package com.example.sportstopwatch

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

class HistoryHelper(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("history", Context.MODE_PRIVATE)

    fun saveTraining(totalTime: String, laps: Int, type: String) {
        val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
        val id = System.currentTimeMillis()
        prefs.edit().putString("training_$id", "$date | $type | $totalTime | $laps кругов").apply()
    }

    fun getAllTrainings(): List<String> {
        val trainings = mutableListOf<String>()
        val all = prefs.all
        for (key in all.keys.sortedDescending()) {
            if (key.startsWith("training_")) {
                val value = all[key] as? String
                if (value != null) trainings.add(value)
            }
        }
        return trainings
    }

    fun clearHistory() {
        val editor = prefs.edit()
        for (key in prefs.all.keys) {
            if (key.startsWith("training_")) editor.remove(key)
        }
        editor.apply()
    }
}