package com.ganada.hangeul.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.ganada.hangeul.audio.KoreanTts
import com.ganada.hangeul.audio.SpeechChecker
import com.ganada.hangeul.audio.VoiceRecorder
import com.ganada.hangeul.data.Curriculum
import com.ganada.hangeul.data.PointsStore
import com.ganada.hangeul.data.ProgressStore
import com.ganada.hangeul.data.Settings
import com.ganada.hangeul.ink.HandwritingRecognizer
import com.ganada.hangeul.online.Leaderboard

/** Servicios compartidos por todas las pantallas. Viven lo mismo que la actividad. */
class AppServices(
    val curriculum: Curriculum,
    val settings: Settings,
    val progress: ProgressStore,
    val points: PointsStore,
    val leaderboard: Leaderboard,
    val tts: KoreanTts,
    val ink: HandwritingRecognizer,
    val speech: SpeechChecker,
    val recorder: VoiceRecorder,
)

val LocalServices = staticCompositionLocalOf<AppServices> { error("AppServices no inicializado") }
