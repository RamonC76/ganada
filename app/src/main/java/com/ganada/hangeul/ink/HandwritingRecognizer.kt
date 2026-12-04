package com.ganada.hangeul.ink

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink
import com.google.mlkit.vision.digitalink.recognition.RecognitionContext
import com.google.mlkit.vision.digitalink.recognition.WritingArea
import kotlinx.coroutines.tasks.await

/** Un trazo: lista de puntos (x, y, tiempo en ms). */
typealias Stroke = List<Triple<Float, Float, Long>>

/**
 * Reconocimiento de escritura a mano en coreano con ML Kit Digital Ink.
 * El modelo (~20 MB) se descarga una sola vez y después funciona sin conexión.
 */
class HandwritingRecognizer {
    enum class ModelState { CHECKING, DOWNLOADING, READY, FAILED }

    var modelState by mutableStateOf(ModelState.CHECKING)
        private set

    private val model: DigitalInkRecognitionModel = DigitalInkRecognitionModel.builder(
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("ko")!!
    ).build()
    private val manager = RemoteModelManager.getInstance()
    private var recognizer: DigitalInkRecognizer? = null

    suspend fun ensureModel() {
        try {
            modelState = ModelState.CHECKING
            if (!manager.isModelDownloaded(model).await()) {
                modelState = ModelState.DOWNLOADING
                manager.download(model, DownloadConditions.Builder().build()).await()
            }
            recognizer = DigitalInkRecognition.getClient(DigitalInkRecognizerOptions.builder(model).build())
            modelState = ModelState.READY
        } catch (e: Exception) {
            modelState = ModelState.FAILED
        }
    }

    /** Devuelve los candidatos ordenados de más a menos probable. */
    suspend fun recognize(strokes: List<Stroke>, width: Float, height: Float): List<String> {
        val r = recognizer ?: return emptyList()
        if (strokes.isEmpty()) return emptyList()
        val ink = Ink.builder().apply {
            for (s in strokes) {
                val sb = Ink.Stroke.builder()
                s.forEach { (x, y, t) -> sb.addPoint(Ink.Point.create(x, y, t)) }
                addStroke(sb.build())
            }
        }.build()
        val ctx = RecognitionContext.builder()
            .setPreContext("")
            .setWritingArea(WritingArea(width, height))
            .build()
        return try {
            r.recognize(ink, ctx).await().candidates.map { it.text }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun close() {
        recognizer?.close()
        recognizer = null
    }
}
