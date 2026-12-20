package com.ganada.hangeul.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.Item
import com.ganada.hangeul.ui.BigGlyph
import com.ganada.hangeul.ui.LocalServices
import com.ganada.hangeul.ui.Picture
import com.ganada.hangeul.ui.SpeakerButtons
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Muted
import kotlinx.coroutines.delay
import com.ganada.hangeul.ui.theme.CormenNavy

/** Presentación de una letra o palabra nueva: forma, sonido y una imagen de ejemplo. */
@Composable
fun IntroCard(item: Item) {
    val tts = LocalServices.current.tts
    LaunchedEffect(item) {
        delay(350)
        tts.speak(item.spoken, slow = item.text.length <= 1)
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Picture(item.emoji, size = 72)
        BigGlyph(item.text, color = CormenNavy)
        Spacer(Modifier.height(8.dp))
        SpeakerButtons(item.spoken)
        if (item.example.isNotEmpty()) {
            Spacer(Modifier.height(32.dp))
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 2.dp) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Picture(item.exampleEmoji, size = 56)
                    Spacer(Modifier.width(16.dp))
                    Text(item.example, fontSize = 40.sp)
                    Spacer(Modifier.width(16.dp))
                    SpeakerButtons(item.example, big = false)
                }
            }
        }
    }
}

/**
 * Armado de una sílaba: ㅇ + ㅏ → 아, ㄱ + ㅏ → 가.
 * La ㅇ al inicio no suena: se ve en gris con el ícono de silencio. Así se explica sin palabras
 * por qué las vocales se escriben con ㅇ.
 */
@Composable
fun BuildCard(item: Item) {
    val tts = LocalServices.current.tts
    LaunchedEffect(item) {
        delay(350)
        tts.speak(item.spoken, slow = true)
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            item.parts.forEachIndexed { i, part ->
                if (i > 0) Text("+", fontSize = 48.sp, color = Muted, modifier = Modifier.padding(horizontal = 12.dp))
                val silent = i == 0 && part == "ㅇ"
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (silent) Line.copy(alpha = 0.35f) else Color.White,
                    shadowElevation = if (silent) 0.dp else 2.dp,
                ) {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(part, fontSize = 72.sp, color = if (silent) Muted else Primary)
                        if (silent) Icon(Icons.AutoMirrored.Filled.VolumeOff, null, tint = Muted, modifier = Modifier.size(28.dp))
                        else Spacer(Modifier.height(28.dp))
                    }
                }
            }
        }
        Icon(Icons.Filled.ArrowDownward, null, tint = Muted, modifier = Modifier.padding(vertical = 12.dp).size(40.dp))
        BigGlyph(item.text, color = CormenNavy)
        Spacer(Modifier.height(8.dp))
        SpeakerButtons(item.spoken)
    }
}

/** Diálogo o lectura corta: cada línea con su audio. */
@Composable
fun StoryCard(item: Item) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Picture(item.emoji, size = 80)
        if (item.text.isNotEmpty()) Text(item.text, fontSize = 26.sp, color = CormenNavy)
        item.lines.forEach { line ->
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(line, fontSize = 24.sp, modifier = Modifier.weight(1f))
                    // Se omite el nombre del hablante ("가: …") en el audio.
                    SpeakerButtons(line.substringAfter(": "), big = false)
                }
            }
        }
    }
}
