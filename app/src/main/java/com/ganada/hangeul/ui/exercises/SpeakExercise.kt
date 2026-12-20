package com.ganada.hangeul.ui.exercises

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ganada.hangeul.audio.SpeechChecker.State
import com.ganada.hangeul.data.Item
import com.ganada.hangeul.ui.BigGlyph
import com.ganada.hangeul.ui.LocalServices
import com.ganada.hangeul.ui.Picture
import com.ganada.hangeul.ui.SpeakerButtons
import com.ganada.hangeul.ui.theme.Bad
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Good
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Muted
import com.ganada.hangeul.ui.theme.Accent
import com.ganada.hangeul.ui.theme.CormenTextTertiary

/** Similitud mínima (a nivel jamo) entre lo que entendió el reconocedor y la frase. */
private const val SPEAK_PASS = 0.8
private const val MAX_TRIES = 3

/**
 * Pronunciación. El alumno lee en voz alta; el reconocedor de voz coreano transcribe y se compara
 * jamo por jamo. Además puede grabarse y escucharse junto al modelo para corregirse de oído.
 * En prueba no se ofrece el audio modelo antes de intentarlo: se evalúa la lectura.
 */
@Composable
fun SpeakExercise(
    item: Item,
    isTest: Boolean,
    answered: Boolean,
    onSubmit: (Boolean, String) -> Unit,
    onSkip: () -> Unit,
) {
    val context = LocalContext.current
    val services = LocalServices.current
    val speech = services.speech
    val recorder = services.recorder
    var tries by remember { mutableIntStateOf(0) }
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var denied by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        denied = !it
    }

    DisposableEffect(item) {
        speech.reset()
        recorder.clear()
        onDispose { speech.reset(); recorder.clear() }
    }

    val state = speech.state
    LaunchedEffect(state) {
        if (state is State.Result && !answered) {
            tries++
            if (state.score >= SPEAK_PASS) onSubmit(true, state.heard)
            else if (tries >= MAX_TRIES) onSubmit(false, state.heard)
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Picture(item.emoji, size = 80)
        BigGlyph(item.text)
        if (!isTest || answered || tries > 0) SpeakerButtons(item.text, big = false)

        // Micrófono: se califica la pronunciación.
        val listening = state is State.Listening
        FilledIconButton(
            onClick = {
                when {
                    !granted -> permission.launch(Manifest.permission.RECORD_AUDIO)
                    listening -> speech.stop()
                    else -> { recorder.release(); speech.listen(item.text) }
                }
            },
            enabled = !answered && !recorder.isRecording,
            modifier = Modifier.size(104.dp).scale(if (listening) 1f + speech.level * 0.25f else 1f),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (listening) Accent else Primary),
        ) { Icon(Icons.Filled.Mic, null, Modifier.size(52.dp)) }

        // Intentos: un punto por intento.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(MAX_TRIES) { i ->
                Icon(Icons.Filled.FiberManualRecord, null, Modifier.size(14.dp), tint = if (i < tries) Bad else Line)
            }
        }

        when (state) {
            is State.Result -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Hearing, null, tint = Muted)
                    Spacer(Modifier.width(8.dp))
                    Text(state.heard, fontSize = 26.sp)
                }
                LinearProgressIndicator(
                    progress = { state.score.toFloat() },
                    modifier = Modifier.fillMaxWidth(0.7f).height(10.dp),
                    color = if (state.score >= SPEAK_PASS) Good else Bad,
                    trackColor = Line,
                )
            }
            is State.Error -> Row(verticalAlignment = Alignment.CenterVertically) {
                // Sin voz detectada o sin coincidencia: se puede volver a intentar.
                Icon(Icons.Filled.Hearing, null, tint = Bad)
                Text(" ?", fontSize = 26.sp, color = Bad)
            }
            else -> {}
        }

        // Grabarse y escucharse, para comparar con el modelo de oído.
        if (!isTest || answered) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedIconButton(
                    onClick = {
                        if (!granted) permission.launch(Manifest.permission.RECORD_AUDIO)
                        else if (recorder.isRecording) recorder.stop()
                        else { speech.stop(); recorder.start() }
                    },
                    enabled = !listening,
                    modifier = Modifier.size(56.dp),
                ) {
                    if (recorder.isRecording) Icon(Icons.Filled.Stop, null, tint = Accent)
                    else Icon(Icons.Filled.FiberManualRecord, null, tint = Accent)
                }
                OutlinedIconButton(
                    onClick = { recorder.play() },
                    enabled = recorder.hasRecording && !recorder.isRecording,
                    modifier = Modifier.size(56.dp),
                ) { Icon(Icons.Filled.PlayArrow, null) }
            }
        }

        // La práctica oral es opcional: siempre se puede omitir sin penalizar.
        // Si el teléfono no puede reconocer voz o no hay permiso, el botón se resalta.
        val unusable = !speech.isAvailable || denied ||
            (state is State.Error && state.code in listOf(
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS,
                SpeechRecognizer.ERROR_CLIENT,
                SpeechRecognizer.ERROR_SERVER,
                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE,
            ))
        if (!answered) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.MicOff, null, tint = if (unusable) Accent else Muted)
                Spacer(Modifier.width(12.dp))
                OutlinedIconButton(onClick = { speech.reset(); recorder.release(); onSkip() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.SkipNext, null, tint = if (unusable) Accent else CormenTextTertiary)
                }
            }
        }
    }
}
