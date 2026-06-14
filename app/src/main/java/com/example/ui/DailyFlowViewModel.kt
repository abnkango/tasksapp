package com.example.ui

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Task
import com.example.data.TaskDatabase
import com.example.data.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DailyFlowViewModel(
    application: Application,
    private val repository: TaskRepository
) : AndroidViewModel(application) {

    // Tasks State
    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedTask = MutableStateFlow<Task?>(null)
    val selectedTask: StateFlow<Task?> = _selectedTask.asStateFlow()

    // Pomodoro Timer State
    private val _presetMinutes = MutableStateFlow(25)
    val presetMinutes: StateFlow<Int> = _presetMinutes.asStateFlow()

    private val _timeLeftSeconds = MutableStateFlow(25 * 60)
    val timeLeftSeconds: StateFlow<Int> = _timeLeftSeconds.asStateFlow()

    private val _maxDurationSeconds = MutableStateFlow(25 * 60)
    val maxDurationSeconds: StateFlow<Int> = _maxDurationSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _timerCompletedTrigger = MutableStateFlow(false)
    val timerCompletedTrigger: StateFlow<Boolean> = _timerCompletedTrigger.asStateFlow()

    private var timerJob: Job? = null

    // Sound/Feedback states
    var isSoundEnabled = true
    var isVibrationEnabled = true

    fun setPresetMinutes(minutes: Int) {
        if (_isTimerRunning.value) {
            pauseTimer()
        }
        _presetMinutes.value = minutes
        _timeLeftSeconds.value = minutes * 60
        _maxDurationSeconds.value = minutes * 60
    }

    fun selectTask(task: Task?) {
        _selectedTask.value = task
    }

    fun startTimer() {
        if (_isTimerRunning.value) return

        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_timeLeftSeconds.value > 0) {
                delay(1000L)
                _timeLeftSeconds.value--
            }
            onTimerFinished()
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _isTimerRunning.value = false
    }

    fun resetTimer() {
        pauseTimer()
        _timeLeftSeconds.value = _presetMinutes.value * 60
    }

    private fun onTimerFinished() {
        _isTimerRunning.value = false
        _timerCompletedTrigger.value = true

        // Play Beep Tone
        if (isSoundEnabled) {
            try {
                val toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
                toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 300)
            } catch (e: Exception) {
                Log.e("DailyFlowViewModel", "Error playing notification audio: ${e.message}")
            }
        }

        // Vibrate
        if (isVibrationEnabled) {
            try {
                val context = getApplication<Application>().applicationContext
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    vibratorManager?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }

                vibrator?.let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        it.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(500)
                    }
                }
            } catch (e: Exception) {
                Log.e("DailyFlowViewModel", "Error trigger vibration feedback: ${e.message}")
            }
        }

        // Increment Selected Task Pomodoros
        val currentSelected = _selectedTask.value
        if (currentSelected != null) {
            viewModelScope.launch {
                repository.incrementPomodoroDone(currentSelected.id)
                // Reload task to keep the selected model fresh
                _selectedTask.value = currentSelected.copy(
                    pomodorosDone = currentSelected.pomodorosDone + 1
                )
            }
        }
    }

    fun dismissCompletedTrigger() {
        _timerCompletedTrigger.value = false
    }

    // Task Actions
    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.insertTask(Task(title = title.trim()))
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            if (_selectedTask.value?.id == task.id) {
                _selectedTask.value = null
            }
            repository.deleteTask(task)
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            // Uncheck if our active task is one of the completed ones being deleted
            val active = _selectedTask.value
            if (active != null && active.isCompleted) {
                _selectedTask.value = null
            }
            repository.deleteCompletedTasks()
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

class DailyFlowViewModelFactory(
    private val application: Application,
    private val repository: TaskRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DailyFlowViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DailyFlowViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
