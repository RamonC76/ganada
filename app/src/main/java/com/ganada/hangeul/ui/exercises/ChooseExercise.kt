package com.ganada.hangeul.ui.exercises

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.Item
import com.ganada.hangeul.data.ItemType
import com.ganada.hangeul.ui.BigGlyph
import com.ganada.hangeul.ui.LocalServices
import com.ganada.hangeul.ui.OptionCard
import com.ganada.hangeul.ui.Picture
import com.ganada.hangeul.ui.SpeakerButtons
import com.ganada.hangeul.ui.theme.BadSoft
import com.ganada.hangeul.ui.theme.GoodSoft
import kotlinx.coroutines.delay

/** Ejercicios de opción: escuchar→letra, imagen→palabra, palabra→imagen, frase con hueco. */
@Composable
fun ChooseExercise(item: Item, answered: Boolean, onSubmit: (Boolean, String) -> Unit) {
    val tts = LocalServices.current.tts
    val options = remember(item) { (item.options + item.answer).distinct().shuffled() }
    var chosen by remember { mutableStateOf<String?>(null) }

    if (item.type == ItemType.LISTEN_CHOOSE) {
        LaunchedEffect(item) { delay(350); tts.speak(item.spoken, slow = item.spoken.length <= 2) }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))
        when (item.type) {
            ItemType.LISTEN_CHOOSE -> SpeakerButtons(item.spoken)
            ItemType.PICTURE_CHOOSE -> Picture(item.emoji, size = 120)
            ItemType.TEXT_PICTURE -> BigGlyph(item.text)
            ItemType.SENTENCE_CHOOSE -> {
                Picture(item.emoji, size = 80)
                Spacer(Modifier.height(12.dp))
                Text(
                    item.prompt.replace("___", if (answered) item.answer else "＿＿"),
                    fontSize = 30.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
                    lineHeight = 40.sp,
                )
            }
            else -> {}
        }
        Spacer(Modifier.height(32.dp))

        val isPictureOptions = item.type == ItemType.TEXT_PICTURE
        options.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { opt ->
                    val container = when {
                        answered && opt == item.answer -> GoodSoft
                        answered && opt == chosen -> BadSoft
                        else -> Color.White
                    }
                    OptionCard(
                        label = opt,
                        onClick = {
                            chosen = opt
                            onSubmit(opt == item.answer, opt)
                        },
                        enabled = !answered,
                        container = container,
                        textSize = when {
                            isPictureOptions -> 48
                            opt.length <= 2 -> 40
                            opt.length <= 5 -> 28
                            else -> 20
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
