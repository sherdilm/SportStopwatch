package com.example.sportstopwatch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {

    // === Данные (LiveData для автообновления UI) ===
    private val _timeText = MutableLiveData("00:00.00")
    val timeText: LiveData<String> = _timeText

    // ИСПРАВЛЕНО: используем List<String> вместо MutableList<String>
    private val _laps = MutableLiveData<List<String>>(emptyList())
    val laps: LiveData<List<String>> = _laps

    // === Внутренние переменные ===
    private var timeInMillis = 0
    private var lastLapTime = 0
    private var lastLapTimeForDifference = 0  // Для вычисления отставания
    private var lapCounter = 0
    private var isRunning = false
    private var timerJob: Job? = null

    // === Форматирование времени ===
    private fun formatTime(millis: Int): String {
        return try {
            val minutes = millis / 60000
            val seconds = (millis % 60000) / 1000
            val centiseconds = (millis % 1000) / 10
            String.format("%02d:%02d.%02d", minutes, seconds, centiseconds)
        } catch (e: Exception) {
            e.printStackTrace()
            "00:00.00"
        }
    }

    // === Форматирование времени со знаком (+/-) для отставания ===
    private fun formatDifference(millis: Int): String {
        val sign = if (millis >= 0) "+" else ""
        val absolute = kotlin.math.abs(millis)
        val seconds = absolute / 1000
        val centiseconds = (absolute % 1000) / 10
        return String.format("%s%02d.%02d", sign, seconds, centiseconds)
    }

    // === Запуск секундомера ===
    fun start() {
        try {
            if (isRunning) return
            isRunning = true
            timerJob = viewModelScope.launch {
                val startTime = System.currentTimeMillis() - timeInMillis
                while (isRunning) {
                    timeInMillis = (System.currentTimeMillis() - startTime).toInt()
                    _timeText.postValue(formatTime(timeInMillis))
                    delay(10)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isRunning = false
        }
    }

    // === Пауза ===
    fun pause() {
        try {
            isRunning = false
            timerJob?.cancel()
            timerJob = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // === Сброс ===
    fun reset() {
        try {
            pause()
            timeInMillis = 0
            lastLapTime = 0
            lastLapTimeForDifference = 0
            lapCounter = 0
            _timeText.postValue(formatTime(0))
            _laps.postValue(emptyList())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // === ДОБАВИТЬ КРУГ (ОСОБЫЙ ФОРМАТ + РАБОТАЕТ НА ПАУЗЕ) ===
    fun addLap() {
        // ИСПРАВЛЕНО: проверяем, что было хоть какое-то время (можно добавлять на паузе)
        if (timeInMillis == 0 && lastLapTime == 0) return

        viewModelScope.launch {
            try {
                val currentLapCounter = lapCounter + 1
                val currentTotalTime = timeInMillis

                // Вычисляем время текущего круга
                val currentLapTime = if (lastLapTime == 0) {
                    currentTotalTime
                } else {
                    currentTotalTime - lastLapTime
                }

                // Вычисляем разницу с предыдущим кругом (отставание/ускорение)
                val difference = if (lastLapTimeForDifference > 0) {
                    currentLapTime - lastLapTimeForDifference
                } else {
                    0
                }

                val currentLapFormatted = formatTime(currentLapTime)
                val totalTimeFormatted = formatTime(currentTotalTime)

                // ОСОБЫЙ ФОРМАТ КРУГА
                val lapText = when {
                    lapCounter == 0 -> {
                        "🏁 Круг №$currentLapCounter: $currentLapFormatted (всего $totalTimeFormatted)"
                    }
                    difference > 0 -> {
                        "⏱️ Круг №$currentLapCounter: $currentLapFormatted (всего $totalTimeFormatted, медленнее на ${formatTime(difference)})"
                    }
                    difference < 0 -> {
                        "⚡ Круг №$currentLapCounter: $currentLapFormatted (всего $totalTimeFormatted, быстрее на ${formatTime(-difference)})"
                    }
                    else -> {
                        "🔄 Круг №$currentLapCounter: $currentLapFormatted (всего $totalTimeFormatted)"
                    }
                }

                // Обновляем список кругов
                val currentList = _laps.value?.toMutableList() ?: mutableListOf()
                currentList.add(0, lapText)
                _laps.postValue(currentList.toList())

                // Обновляем счётчики
                lapCounter = currentLapCounter
                lastLapTime = currentTotalTime
                lastLapTimeForDifference = currentLapTime

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // === Очистить все круги ===
    fun clearLaps() {
        try {
            lapCounter = 0
            lastLapTime = 0
            lastLapTimeForDifference = 0
            _laps.postValue(emptyList())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}