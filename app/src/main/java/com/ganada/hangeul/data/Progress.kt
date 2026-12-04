package com.ganada.hangeul.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/** Puntaje mínimo (0..100) para aprobar una prueba y abrir lo siguiente. */
const val PASS_SCORE = 80

/**
 * Progreso local y reglas de desbloqueo:
 *  - Nivel: se abre cuando todas las unidades del nivel anterior están aprobadas (≥ 80).
 *  - Unidad (subnivel): se abre cuando la anterior del mismo nivel está aprobada.
 *  - Lección: en orden; la prueba de la unidad, al terminar todas las lecciones.
 */
class ProgressStore(context: Context, private val curriculum: Curriculum, private val settings: Settings) {
    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
    var version by mutableIntStateOf(0)
        private set

    private val unlockAll: Boolean get() = settings.devUnlock

    fun isLessonDone(lessonId: String) = prefs.getBoolean("done_$lessonId", false)

    fun testScore(testId: String) = prefs.getInt("score_$testId", -1)

    fun markLessonDone(lessonId: String) {
        prefs.edit().putBoolean("done_$lessonId", true).apply()
        version++
    }

    fun recordTest(testId: String, score: Int) {
        if (score > testScore(testId)) prefs.edit().putInt("score_$testId", score).apply()
        version++
    }

    fun levelOf(unit: StudyUnit): Level = curriculum.levels.first { unit in it.units }

    fun isUnitComplete(unit: StudyUnit): Boolean {
        if (unit.lessons.isEmpty()) return false
        val lessonsDone = unit.lessons.all { isLessonDone(it.id) }
        val test = unit.test ?: return lessonsDone
        return lessonsDone && testScore(test.id) >= PASS_SCORE
    }

    fun isLevelComplete(level: Level) = level.units.isNotEmpty() && level.units.all { isUnitComplete(it) }

    fun isLevelUnlocked(level: Level): Boolean {
        if (unlockAll) return true
        val i = curriculum.levels.indexOf(level)
        return i <= 0 || isLevelComplete(curriculum.levels[i - 1])
    }

    fun isUnitUnlocked(unit: StudyUnit): Boolean {
        if (unit.lessons.isEmpty()) return false // unidad planeada, aún sin contenido
        if (unlockAll) return true
        val level = levelOf(unit)
        if (!isLevelUnlocked(level)) return false
        val i = level.units.indexOf(unit)
        return i <= 0 || isUnitComplete(level.units[i - 1])
    }

    fun isLessonUnlocked(unit: StudyUnit, index: Int): Boolean {
        if (!isUnitUnlocked(unit)) return false
        if (unlockAll) return true
        return index == 0 || isLessonDone(unit.lessons[index - 1].id)
    }

    fun isTestUnlocked(unit: StudyUnit): Boolean =
        isUnitUnlocked(unit) && (unlockAll || unit.lessons.all { isLessonDone(it.id) })

    fun unitStars(unit: StudyUnit): Int {
        val test = unit.test ?: return 0
        return starsFor(testScore(test.id))
    }

    /** Unidades aprobadas / unidades con contenido, por nivel. */
    fun levelProgress(level: Level): Pair<Int, Int> {
        val real = level.units.filter { it.lessons.isNotEmpty() }
        return real.count { isUnitComplete(it) } to real.size
    }

    /** El nivel en el que se está estudiando ahora: el primero abierto y sin terminar. */
    fun currentLevel(): Level =
        curriculum.levels.firstOrNull { isLevelUnlocked(it) && !isLevelComplete(it) } ?: curriculum.levels.first()

    /** Cuántas letras y palabras presentadas ya se vieron (pasos intro de lecciones terminadas). */
    fun itemsLearned(): Int = curriculum.levels.flatMap { it.units }.flatMap { it.lessons }
        .filter { isLessonDone(it.id) }.sumOf { l -> l.items.count { it.type == ItemType.INTRO } }
}

fun starsFor(score: Int): Int = when {
    score >= 100 -> 3
    score >= 90 -> 2
    score >= PASS_SCORE -> 1
    else -> 0
}
