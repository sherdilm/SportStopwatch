package com.example.sportstopwatch

import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var historyHelper: HistoryHelper
    private lateinit var listViewHistory: ListView
    private lateinit var btnClearHistory: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        historyHelper = HistoryHelper(this)
        listViewHistory = findViewById(R.id.listViewHistory)
        btnClearHistory = findViewById(R.id.btnClearHistory)

        loadHistory()

        btnClearHistory.setOnClickListener {
            historyHelper.clearHistory()
            loadHistory()
            Toast.makeText(this, "История очищена", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadHistory() {
        val trainings = historyHelper.getAllTrainings()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, trainings)
        listViewHistory.adapter = adapter
    }
}