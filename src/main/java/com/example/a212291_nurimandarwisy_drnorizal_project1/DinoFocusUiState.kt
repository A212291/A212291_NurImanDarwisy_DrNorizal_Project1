package com.example.a212291_nurimandarwisy_drnorizal_project1

data class StudyTask(
    val id: Int,
    val subject: String,
    val topic: String,
    val durationMins: Int,
    val isCompleted: Boolean = false
)

data class DinoFocusUiState(
    val studentName: String = "Darwisy",
    val matricNo: String = "A212291",
    val faculty: String = "UKM - FTSM",
    val course: String = "Software Technology",
    val totalTimeInSeconds: Int = 25 * 60,
    val timeLeftInSeconds: Int = 25 * 60,
    val isTimerRunning: Boolean = false,
    val completedSessions: Int = 1,
    val targetSessions: Int = 4,
    val customMinutesInput: String = "25",
    val soundEnabled: Boolean = true,
    val strictFocusMode: Boolean = false,
    val studyTasks: List<StudyTask> = listOf(
        StudyTask(1, "Mobile App Dev", "Jetpack Compose Navigation", 25, false)
    )
)