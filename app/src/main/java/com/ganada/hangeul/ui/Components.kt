package com.ganada.hangeul.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.CormenCoralOnLight
import com.ganada.hangeul.ui.theme.CormenCoralSoft
import com.ganada.hangeul.ui.theme.CormenTealOnLight
import com.ganada.hangeul.ui.theme.CormenTealSoft
import com.ganada.hangeul.ui.theme.CormenTextTertiary
import com.ganada.hangeul.ui.theme.Ink

/** Botón grande de altavoz + botón de velocidad lenta. */
@Composable
fun SpeakerButtons(text: String, modifier: Modifier = Modifier, big: Boolean = true) {
    val tts = LocalServices.current.tts
    val size = if (big) 72.dp else 48.dp
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        FilledIconButton(
            onClick = { tts.speak(text) },
            modifier = Modifier.size(size),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Primary),
        ) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(size / 2)) }
        Spacer(Modifier.width(12.dp))
        OutlinedIconButton(
            onClick = { tts.speak(text, slow = true) },
            modifier = Modifier.size(size * 0.7f),
            shape = CircleShape,
        ) { Icon(Icons.Filled.SlowMotionVideo, null, tint = Primary) }
    }
}

/** Imagen que transmite el significado (emoji grande). */
@Composable
fun Picture(emoji: String, modifier: Modifier = Modifier, size: Int = 96) {
    if (emoji.isNotEmpty()) Text(emoji, modifier = modifier, fontSize = size.sp, textAlign = TextAlign.Center)
}

@Composable
fun BigGlyph(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val size = when {
        text.length <= 1 -> 140.sp
        text.length <= 3 -> 88.sp
        text.length <= 6 -> 56.sp
        else -> 34.sp
    }
    Text(
        text, modifier = modifier, fontSize = size, fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center, color = color, lineHeight = size * 1.15f,
    )
}

@Composable
fun OptionCard(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    container: Color = Color.White,
    textSize: Int = 40,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(96.dp),
        shape = RoundedCornerShape(20.dp),
        color = container,
        border = BorderStroke(2.dp, Line),
        shadowElevation = 2.dp,
    ) {
        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = textSize.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp))
        }
    }
}

/** Puntos con ícono de rayo. */
@Composable
fun PointsChip(points: Int, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(50), color = CormenTealSoft, modifier = modifier) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Bolt, null, tint = CormenTealOnLight, modifier = Modifier.size(20.dp))
            Text("$points", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
    }
}

/** Racha de días seguidos con ícono de fuego. */
@Composable
fun StreakChip(days: Int, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(50), color = CormenCoralSoft, modifier = modifier) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.LocalFireDepartment, null,
                tint = if (days > 0) CormenCoralOnLight else CormenTextTertiary, modifier = Modifier.size(20.dp))
            Text("$days", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
    }
}