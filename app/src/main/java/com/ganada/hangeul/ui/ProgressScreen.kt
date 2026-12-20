package com.ganada.hangeul.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.PASS_SCORE
import com.ganada.hangeul.data.PointRules
import com.ganada.hangeul.ui.theme.Bad
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Good
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Muted
import com.ganada.hangeul.ui.theme.Accent
import com.ganada.hangeul.ui.theme.CormenCoral
import com.ganada.hangeul.ui.theme.CormenCoralOnLight
import com.ganada.hangeul.ui.theme.CormenTealOnLight
import com.ganada.hangeul.ui.theme.Sora

private val DAY_NAMES = listOf("월", "화", "수", "목", "금", "토", "일")

/** 내 기록: puntos, racha, meta diaria, actividad de la semana y avance por nivel. */
@Composable
fun ProgressScreen() {
    val s = LocalServices.current
    val progress = s.progress
    val points = s.points
    @Suppress("UNUSED_VARIABLE") val v = progress.version + points.version
    val units = s.curriculum.levels.flatMap { it.units }
    val lessonsDone = units.flatMap { it.lessons }.count { progress.isLessonDone(it.id) }
    val unitsPassed = units.count { progress.isUnitComplete(it) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("내 기록", fontSize = 32.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(Icons.Filled.Bolt, CormenTealOnLight, "${points.total}", Modifier.weight(1f))
            StatCard(Icons.Filled.LocalFireDepartment, CormenCoralOnLight, "${points.streak}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(Icons.Filled.Spellcheck, Primary, "${progress.itemsLearned()}", Modifier.weight(1f))
            StatCard(Icons.AutoMirrored.Filled.MenuBook, Good, "$lessonsDone", Modifier.weight(1f))
            StatCard(Icons.Filled.EmojiEvents, Accent, "$unitsPassed", Modifier.weight(1f))
        }

        // Meta diaria.
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Flag, null, tint = Accent)
                Spacer(Modifier.width(8.dp))
                Text("오늘", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("${points.today} / ${PointRules.DAILY_GOAL}", fontSize = 18.sp, color = Muted)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (points.today.toFloat() / PointRules.DAILY_GOAL).coerceAtMost(1f) },
                modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
                color = if (points.today >= PointRules.DAILY_GOAL) Good else Accent,
                trackColor = Line,
            )
        }

        // Puntos de los últimos 7 días.
        Card {
            val days = points.lastDays(7)
            val max = (days.maxOf { it.second }).coerceAtLeast(PointRules.DAILY_GOAL)
            Row(Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                days.forEach { (date, pts) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.Bottom) {
                        if (pts > 0) Text("$pts", fontSize = 11.sp, color = Muted)
                        Box(
                            Modifier.width(26.dp)
                                .height((100 * pts / max).coerceAtLeast(3).dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (pts >= PointRules.DAILY_GOAL) Good else if (pts > 0) Primary else Line)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(DAY_NAMES[date.dayOfWeek.value - 1], fontSize = 14.sp)
                    }
                }
            }
        }

        // Avance por nivel y calificaciones de cada prueba.
        s.curriculum.levels.forEach { level ->
            val unlocked = progress.isLevelUnlocked(level)
            val (done, total) = progress.levelProgress(level)
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(level.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = if (unlocked) Color.Unspecified else Muted)
                    Spacer(Modifier.width(8.dp))
                    Text(level.cefr, fontSize = 14.sp, color = Muted)
                    Spacer(Modifier.weight(1f))
                    if (!unlocked) Icon(Icons.Filled.Lock, null, tint = Muted)
                    else Text("$done / $total", fontSize = 16.sp, color = Muted)
                }
                if (unlocked) {
                    level.units.filter { it.test != null }.forEach { unit ->
                        val score = progress.testScore(unit.test!!.id)
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(unit.emoji, fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(unit.title, fontSize = 17.sp, modifier = Modifier.weight(1f))
                            val stars = progress.unitStars(unit)
                            repeat(3) { Icon(Icons.Filled.Star, null, Modifier.size(16.dp), tint = if (it < stars) CormenCoral else Line) }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (score >= 0) "$score" else "–",
                                fontSize = 17.sp, fontWeight = FontWeight.Bold,
                                color = when { score < 0 -> Muted; score >= PASS_SCORE -> Good; else -> Bad },
                                modifier = Modifier.width(36.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun StatCard(icon: ImageVector, tint: Color, value: String, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = modifier) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(30.dp))
            Text(value, fontSize = 26.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold)
        }
    }
}
