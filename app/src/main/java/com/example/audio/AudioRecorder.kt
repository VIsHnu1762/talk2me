package com.example.audio

import android.content.Context
import android.media.MediaRecorder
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
import java.io.IOException

class AudioRecorder(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var isRecording = false

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude

    private val _durationSeconds = MutableStateFlow(0L)
    val durationSeconds: StateFlow<Long> = _durationSeconds

    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun startRecording() {
        if (isRecording) return

        val outputFile = File(context.cacheDir, "recording_${System.currentTimeMillis()}.m4a")
        currentFile = outputFile

        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(outputFile.absolutePath)

            try {
                prepare()
                start()
                isRecording = true
                Log.d("AudioRecorder", "Started recording: ${outputFile.absolutePath}")
            } catch (e: IOException) {
                Log.e("AudioRecorder", "prepare() or start() failed", e)
            } catch (e: IllegalStateException) {
                Log.e("AudioRecorder", "MediaRecorder state invalid", e)
            }
        }

        startTimerAndAmplitudeTracking()
    }

    private fun startTimerAndAmplitudeTracking() {
        timerJob?.cancel()
        _durationSeconds.value = 0L
        _amplitude.value = 0f

        timerJob = scope.launch {
            val startTime = System.currentTimeMillis()
            while (isActive && isRecording) {
                _durationSeconds.value = (System.currentTimeMillis() - startTime) / 1000L
                
                // Track max amplitude (ranges from 0 to 32767)
                val maxAmp = try {
                    mediaRecorder?.maxAmplitude ?: 0
                } catch (e: Exception) {
                    0
                }
                // Normalize to a 0.0 to 1.0 float
                _amplitude.value = (maxAmp.toFloat() / 32768f).coerceIn(0f, 1f)
                
                delay(100) // Update 10 times a second
            }
        }
    }

    fun stopRecording(): File? {
        if (!isRecording) return null

        timerJob?.cancel()
        timerJob = null

        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Stop recording failed", e)
        } finally {
            mediaRecorder = null
            isRecording = false
        }

        return currentFile
    }

    fun discardRecording() {
        stopRecording()
        currentFile?.let {
            if (it.exists()) {
                it.delete()
            }
        }
        currentFile = null
        _durationSeconds.value = 0L
        _amplitude.value = 0f
    }
}
