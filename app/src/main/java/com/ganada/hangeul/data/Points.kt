package com.ganada.hangeul.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

/** Reglas de puntos. Pensadas para premiar la constancia y el acierto a la primera. */
object PointRules {
    const val FIRST_TRY = 10
    const val RETRY = 5
    const val ORAL_BONUS = 5          // la práctica oral es opcional: se premia a quien la hace
    const val LESSON_DONE = 20
    const val LESSON_PERFECT = 10
    const val TEST_PASSED = 50
    const val TEST_PERFECT = 50
    const val STREAK_PER_DAY = 5      // bono diario = 5 × días de racha
    const val STREAK_MAX = 50
    const val DAILY_GOAL = 50
}

data class Reward(val earned: Int, val streakBonus: Int, val streak: Int) {
    val total: Int get() = earned + streakBonus
}

/** Puntos locales: total, por día y racha de días seguidos estudiando. */
class PointsStore(context: Context) {
    private val prefs = context.getSharedPreferences("points", Context.MODE_PRIVATE)

    var total by mutableIntStateOf(prefs.getInt("total", 0))
        private set
    var version by mutableIntStateOf(0)
        private set

    private fun key(d: LocalDate) = "day_$d"

    fun pointsOn(d: LocalDate) = prefs.getInt(key(d), 0)
    val today: Int get() = pointsOn(LocalDate.now())

    /** Racha vigente: se pierde si ayer no se estudió (y hoy todavía no). */
    val streak: Int
        get() {
            val last = prefs.getString("last_day", null)?.let(LocalDate::parse) ?: return 0
            val now = LocalDate.now()
            return if (last == now || last == now.minusDays(1)) prefs.getInt("streak", 0) else 0
        }

    fun lastDays(n: Int): List<Pair<LocalDate, Int>> {
        val now = LocalDate.now()
        return (n - 1 downTo 0).map { now.minusDays(it.toLong()).let { d -> d to pointsOn(d) } }
    }

    /** Suma los puntos de una sesión. La primera sesión del día da el bono de racha. */
    fun add(earned: Int): Reward {
        val now = LocalDate.now()
        val last = prefs.getString("last_day", null)?.let(LocalDate::parse)
        var streak = prefs.getInt("streak", 0)
        var bonus = 0
        if (last != now) {
            streak = if (last == now.minusDays(1)) streak + 1 else 1
            bonus = minOf(streak * PointRules.STREAK_PER_DAY, PointRules.STREAK_MAX)
        }
        val gained = earned + bonus
        total += gained
        prefs.edit()
            .putInt("total", total)
            .putInt(key(now), pointsOn(now) + gained)
            .putInt("streak", streak)
            .putString("last_day", now.toString())
            .apply()
        version++
        return Reward(earned, bonus, streak)
    }
}
