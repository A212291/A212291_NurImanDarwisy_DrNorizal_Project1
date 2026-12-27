package com.example.a212291_nurimandarwisy_drnorizal_project1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DinoFocusViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DinoFocusUiState())
    val uiState: StateFlow<DinoFocusUiState> = _uiState.asStateFlow()

    // TIMER CONTROLS
    fun toggleTimer() {
        _uiState.update { it.copy(isTimerRunning = !it.isTimerRunning) }
    }

    fun tickTimer() {
        _uiState.update { state ->
            if (state.timeLeftInSeconds > 1) {
                state.copy(timeLeftInSeconds = state.timeLeftInSeconds - 1)
            } else {
                state.copy(
                    isTimerRunning = false,
                    timeLeftInSeconds = state.totalTimeInSeconds,
                    completedSessions = state.completedSessions + 1
                )
            }
        }
    }

    fun updateCustomMinutesInput(input: String) {
        if (input.all { it.isDigit() }) {
            _uiState.update { it.copy(customMinutesInput = input) }
        }
    }

    fun setCustomTimer(minutes: Int) {
        val secs = minutes * 60
        _uiState.update {
            it.copy(
                totalTimeInSeconds = secs,
                timeLeftInSeconds = secs,
                customMinutesInput = minutes.toString(),
                isTimerRunning = false
            )
        }
    }

    // PROFILE & SETTINGS CONTROLS
    fun updateStudentName(newName: String) {
        _uiState.update { it.copy(studentName = newName) }
    }

    fun updateStudentProfile(name: String, matric: String, faculty: String, course: String) {
        _uiState.update {
            it.copy(
                studentName = name,
                matricNo = matric,
                faculty = faculty,
                course = course
            )
        }
    }

    fun updateTargetSessions(newTarget: Int) {
        if (newTarget > 0) {
            _uiState.update { it.copy(targetSessions = newTarget) }
        }
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun toggleStrictFocusMode(enabled: Boolean) {
        _uiState.update { it.copy(strictFocusMode = enabled) }
    }

    fun resetTodayProgress() {
        _uiState.update {
            it.copy(
                completedSessions = 0,
                isTimerRunning = false,
                timeLeftInSeconds = it.totalTimeInSeconds
            )
        }
    }

    //ADD STUDY TASK
    fun addStudyTask(subject: String, topic: String, durationMins: Int) {
        _uiState.update { currentState ->
            val nextId = (currentState.studyTasks.maxOfOrNull { it.id } ?: 0) + 1
            val newTask = StudyTask(
                id = nextId,
                subject = subject,
                topic = topic,
                durationMins = durationMins
            )
            currentState.copy(studyTasks = currentState.studyTasks + newTask)
        }
    }

    fun toggleTaskCompletion(taskId: Int) {
        _uiState.update { currentState ->
            val updatedList = currentState.studyTasks.map { task ->
                if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
            }
            currentState.copy(studyTasks = updatedList)
        }
    }
}