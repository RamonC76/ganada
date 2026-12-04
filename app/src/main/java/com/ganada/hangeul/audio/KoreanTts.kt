package com.ganada.hangeul.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** Voz coreana del sistema (Google TTS u otro motor con coreano instalado). */
class KoreanTts(context: Context) {
    enum class Status { LOADING, READY, MISSING_VOICE }

    var status by mutableStateOf(Status.LOADING)
        private set

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { result ->
            val engine = tts
            status = if (result == TextToSpeech.SUCCESS && engine != null) {
                val lang = engine.setLanguage(Locale.KOREA)
                if (lang == TextToSpeech.LANG_MISSING_DATA || lang == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Status.MISSING_VOICE
                } else Status.READY
            } else Status.MISSING_VOICE
        }
    }

    /** slow = velocidad reducida para letras sueltas y principiantes. */
    fun speak(text: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (text.isBlank()) return
        engine.setSpeechRate(if (slow) 0.6f else 0.9f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun stop() { tts?.stop() }

    fun shutdown() {
        tts?.shutdown()
        tts = null
    }
}
