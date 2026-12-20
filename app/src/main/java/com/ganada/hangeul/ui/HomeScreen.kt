package com.ganada.hangeul.ui

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.audio.KoreanTts
import com.ganada.hangeul.data.Level
import com.ganada.hangeul.data.PASS_SCORE
import com.ganada.hangeul.data.StudyUnit
import com.ganada.hangeul.ink.HandwritingRecognizer.ModelState
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Good
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Muted
import com.ganada.hangeul.ui.theme.Accent
import com.ganada.hangeul.ui.theme.CormenBorder
import com.ganada.hangeul.ui.theme.CormenCoral
import com.ganada.hangeul.ui.theme.CormenCoralSoft
import com.ganada.hangeul.ui.theme.CormenNavy
import com.ganada.hangeul.ui.theme.CormenSurface
import com.ganada.hangeul.ui.theme.CormenTealSoft
import com.ganada.hangeul.ui.theme.Sora

@Composable
fun HomeScreen(onOpenUnit: (StudyUnit) -> Unit, onOpenSettings: () -> Unit) {
    val services = LocalServices.current
    val progress = services.progress
    @Suppress("UNUSED_VARIABLE") val v = progress.version + services.points.version // recomponer
    val context = LocalContext.current

    // Niveles plegables: al entrar se abre solo el nivel en curso.
    val current = progress.currentLevel().id
    val expanded = rememberSaveable(saver = listSaver(
        save = { m -> m.filterValues { it }.keys.toList() },
        restore = { ids -> mutableStateMapOf<String, Boolean>().apply { ids.forEach { put(it, true) } } },
    )) { mutableStateMapOf(current to true) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                Text("가나다", fontSize = 36.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold, color = CormenNavy)
                Spacer(Modifier.weight(1f))
                if (services.ink.modelState == ModelState.DOWNLOADING || services.ink.modelState == ModelState.CHECKING) {
                    Icon(Icons.Filled.CloudDownload, null, tint = Muted)
                    Spacer(Modifier.width(8.dp))
                }
                StreakChip(services.points.streak)
                Spacer(Modifier.width(6.dp))
                PointsChip(services.points.total)
                IconButton(onClick = onOpenSettings) { Icon(Icons.Filled.Settings, null, tint = Muted) }
            }
        }
        // Sin voz coreana instalada no hay ejercicios de audio: se lleva a instalarla.
        if (services.tts.status == KoreanTts.Status.MISSING_VOICE) {
            item {
                Surface(
                    onClick = {
                        context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    },
                    shape = RoundedCornerShape(16.dp), color = CormenCoralSoft,
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.VolumeOff, null, tint = Accent, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Icon(Icons.Filled.CloudDownload, null, tint = Accent)
                    }
                }
            }
        }
        services.curriculum.levels.forEach { level ->
            val unlocked = progress.isLevelUnlocked(level)
            val open = unlocked && expanded[level.id] == true
            item(key = "level_${level.id}") {
                LevelHeader(level, unlocked, open) { expanded[level.id] = !open }
            }
            item(key = "units_${level.id}") {
                AnimatedVisibility(visible = open) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        level.units.forEach { UnitRow(it, onOpenUnit) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelHeader(level: Level, unlocked: Boolean, open: Boolean, onToggle: () -> Unit) {
    val progress = LocalServices.current.progress
    val (done, total) = progress.levelProgress(level)
    val complete = progress.isLevelComplete(level)
    Surface(
        onClick = onToggle,
        enabled = unlocked,
        shape = RoundedCornerShape(20.dp),
        color = when {
            complete -> CormenTealSoft
            unlocked -> CormenBorder
            else -> CormenSurface
        },
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(level.title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = if (unlocked) Color.Unspecified else Muted)
                Spacer(Modifier.width(10.dp))
                if (level.cefr.isNotEmpty()) Text(level.cefr, fontSize = 15.sp, color = Muted)
                Spacer(Modifier.weight(1f))
                when {
                    !unlocked -> Row(verticalAlignment = Alignment.CenterVertically) {
                        // Se abre con 80 o más en todas las pruebas del nivel anterior.
                        Text("$PASS_SCORE+", fontSize = 14.sp, color = Muted, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.Lock, null, tint = Muted)
                    }
                    complete -> Icon(Icons.Filled.CheckCircle, null, tint = Good)
                    else -> Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                }
            }
            if (unlocked && total > 0) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { done.toFloat() / total },
                        modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Good, trackColor = Line,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("$done / $total", fontSize = 13.sp, color = Muted)
                }
            }
        }
    }
}

@Composable
private fun UnitRow(unit: StudyUnit, onOpen: (StudyUnit) -> Unit) {
    val progress = LocalServices.current.progress
    val planned = unit.lessons.isEmpty()
    val unlocked = progress.isUnitUnlocked(unit)
    val complete = progress.isUnitComplete(unit)
    val stars = progress.unitStars(unit)
    val done = unit.lessons.count { progress.isLessonDone(it.id) }

    Surface(
        onClick = { onOpen(unit) },
        enabled = unlocked,
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) Color.White else CormenSurface,
        border = BorderStroke(if (complete) 2.dp else 1.dp, if (complete) Good else Line),
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(unit.emoji, fontSize = 32.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(unit.title, fontSize = 21.sp, fontWeight = FontWeight.SemiBold,
                    color = if (unlocked) Color.Unspecified else Muted)
                if (!planned) Text("$done / ${unit.lessons.size}", fontSize = 14.sp, color = Muted)
            }
            when {
                planned -> Icon(Icons.Filled.Construction, null, tint = Muted)
                !unlocked -> Icon(Icons.Filled.Lock, null, tint = Muted)
                stars > 0 -> Row { repeat(3) { Icon(Icons.Filled.Star, null, tint = if (it < stars) CormenCoral else Line) } }
                complete -> Icon(Icons.Filled.CheckCircle, null, tint = Good)
                else -> Icon(Icons.Filled.Star, null, tint = Primary.copy(alpha = 0.25f))
            }
        }
    }
}
