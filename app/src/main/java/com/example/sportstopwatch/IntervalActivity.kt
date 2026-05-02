package com.example.sportstopwatch

import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import kotlin.coroutines.CoroutineContext

class IntervalActivity : AppCompatActivity(), CoroutineScope {

    private lateinit var job: Job
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job

    private lateinit var etWork: EditText
    private lateinit var etRest: EditText
    private lateinit var etRounds: EditText
    private lateinit var tvState: TextView
    private lateinit var tvTimer: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button

    private var currentJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interval)
        job = Job()

        etWork = findViewById(R.id.etWork)
        etRest = findViewById(R.id.etRest)
        etRounds = findViewById(R.id.etRounds)
        tvState = findViewById(R.id.tvState)
        tvTimer = findViewById(R.id.tvTimer)
        btnStart = findViewById(R.id.btnStartInterval)
        btnStop = findViewById(R.id.btnStopInterval)

        btnStart.setOnClickListener { startInterval() }
        btnStop.setOnClickListener { stopInterval() }
    }

    private fun startInterval() {
        val work = etWork.text.toString().toIntOrNull() ?: 30
        val rest = etRest.text.toString().toIntOrNull() ?: 15
        val rounds = etRounds.text.toString().toIntOrNull() ?: 8

        if (work <= 0 || rest <= 0 || rounds <= 0) {
            Toast.makeText(this, "Введите положительные числа", Toast.LENGTH_SHORT).show()
            return
        }

        stopInterval()

        currentJob = launch {
            for (round in 1..rounds) {
                // Фаза работы
                tvState.text = "Работа (раунд $round/$rounds)"
                if (!countdown(work)) break

                // Фаза отдыха (кроме последнего раунда)
                if (round < rounds) {
                    tvState.text = "Отдых"
                    if (!countdown(rest)) break
                }
            }
            tvState.text = "Тренировка завершена!"
            tvTimer.text = "00:00"
            playSound()
        }
    }

    private suspend fun countdown(seconds: Int): Boolean {
        for (i in seconds downTo 0) {
            tvTimer.text = String.format("%02d:%02d", i / 60, i % 60)
            if (i == 3 || i == 2 || i == 1) {
                // Короткий звук за 3 секунды
                playSound()
            }
            delay(1000)
        }
        return true
    }

    private fun stopInterval() {
        currentJob?.cancel()
        currentJob = null
        tvState.text = "Остановлено"
        tvTimer.text = "00:00"
    }

    private fun playSound() {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(this, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            mediaPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}