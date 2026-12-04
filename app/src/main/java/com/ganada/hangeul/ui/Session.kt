package com.ganada.hangeul.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ganada.hangeul.data.Item
import com.ganada.hangeul.data.ItemType
import com.ganada.hangeul.data.Lesson
import com.ganada.hangeul.data.PointRules

data class Feedback(val correct: Boolean, val given: String, val points: Int)

data class SessionOutcome(val score: Int, val earned: Int, val mistakes: Int)

/**
 * Recorrido de una lección o prueba.
 * - Lección: lo que se falla vuelve a aparecer al final hasta acertarlo (como en clase).
 * - Prueba: una sola oportunidad por pregunta; el puntaje decide si se abre lo siguiente.
 * - Práctica oral apagada: los ejercicios de pronunciación no aparecen.
 * - Ejercicios omitidos (oral) no cuentan para el puntaje.
 */
class Session(val lesson: Lesson, val isTest: Boolean, oralPractice: Boolean) {
    private data class Entry(val item: Item, val retry: Boolean, val serial: Int)

    private var serialCounter = 0
    private val queue = mutableStateListOf<Entry>().apply {
        val items = lesson.items
            .filter { !isTest || it.type.isGraded }
            .filter { oralPractice || it.type != ItemType.SPEAK }
        addAll(items.map { Entry(it, false, serialCounter++) })
    }
    private val gradedTotal = queue.count { it.item.type.isGraded }

    var position by mutableIntStateOf(0)
        private set
    var feedback by mutableStateOf<Feedback?>(null)
        private set
    /** Puntos ganados en la sesión (sin bonos de fin de lección/prueba). */
    var earned by mutableIntStateOf(0)
        private set
    private var firstTryCorrect = 0
    private var skipped = 0
    private var mistakes = 0

    val current: Item? get() = queue.getOrNull(position)?.item
    /** Identificador único del paso actual: fuerza a reiniciar el estado del ejercicio. */
    val currentKey: Int get() = queue.getOrNull(position)?.serial ?: -1
    val isFinished: Boolean get() = position >= queue.size
    val progress: Float get() = if (queue.isEmpty()) 1f else position.toFloat() / queue.size

    val score: Int
        get() {
            val counted = gradedTotal - skipped
            return if (counted <= 0) 100 else firstTryCorrect * 100 / counted
        }

    val outcome: SessionOutcome get() = SessionOutcome(score, earned, mistakes)

    fun submit(correct: Boolean, given: String) {
        if (feedback != null) return
        val entry = queue.getOrNull(position) ?: return
        var pts = 0
        if (correct) {
            pts = if (entry.retry) PointRules.RETRY else PointRules.FIRST_TRY
            if (entry.item.type == ItemType.SPEAK) pts += PointRules.ORAL_BONUS
            if (!entry.retry) firstTryCorrect++
        } else {
            mistakes++
            if (!isTest) queue.add(Entry(entry.item, true, serialCounter++))
        }
        earned += pts
        feedback = Feedback(correct, given, pts)
    }

    fun skip() {
        val entry = queue.getOrNull(position) ?: return
        if (!entry.retry && entry.item.type.isGraded) skipped++
        feedback = null
        position++
    }

    fun next() {
        feedback = null
        position++
    }
}
