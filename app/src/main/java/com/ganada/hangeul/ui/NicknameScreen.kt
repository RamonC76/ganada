package com.ganada.hangeul.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.Settings
import com.ganada.hangeul.hangul.Hangul
import com.ganada.hangeul.ui.theme.Bad
import com.ganada.hangeul.ui.theme.Blue
import com.ganada.hangeul.ui.theme.Muted
import kotlinx.coroutines.launch

/** 별명: el apodo del ranking también se escribe con el teclado coreano. */
@Composable
fun NicknameScreen(onDone: () -> Unit) {
    val s = LocalServices.current
    val scope = rememberCoroutineScope()
    val input = rememberKoreanInput()
    BackHandler(onBack = onDone)
    LaunchedEffect(Unit) {
        // Precarga el apodo actual como secuencia de jamos para poder editarlo.
        Hangul.decompose(s.settings.nickname).forEach(input::type)
    }
    val text = input.text.trim()
    // Solo sílabas completas, sin espacios, de 2 a 10.
    val valid = text.length in Settings.NICK_MIN..Settings.NICK_MAX && text.all { Hangul.isSyllable(it) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                Icon(Icons.Filled.Person, null, tint = Blue, modifier = Modifier.size(32.dp))
                Text(" 별명", fontSize = 28.sp)
            }
            Spacer(Modifier.height(24.dp))
            KoreanTextBox(input)
            Spacer(Modifier.height(8.dp))
            Text(
                "${text.length} / ${Settings.NICK_MAX}",
                color = if (text.isEmpty() || valid) Muted else Bad, fontSize = 16.sp,
            )
        }
        KoreanKeyboard(
            state = input,
            enabled = true,
            onDone = {
                if (valid) {
                    s.settings.updateNickname(text)
                    scope.launch { runCatching { s.leaderboard.rename(text) } }
                    onDone()
                }
            },
        )
    }
}
