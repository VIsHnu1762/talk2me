package com.example.audio

import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private var currentFilePath: String? = null
    private var currentSpeed = 1.0f

    private val _isPlayingState = MutableStateFlow(false)
    val isPlayingState: StateFlow<Boolean> = _isPlayingState

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs

    private val _totalDurationMs = MutableStateFlow(0L)
    val totalDurationMs: StateFlow<Long> = _totalDurationMs

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed

    private var trackingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun startPlaying(filePath: String) {
        val file = File(filePath)
        if (!file.exists()) {
            Log.e("AudioPlayer", "File does not exist: $filePath")
            return
        }

        if (currentFilePath == filePath && mediaPlayer != null) {
            // Already initialized, just resume if paused
            try {
                mediaPlayer?.start()
                isPlaying = true
                _isPlayingState.value = true
                startPositionTracking()
                applySpeed(currentSpeed)
                return
            } catch (e: Exception) {
                Log.e("AudioPlayer", "Failed to resume player", e)
            }
        }

        // Initialize new media player
        stopPlaying()
        currentFilePath = filePath

        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    stopPlaying()
                }
                _totalDurationMs.value = duration.toLong()
                start()
                this@AudioPlayer.isPlaying = true
                _isPlayingState.value = true
                startPositionTracking()
                applySpeed(currentSpeed)
            } catch (e: Exception) {
                Log.e("AudioPlayer", "Failed to initialize and start player", e)
                stopPlaying()
            }
        }
    }

    fun pausePlaying() {
        if (!isPlaying) return
        try {
            mediaPlayer?.pause()
            isPlaying = false
            _isPlayingState.value = false
            trackingJob?.cancel()
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Pause failed", e)
        }
    }

    fun resumePlaying() {
        if (isPlaying) return
        currentFilePath?.let { startPlaying(it) }
    }

    fun stopPlaying() {
        trackingJob?.cancel()
        trackingJob = null
        _isPlayingState.value = false
        _currentPositionMs.value = 0L
        isPlaying = false

        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Release failed", e)
        } finally {
            mediaPlayer = null
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            mediaPlayer?.seekTo(positionMs.toInt())
            _currentPositionMs.value = positionMs
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Seek failed", e)
        }
    }

    fun setSpeed(speed: Float) {
        currentSpeed = speed
        _playbackSpeed.value = speed
        if (isPlaying) {
            applySpeed(speed)
        }
    }

    private fun applySpeed(speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                mediaPlayer?.let { player ->
                    val params = player.playbackParams ?: PlaybackParams()
                    params.speed = speed
                    player.playbackParams = params
                }
            } catch (e: Exception) {
                Log.e("AudioPlayer", "Failed to set playback speed", e)
            }
        }
    }

    private fun startPositionTracking() {
        trackingJob?.cancel()
        trackingJob = scope.launch {
            while (isActive && isPlaying) {
                mediaPlayer?.let { player ->
                    try {
                        if (player.isPlaying) {
                            _currentPositionMs.value = player.currentPosition.toLong()
                        }
                    } catch (e: Exception) {
                        // ignore if player is released
                    }
                }
                delay(100)
            }
        }
    }
}
