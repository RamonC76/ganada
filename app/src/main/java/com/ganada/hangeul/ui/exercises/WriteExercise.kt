package com.ganada.hangeul.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ganada.hangeul.data.Item
import com.ganada.hangeul.data.ItemType
import com.ganada.hangeul.hangul.Hangul
import com.ganada.hangeul.ink.HandwritingRecognizer.ModelState
import com.ganada.hangeul.ui.BigGlyph
import com.ganada.hangeul.ui.DrawingPad
import com.ganada.hangeul.ui.LocalServices
import com.ganada.hangeul.ui.Picture
import com.ganada.hangeul.ui.SpeakerButtons
import com.ganada.hangeul.ui.rememberDrawingState
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Muted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.ganada.hangeul.ui.theme.CormenNavy

/**
 * Escritura a mano en un lienzo en blanco (sin guía).
 * Se acepta si la respuesta aparece entre los 3 candidatos más probables del reconocedor:
 * la letra de un principiante es irregular y el reconocedor duda entre formas parecidas.
 */
@Composable
fun WriteExercise(item: Item, isTest: Boolean, answered: Boolean, onSubmit: (Boolean, String) -> Unit) {
    val services = LocalServices.current
    val ink = services.ink
    val drawing = rememberDrawingState()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    // look_write: la letra se ve unos segundos y después se oculta.
    var showModel by remember { mutableStateOf(item.type == ItemType.LOOK_WRITE) }

    LaunchedEffect(item) {
        when (item.type) {
            ItemType.LISTEN_WRITE -> { delay(350); services.tts.speak(item.spoken, slow = true) }
            ItemType.LOOK_WRITE -> { delay(2500); showModel = false }
            else -> {}
        }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
            when (item.type) {
                ItemType.LISTEN_WRITE -> SpeakerButtons(item.spoken)
                ItemType.PICTURE_WRITE -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Picture(item.emoji, size = 96)
                    if (!isTest) SpeakerButtons(item.spoken, big = false)
                }
                ItemType.LOOK_WRITE ->
                    if (showModel) BigGlyph(item.answer, color = CormenNavy)
                    else if (!isTest && !answered) {
                        OutlinedIconButton(onClick = {
                            showModel = true
                            scope.launch { delay(1500); showModel = false }
                        }, modifier = Modifier.size(64.dp)) { Icon(Icons.Filled.Visibility, null, tint = Muted) }
                    }
                else -> {}
            }
        }

        Box(Modifier.fillMaxWidth().weight(1f, fill = false).aspectRatio(1f), contentAlignment = Alignment.Center) {
            DrawingPad(drawing, Modifier.fillMaxSize(), enabled = !answered && !showModel)
            when (ink.modelState) {
                ModelState.READY -> {}
                ModelState.FAILED -> FilledIconButton(
                    onClick = { scope.launch { ink.ensureModel() } },
                    modifier = Modifier.size(72.dp),
                ) { Icon(Icons.Filled.Refresh, null) }
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CloudDownload, null, tint = Muted, modifier = Modifier.size(48.dp))
                    CircularProgressIndicator(Modifier.padding(8.dp))
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedIconButton(onClick = drawing::undo, enabled = !answered, modifier = Modifier.size(60.dp)) {
                Icon(Icons.AutoMirrored.Filled.Undo, null)
            }
            OutlinedIconButton(onClick = drawing::clear, enabled = !answered, modifier = Modifier.size(60.dp)) {
                Icon(Icons.Filled.DeleteSweep, null)
            }
            FilledIconButton(
                onClick = {
                    busy = true
                    scope.launch {
                        val size = drawing.size
                        val candidates = ink.recognize(drawing.snapshot(), size.width.toFloat(), size.height.toFloat())
                        val ok = candidates.take(3).any { Hangul.sameText(it, item.answer) }
                        busy = false
                        onSubmit(ok, candidates.firstOrNull().orEmpty())
                    }
                },
                enabled = !answered && !busy && !drawing.isEmpty && ink.modelState == ModelState.READY,
                modifier = Modifier.size(76.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Primary),
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(28.dp), color = androidx.compose.ui.graphics.Color.White)
                else Icon(Icons.Filled.Check, null, Modifier.size(38.dp))
            }
        }
    }
}
