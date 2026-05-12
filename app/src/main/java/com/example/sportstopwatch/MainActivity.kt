package com.example.sportstopwatch

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: StopwatchViewModel
    private lateinit var lapAdapter: LapAdapter
    private lateinit var rvLaps: RecyclerView
    private lateinit var tvLapCount: TextView  // ← ДОБАВЛЕНО
    private lateinit var historyHelper: HistoryHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Создаём ViewModel
        viewModel = ViewModelProvider(this)[StopwatchViewModel::class.java]

        // Инициализация HistoryHelper
        historyHelper = HistoryHelper(this)

        // Находим кнопки
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnPause = findViewById<Button>(R.id.btnPause)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnLap = findViewById<Button>(R.id.btnLap)
        val btnClearLaps = findViewById<Button>(R.id.btnClearLaps)
        val btnOpenInterval = findViewById<Button>(R.id.btnOpenInterval)
        val btnOpenHistory = findViewById<Button>(R.id.btnOpenHistory)

        // Находим TextView с временем и счётчиком кругов
        val tvTime = findViewById<TextView>(R.id.tvTime)
        tvLapCount = findViewById(R.id.tvLapCount)  // ← ДОБАВЛЕНО

        // Настраиваем RecyclerView для кругов
        rvLaps = findViewById(R.id.rvLaps)
        rvLaps.layoutManager = LinearLayoutManager(this)
        lapAdapter = LapAdapter(emptyList())
        rvLaps.adapter = lapAdapter

        // === Наблюдаем за изменением времени ===
        viewModel.timeText.observe(this) { time ->
            tvTime.text = time
        }

        // === Наблюдаем за изменением списка кругов (ОБНОВЛЕНО) ===
        viewModel.laps.observe(this) { lapsList ->
            lapAdapter.updateLaps(lapsList)
            tvLapCount.text = "Кругов: ${lapsList.size}"  // ← ДОБАВЛЕНО
        }

        // === Обработчики кнопок ===
        btnStart.setOnClickListener {
            viewModel.start()
            Toast.makeText(this, "Старт", Toast.LENGTH_SHORT).show()
        }

        btnPause.setOnClickListener {
            viewModel.pause()
            Toast.makeText(this, "Пауза", Toast.LENGTH_SHORT).show()
        }

        // Кнопка Сброс с сохранением истории
        btnReset.setOnClickListener {
            val currentTime = tvTime.text.toString()
            val lapsCount = viewModel.laps.value?.size ?: 0

            if (currentTime != "00:00.00" || lapsCount > 0) {
                historyHelper.saveTraining(currentTime, lapsCount, "Обычный")
                Toast.makeText(this, "Тренировка сохранена!", Toast.LENGTH_SHORT).show()
            }

            viewModel.reset()
        }

        btnLap.setOnClickListener {
            viewModel.addLap()
            Toast.makeText(this, "Круг записан", Toast.LENGTH_SHORT).show()
        }

        btnClearLaps.setOnClickListener {
            viewModel.clearLaps()
            Toast.makeText(this, "Круги очищены", Toast.LENGTH_SHORT).show()
        }

        btnOpenInterval.setOnClickListener {
            val intent = Intent(this, IntervalActivity::class.java)
            startActivity(intent)
        }

        btnOpenHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }
    }
}