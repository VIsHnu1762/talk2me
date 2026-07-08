package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayer
import com.example.audio.AudioRecorder
import com.example.data.AppDatabase
import com.example.data.Recording
import com.example.data.RecordingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

enum class RecordingState {
    IDLE, RECORDING, SAVE_FORM
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RecordingRepository
    private val audioRecorder = AudioRecorder(application)
    private val audioPlayer = AudioPlayer()

    // Database & Repository initialization
    init {
        val database = AppDatabase.getDatabase(application)
        repository = RecordingRepository(database.recordingDao())
    }

    // UI Search & Filter states
    val searchQuery = MutableStateFlow("")
    val selectedTag = MutableStateFlow<String?>(null)
    val selectedMood = MutableStateFlow<String?>(null)
    val isFavoritesOnly = MutableStateFlow(false)

    // Main reactive recordings source
    val recordings: StateFlow<List<Recording>> = repository.allRecordings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered recordings based on user search, tag, mood, and favorites
    val filteredRecordings: StateFlow<List<Recording>> = combine(
        recordings,
        searchQuery,
        selectedTag,
        selectedMood,
        isFavoritesOnly
    ) { list, query, tag, mood, favsOnly ->
        var result = list

        if (favsOnly) {
            result = result.filter { it.isFavorite }
        }

        if (query.isNotBlank()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.tags.contains(query, ignoreCase = true) ||
                it.reflectionNotes.contains(query, ignoreCase = true)
            }
        }

        if (tag != null) {
            result = result.filter { it.getTagsList().contains(tag) }
        }

        if (mood != null) {
            result = result.filter { it.mood == mood }
        }

        result
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Available tags calculated dynamically from all recordings
    val allTags: StateFlow<Set<String>> = recordings
        .combine(MutableStateFlow(Unit)) { list, _ ->
            list.flatMap { it.getTagsList() }.toSet()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    // Active Recording states
    private val _recordingState = MutableStateFlow(RecordingState.IDLE)
    val recordingState: StateFlow<RecordingState> = _recordingState

    val recordingAmplitude: StateFlow<Float> = audioRecorder.amplitude
    val recordingDurationSeconds: StateFlow<Long> = audioRecorder.durationSeconds

    private var lastRecordedFile: File? = null

    // Temp states for Save Form
    val tempTitle = MutableStateFlow("")
    val tempTags = MutableStateFlow("")
    val tempMood = MutableStateFlow("") // "😢", "😐", "🙂", "😊", "🤩"

    // Active Playback states
    private val _activePlayingId = MutableStateFlow<Int?>(null)
    val activePlayingId: StateFlow<Int?> = _activePlayingId

    val isPlaying: StateFlow<Boolean> = audioPlayer.isPlayingState
    val playbackPositionMs: StateFlow<Long> = audioPlayer.currentPositionMs
    val playbackDurationMs: StateFlow<Long> = audioPlayer.totalDurationMs
    val playbackSpeed: StateFlow<Float> = audioPlayer.playbackSpeed

    // Optional Reflection notes states
    val activeReflectionId = MutableStateFlow<Int?>(null)
    val tempReflectionText = MutableStateFlow("")

    // Monthly Analytics / Insights
    // Returns map of month-year (e.g., "July 2026") to list of recordings
    val monthlyRecordings: StateFlow<Map<String, List<Recording>>> = recordings
        .combine(MutableStateFlow(Unit)) { list, _ ->
            val calendar = Calendar.getInstance()
            list.groupBy { recording ->
                calendar.timeInMillis = recording.timestamp
                val monthName = when (calendar.get(Calendar.MONTH)) {
                    Calendar.JANUARY -> "January"
                    Calendar.FEBRUARY -> "February"
                    Calendar.MARCH -> "March"
                    Calendar.APRIL -> "April"
                    Calendar.MAY -> "May"
                    Calendar.JUNE -> "June"
                    Calendar.JULY -> "July"
                    Calendar.AUGUST -> "August"
                    Calendar.SEPTEMBER -> "September"
                    Calendar.OCTOBER -> "October"
                    Calendar.NOVEMBER -> "November"
                    Calendar.DECEMBER -> "December"
                    else -> "Unknown"
                }
                val year = calendar.get(Calendar.YEAR)
                "$monthName $year"
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    // ----------------- Recording actions -----------------

    fun startRecording() {
        viewModelScope.launch {
            try {
                audioRecorder.startRecording()
                _recordingState.value = RecordingState.RECORDING
            } catch (e: Exception) {
                Log.e("MainViewModel", "Failed to start recording", e)
            }
        }
    }

    fun stopRecording() {
        viewModelScope.launch {
            val file = audioRecorder.stopRecording()
            if (file != null && file.exists()) {
                lastRecordedFile = file
                tempTitle.value = ""
                tempTags.value = ""
                tempMood.value = ""
                _recordingState.value = RecordingState.SAVE_FORM
            } else {
                _recordingState.value = RecordingState.IDLE
            }
        }
    }

    fun discardRecording() {
        audioRecorder.discardRecording()
        lastRecordedFile = null
        _recordingState.value = RecordingState.IDLE
    }

    fun saveRecording() {
        val file = lastRecordedFile ?: return
        val duration = recordingDurationSeconds.value

        viewModelScope.launch {
            val titleText = tempTitle.value.trim().ifEmpty { "Reflective Voice Journal" }
            val tagsText = tempTags.value.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(",")

            val recording = Recording(
                filePath = file.absolutePath,
                title = titleText,
                durationSeconds = duration,
                tags = tagsText,
                mood = tempMood.value,
                timestamp = System.currentTimeMillis()
            )

            repository.insert(recording)
            _recordingState.value = RecordingState.IDLE
            lastRecordedFile = null
        }
    }

    // ----------------- Playback actions -----------------

    fun togglePlayback(recording: Recording) {
        if (_activePlayingId.value == recording.id) {
            if (isPlaying.value) {
                audioPlayer.pausePlaying()
            } else {
                audioPlayer.startPlaying(recording.filePath)
            }
        } else {
            audioPlayer.stopPlaying()
            _activePlayingId.value = recording.id
            audioPlayer.startPlaying(recording.filePath)
        }
    }

    fun pausePlayback() {
        audioPlayer.pausePlaying()
    }

    fun seekPlaybackTo(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setSpeed(speed)
    }

    fun stopPlayback() {
        audioPlayer.stopPlaying()
        _activePlayingId.value = null
    }

    // ----------------- Recording modifications -----------------

    fun toggleFavorite(recording: Recording) {
        viewModelScope.launch {
            val updated = recording.copy(isFavorite = !recording.isFavorite)
            repository.update(updated)
        }
    }

    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            // Stop playback if we are deleting the playing recording
            if (_activePlayingId.value == recording.id) {
                stopPlayback()
            }
            // Delete actual file
            val file = File(recording.filePath)
            if (file.exists()) {
                file.delete()
            }
            // Delete from DB
            repository.delete(recording)
        }
    }

    // ----------------- Reflections actions -----------------

    fun startReflectionEditing(recording: Recording) {
        activeReflectionId.value = recording.id
        tempReflectionText.value = recording.reflectionNotes
    }

    fun saveReflectionNotes(recording: Recording) {
        viewModelScope.launch {
            val updated = recording.copy(reflectionNotes = tempReflectionText.value.trim())
            repository.update(updated)
            activeReflectionId.value = null
            tempReflectionText.value = ""
        }
    }

    fun cancelReflectionEditing() {
        activeReflectionId.value = null
        tempReflectionText.value = ""
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder.discardRecording()
        audioPlayer.stopPlaying()
    }
}
