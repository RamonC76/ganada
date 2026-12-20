package com.ganada.hangeul.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.hangul.Hangul
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Muted
import com.ganada.hangeul.ui.theme.CormenBorder
import com.ganada.hangeul.ui.theme.CormenBorderStrong
import com.ganada.hangeul.ui.theme.Ink

/** Estado del campo de texto: secuencia de teclas jamo; el texto se compone a partir de ella. */
class KoreanInputState {
    val keys: SnapshotStateList<Char> = mutableStateListOf()
    val text: String get() = Hangul.compose(keys)
    fun type(c: Char) { keys.add(c) }
    fun backspace() { if (keys.isNotEmpty()) keys.removeAt(keys.lastIndex) }
    fun clear() = keys.clear()
}

@Composable
fun rememberKoreanInput() = remember { KoreanInputState() }

/** Caja que muestra lo escrito. No abre el teclado del sistema: solo existe el teclado coreano. */
@Composable
fun KoreanTextBox(state: KoreanInputState, modifier: Modifier = Modifier, color: Color = Color.White) {
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(state.text + "│", fontSize = 30.sp, fontWeight = FontWeight.Medium)
    }
}

private val ROWS = listOf("ㅂㅈㄷㄱㅅㅛㅕㅑㅐㅔ", "ㅁㄴㅇㄹㅎㅗㅓㅏㅣ", "ㅋㅌㅊㅍㅠㅜㅡ")
private val SHIFTED = mapOf('ㅂ' to 'ㅃ', 'ㅈ' to 'ㅉ', 'ㄷ' to 'ㄸ', 'ㄱ' to 'ㄲ', 'ㅅ' to 'ㅆ', 'ㅐ' to 'ㅒ', 'ㅔ' to 'ㅖ')

/** Teclado 두벌식 — la distribución estándar en Corea. Sin letras latinas. */
@Composable
fun KoreanKeyboard(
    state: KoreanInputState,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var shift by remember { mutableStateOf(false) }
    Column(
        modifier.fillMaxWidth().background(CormenBorder).padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ROWS.forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (r == 1) Box(Modifier.weight(0.5f))
                if (r == 2) {
                    KeyButton(Modifier.weight(1.5f), enabled, if (shift) Primary else CormenBorderStrong, onClick = { shift = !shift }) {
                        Icon(Icons.Filled.ArrowUpward, null, tint = if (shift) Color.White else Ink)
                    }
                }
                row.forEach { base ->
                    val c = if (shift) SHIFTED[base] ?: base else base
                    CharKey(c, enabled) {
                        state.type(c)
                        shift = false
                    }
                }
                if (r == 1) Box(Modifier.weight(0.5f))
                if (r == 2) {
                    KeyButton(Modifier.weight(1.5f), enabled, CormenBorderStrong, onClick = { state.backspace() }) {
                        Icon(Icons.AutoMirrored.Filled.Backspace, null)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            KeyButton(Modifier.weight(6f), enabled, Color.White, onClick = { state.type(' ') }) {
                Icon(Icons.Filled.SpaceBar, null, tint = Muted)
            }
            KeyButton(Modifier.weight(2f), enabled && state.keys.isNotEmpty(), Primary, onClick = onDone) {
                Icon(Icons.Filled.Check, null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun RowScope.CharKey(c: Char, enabled: Boolean, onClick: () -> Unit) {
    KeyButton(Modifier.weight(1f), enabled, Color.White, onClick) {
        Text(c.toString(), fontSize = 22.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun KeyButton(
    modifier: Modifier,
    enabled: Boolean,
    color: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(8.dp),
        color = color,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Line),
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}
