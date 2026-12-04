package com.ganada.hangeul.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File

/** Graba la voz del alumno para que la compare de oído con el modelo. */
class VoiceRecorder(private val context: Context) {
    var isRecording by mutableStateOf(false)
        private set
    var hasRecording by mutableStateOf(false)
        private set

    private val file = File(context.cacheDir, "my_voice.m4a")
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null

    fun start() {
        release()
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
        try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(44100)
            r.setAudioEncodingBitRate(96_000)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            isRecording = true
        } catch (e: Exception) {
            r.release()
            isRecording = false
        }
    }

    fun stop() {
        val r = recorder ?: return
        recorder = null
        isRecording = false
        hasRecording = try { r.stop(); true } catch (e: RuntimeException) { false } // grabación demasiado corta
        r.release()
    }

    fun play() {
        if (!hasRecording) return
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            setOnCompletionListener { it.release(); if (player === it) player = null }
            prepare()
            start()
        }
    }

    fun clear() {
        release()
        hasRecording = false
        file.delete()
    }

    fun release() {
        if (recorder != null) stop()
        player?.release()
        player = null
    }
}
