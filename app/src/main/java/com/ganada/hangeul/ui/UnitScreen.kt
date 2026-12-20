package com.ganada.hangeul.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.Lesson
import com.ganada.hangeul.data.PASS_SCORE
import com.ganada.hangeul.data.StudyUnit
import com.ganada.hangeul.ui.theme.Bad
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Good
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Muted
import com.ganada.hangeul.ui.theme.Accent
import com.ganada.hangeul.ui.theme.CormenSurface

@Composable
fun UnitScreen(unit: StudyUnit, onBack: () -> Unit, onStart: (Lesson, isTest: Boolean) -> Unit) {
    val progress = LocalServices.current.progress
    @Suppress("UNUSED_VARIABLE") val v = progress.version
    BackHandler(onBack = onBack)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
            Text(unit.emoji, fontSize = 30.sp)
            Spacer(Modifier.width(8.dp))
            Text(unit.title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }

        unit.lessons.forEachIndexed { i, lesson ->
            val unlocked = progress.isLessonUnlocked(unit, i)
            val done = progress.isLessonDone(lesson.id)
            StepRow(
                number = "${i + 1}",
                title = lesson.title,
                unlocked = unlocked,
                trailing = {
                    when {
                        done -> Icon(Icons.Filled.CheckCircle, null, tint = Good, modifier = Modifier.size(32.dp))
                        unlocked -> Icon(Icons.Filled.PlayCircle, null, tint = Primary, modifier = Modifier.size(32.dp))
                        else -> Icon(Icons.Filled.Lock, null, tint = Muted)
                    }
                },
                onClick = { onStart(lesson, false) },
            )
        }

        unit.test?.let { test ->
            val unlocked = progress.isTestUnlocked(unit)
            val score = progress.testScore(test.id)
            Spacer(Modifier.size(8.dp))
            StepRow(
                number = null,
                title = test.title,
                unlocked = unlocked,
                accent = Accent,
                trailing = {
                    if (score >= 0) Text("$score", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        color = if (score >= PASS_SCORE) Good else Bad)
                    else if (!unlocked) Icon(Icons.Filled.Lock, null, tint = Muted)
                },
                onClick = { onStart(test, true) },
            )
        }
    }
}

@Composable
private fun StepRow(
    number: String?,
    title: String,
    unlocked: Boolean,
    onClick: () -> Unit,
    accent: Color = Primary,
    trailing: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = unlocked,
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) Color.White else CormenSurface,
        border = BorderStroke(if (number == null) 2.dp else 1.dp, if (number == null && unlocked) accent else Line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = if (unlocked) accent else Muted, modifier = Modifier.size(40.dp)) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (number != null) Text(number, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    else Icon(Icons.Filled.Quiz, null, tint = Color.White)
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(title, fontSize = 22.sp, modifier = Modifier.weight(1f), color = if (unlocked) Color.Unspecified else Muted)
            trailing()
        }
    }
}
