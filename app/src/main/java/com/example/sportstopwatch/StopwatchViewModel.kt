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

    private val _laps = MutableLiveData<MutableList<String>>(mutableListOf())
    val laps: LiveData<MutableList<String>> = _laps

    // === Внутренние переменные ===
    private var timeInMillis = 0
    private var lastLapTime = 0
    private var lapCounter = 0
    private var isRunning = false
    private var timerJob: Job? = null

    // === Форматирование времени ===
    private fun formatTime(millis: Int): String {
        val minutes = millis / 60000
        val seconds = (millis % 60000) / 1000
        val centiseconds = (millis % 1000) / 10
        return String.format("%02d:%02d.%02d", minutes, seconds, centiseconds)
    }

    // === Запуск секундомера ===
    fun start() {
        if (isRunning) return
        isRunning = true
        timerJob = viewModelScope.launch {
            val startTime = System.currentTimeMillis() - timeInMillis
            while (isRunning) {
                timeInMillis = (System.currentTimeMillis() - startTime).toInt()
                _timeText.postValue(formatTime(timeInMillis))  // postValue вместо value
                delay(10)
            }
        }
    }

    // === Пауза ===
    fun pause() {
        isRunning = false
        timerJob?.cancel()
        timerJob = null
    }

    // === Сброс ===
    fun reset() {
        pause()
        timeInMillis = 0
        lastLapTime = 0
        lapCounter = 0
        _timeText.postValue(formatTime(0))
        _laps.postValue(mutableListOf())
    }

    // === ДОБАВИТЬ КРУГ (ИСПРАВЛЕНА ПОТОКОБЕЗОПАСНАЯ ВЕРСИЯ) ===
    fun addLap() {
        // Делаем всю работу в отдельном потоке, чтобы не блокировать UI
        viewModelScope.launch {
            // Проверяем, запущен ли секундомер
            if (!isRunning) {
                return@launch
            }

            val currentLapCounter = lapCounter + 1
            val currentTotalTime = timeInMillis

            // Вычисляем время круга
            val lapTime = if (lastLapTime == 0) {
                currentTotalTime
            } else {
                currentTotalTime - lastLapTime
            }

            val lapTimeFormatted = formatTime(lapTime)
            val totalTimeFormatted = formatTime(currentTotalTime)
            val lapText = "Круг $currentLapCounter: $lapTimeFormatted (всего $totalTimeFormatted)"

            // БЕЗОПАСНОЕ обновление списка
            val currentList = _laps.value?.toMutableList() ?: mutableListOf()
            currentList.add(0, lapText)
            _laps.postValue(currentList)  // postValue вместо value

            // Обновляем счётчики
            lapCounter = currentLapCounter
            lastLapTime = currentTotalTime
        }
    }

    // === Очистить все круги ===
    fun clearLaps() {
        viewModelScope.launch {
            lapCounter = 0
            lastLapTime = 0
            _laps.postValue(mutableListOf())
        }
    }
}