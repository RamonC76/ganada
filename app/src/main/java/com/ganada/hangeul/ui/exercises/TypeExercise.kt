package com.ganada.hangeul.ui.exercises

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.Item
import com.ganada.hangeul.data.ItemType
import com.ganada.hangeul.hangul.Hangul
import com.ganada.hangeul.ui.KoreanKeyboard
import com.ganada.hangeul.ui.KoreanTextBox
import com.ganada.hangeul.ui.LocalServices
import com.ganada.hangeul.ui.Picture
import com.ganada.hangeul.ui.SpeakerButtons
import com.ganada.hangeul.ui.rememberKoreanInput
import com.ganada.hangeul.ui.theme.Primary
import kotlinx.coroutines.delay

/** Respuestas tecleadas, siempre con el teclado coreano de la app. */
@Composable
fun TypeExercise(item: Item, isTest: Boolean, answered: Boolean, onSubmit: (Boolean, String) -> Unit) {
    val tts = LocalServices.current.tts
    val input = rememberKoreanInput()

    if (item.type == ItemType.LISTEN_TYPE) {
        LaunchedEffect(item) { delay(350); tts.speak(item.spoken) }
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (item.type) {
                ItemType.LISTEN_TYPE -> SpeakerButtons(item.spoken)
                ItemType.PICTURE_TYPE -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Picture(item.emoji, size = 110)
                    if (!isTest) SpeakerButtons(item.spoken, big = false)
                }
                ItemType.SENTENCE_TYPE -> {
                    Picture(item.emoji, size = 80)
                    Spacer(Modifier.height(12.dp))
                    val parts = item.prompt.split("___", limit = 2)
                    Text(
                        buildAnnotatedString {
                            append(parts[0])
                            withStyle(SpanStyle(color = Primary, textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Bold)) {
                                append(input.text.ifEmpty { "　　" })
                            }
                            if (parts.size > 1) append(parts[1])
                        },
                        fontSize = 30.sp, textAlign = TextAlign.Center, lineHeight = 40.sp,
                    )
                }
                else -> {}
            }
            Spacer(Modifier.height(24.dp))
            if (item.type != ItemType.SENTENCE_TYPE) KoreanTextBox(input)
        }
        KoreanKeyboard(
            state = input,
            enabled = !answered,
            onDone = { onSubmit(Hangul.sameText(input.text, item.answer), input.text) },
        )
    }
}
