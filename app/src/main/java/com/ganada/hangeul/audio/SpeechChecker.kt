package com.ganada.hangeul.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ganada.hangeul.hangul.Hangul

/**
 * Escucha al alumno con el reconocedor de voz en ko-KR y compara lo que entendió
 * con la frase objetivo a nivel jamo. Debe crearse y usarse en el hilo principal.
 */
class SpeechChecker(private val context: Context) {
    sealed interface State {
        data object Idle : State
        data object Listening : State
        data class Result(val heard: String, val score: Double) : State
        data class Error(val code: Int) : State
    }

    var state by mutableStateOf<State>(State.Idle)
        private set
    /** Nivel de volumen 0..1 para animar el micrófono. */
    var level by mutableFloatStateOf(0f)
        private set

    private var recognizer: SpeechRecognizer? = null

    val isAvailable: Boolean get() = SpeechRecognizer.isRecognitionAvailable(context)

    fun listen(target: String) {
        stop()
        val r = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = r
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { state = State.Listening }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) { level = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f) }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { level = 0f }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onError(error: Int) {
                level = 0f
                state = State.Error(error)
            }

            override fun onResults(results: Bundle?) {
                level = 0f
                val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                // Se toma la mejor de las alternativas: el reconocedor a veces prefiere
                // una palabra parecida más frecuente aunque la pronunciación sea correcta.
                val best = heard.maxByOrNull { Hangul.similarity(it, target) }
                state = if (best == null) State.Error(SpeechRecognizer.ERROR_NO_MATCH)
                else State.Result(best, Hangul.similarity(best, target))
            }
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ko-KR")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        state = State.Listening
        r.startListening(intent)
    }

    fun reset() { stop(); state = State.Idle }

    fun stop() {
        recognizer?.destroy()
        recognizer = null
        level = 0f
    }
}
