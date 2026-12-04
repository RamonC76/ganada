package com.ganada.hangeul.data

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Curriculum(val levels: List<Level>)

@Serializable
data class Level(
    val id: String,
    val title: String,
    /** Equivalencia de referencia (A1…C1). Solo informativa. */
    val cefr: String = "",
    val units: List<StudyUnit> = emptyList(),
)

@Serializable
data class StudyUnit(
    val id: String,
    val title: String,
    val emoji: String = "",
    val lessons: List<Lesson> = emptyList(),
    val test: Lesson? = null,
)

@Serializable
data class Lesson(
    val id: String,
    val title: String,
    val items: List<Item>,
)

/**
 * Un paso de una lección o prueba. Todo el contenido está en coreano:
 * el significado se transmite con imágenes (emoji), audio y contexto, nunca con traducción.
 */
@Serializable
data class Item(
    val type: ItemType,
    /** Texto mostrado (letra, palabra o frase). */
    val text: String = "",
    /** Texto que se pronuncia con TTS. Por defecto: answer o text. */
    val speak: String = "",
    /** Respuesta correcta. */
    val answer: String = "",
    val options: List<String> = emptyList(),
    /** Imagen que da el significado. */
    val emoji: String = "",
    /** Frase con hueco: "저는 학생___." */
    val prompt: String = "",
    /** Palabra de ejemplo en tarjetas de presentación. */
    val example: String = "",
    val exampleEmoji: String = "",
    /** Diálogo o lectura: líneas mostradas una a una. */
    val lines: List<String> = emptyList(),
    /** Piezas que forman `text` en una tarjeta de armado: ["ㅇ", "ㅏ"] → "아". */
    val parts: List<String> = emptyList(),
) {
    val spoken: String get() = speak.ifEmpty { answer.ifEmpty { text } }
}

@Serializable
enum class ItemType {
    /** Presentación: letra/palabra grande + audio + ejemplo con imagen. */
    @SerialName("intro") INTRO,
    /** Armado de una sílaba: piezas → sílaba. La ㅇ inicial se marca como muda. */
    @SerialName("build") BUILD,
    /** Escuchar y elegir entre opciones. */
    @SerialName("listen_choose") LISTEN_CHOOSE,
    /** Escuchar y escribir a mano (lienzo en blanco). */
    @SerialName("listen_write") LISTEN_WRITE,
    /** Ver la letra un momento, se oculta, escribirla de memoria a mano. */
    @SerialName("look_write") LOOK_WRITE,
    /** Ver una imagen y escribir la palabra a mano. */
    @SerialName("picture_write") PICTURE_WRITE,
    /** Ver una imagen y elegir la palabra. */
    @SerialName("picture_choose") PICTURE_CHOOSE,
    /** Leer una palabra y elegir la imagen. */
    @SerialName("text_picture") TEXT_PICTURE,
    /** Ver una imagen y teclear la palabra (teclado coreano). */
    @SerialName("picture_type") PICTURE_TYPE,
    /** Dictado con teclado coreano. */
    @SerialName("listen_type") LISTEN_TYPE,
    /** Pronunciar en voz alta; se califica con reconocimiento de voz. */
    @SerialName("speak") SPEAK,
    /** Completar el hueco eligiendo. */
    @SerialName("sentence_choose") SENTENCE_CHOOSE,
    /** Completar el hueco tecleando. */
    @SerialName("sentence_type") SENTENCE_TYPE,
    /** Diálogo o lectura con audio, sin respuesta. */
    @SerialName("story") STORY,
    ;

    val isGraded: Boolean get() = this != INTRO && this != BUILD && this != STORY
}

object CurriculumLoader {
    private val json = Json { ignoreUnknownKeys = true }

    fun load(context: Context): Curriculum =
        context.assets.open("curriculum.json").bufferedReader().use { parse(it.readText()) }

    fun parse(text: String): Curriculum = json.decodeFromString(Curriculum.serializer(), text)
}
