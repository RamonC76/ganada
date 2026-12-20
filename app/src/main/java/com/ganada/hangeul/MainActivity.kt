package com.ganada.hangeul

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.ganada.hangeul.audio.KoreanTts
import com.ganada.hangeul.audio.SpeechChecker
import com.ganada.hangeul.audio.VoiceRecorder
import com.ganada.hangeul.data.CurriculumLoader
import com.ganada.hangeul.data.PASS_SCORE
import com.ganada.hangeul.data.PointRules
import com.ganada.hangeul.data.PointsStore
import com.ganada.hangeul.data.ProgressStore
import com.ganada.hangeul.data.Reward
import com.ganada.hangeul.data.Settings
import com.ganada.hangeul.ink.HandwritingRecognizer
import com.ganada.hangeul.online.Leaderboard
import com.ganada.hangeul.ui.AppServices
import com.ganada.hangeul.ui.HomeScreen
import com.ganada.hangeul.ui.LocalServices
import com.ganada.hangeul.ui.NicknameScreen
import com.ganada.hangeul.ui.ProgressScreen
import com.ganada.hangeul.ui.RankingScreen
import com.ganada.hangeul.ui.ResultScreen
import com.ganada.hangeul.ui.SessionOutcome
import com.ganada.hangeul.ui.SessionScreen
import com.ganada.hangeul.ui.SettingsScreen
import com.ganada.hangeul.ui.UnitScreen
import com.ganada.hangeul.ui.theme.GanadaTheme
import kotlinx.coroutines.launch
import com.ganada.hangeul.ui.theme.Primary

class MainActivity : ComponentActivity() {
    private lateinit var services: AppServices

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val curriculum = CurriculumLoader.load(this)
        val settings = Settings(this)
        services = AppServices(
            curriculum = curriculum,
            settings = settings,
            progress = ProgressStore(this, curriculum, settings),
            points = PointsStore(this),
            leaderboard = Leaderboard(this),
            tts = KoreanTts(this),
            ink = HandwritingRecognizer(),
            speech = SpeechChecker(this),
            recorder = VoiceRecorder(this),
        )

        setContent {
            GanadaTheme {
                CompositionLocalProvider(LocalServices provides services) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        LaunchedEffect(Unit) { services.ink.ensureModel() }
                        App()
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        services.tts.shutdown()
        services.speech.stop()
        services.recorder.release()
        services.ink.close()
        super.onDestroy()
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    LEARN("배우기", Icons.AutoMirrored.Filled.MenuBook),
    PROGRESS("내 기록", Icons.Filled.Insights),
    RANKING("순위", Icons.Filled.EmojiEvents),
}

/** Puntos extra al terminar: lección completa/perfecta, prueba aprobada/perfecta. */
private fun completionBonus(isTest: Boolean, outcome: SessionOutcome, alreadyPassed: Boolean): Int = when {
    // Repetir una prueba ya aprobada no vuelve a dar el bono: evita inflar el ranking.
    isTest && alreadyPassed -> 0
    isTest -> (if (outcome.score >= PASS_SCORE) PointRules.TEST_PASSED else 0) +
        (if (outcome.score >= 100) PointRules.TEST_PERFECT else 0)
    else -> PointRules.LESSON_DONE + (if (outcome.mistakes == 0) PointRules.LESSON_PERFECT else 0)
}

/** Navegación por estado: pestañas (배우기 · 내 기록 · 순위) → unidad → sesión → resultado. */
@Composable
private fun App() {
    val services = LocalServices.current
    val scope = rememberCoroutineScope()
    val units = services.curriculum.levels.flatMap { it.units }
    var tab by rememberSaveable { mutableStateOf(Tab.LEARN) }
    var overlay by rememberSaveable { mutableStateOf<String?>(null) } // "settings" | "nickname"
    var unitId by rememberSaveable { mutableStateOf<String?>(null) }
    var sessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var isTest by rememberSaveable { mutableStateOf(false) }
    var resultScore by rememberSaveable { mutableStateOf<Int?>(null) }
    var resultEarned by rememberSaveable { mutableIntStateOf(0) }
    var resultStreakBonus by rememberSaveable { mutableIntStateOf(0) }
    var resultStreak by rememberSaveable { mutableIntStateOf(0) }
    var attempt by rememberSaveable { mutableIntStateOf(0) }

    val unit = units.firstOrNull { it.id == unitId }
    val lesson = unit?.let { u -> (u.lessons + listOfNotNull(u.test)).firstOrNull { it.id == sessionId } }

    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        when {
            overlay == "nickname" -> NicknameScreen(onDone = { overlay = if (tab == Tab.RANKING) null else "settings" })
            overlay == "settings" -> SettingsScreen(onBack = { overlay = null }, onEditNickname = { overlay = "nickname" })
            lesson != null && resultScore != null -> ResultScreen(
                isTest = isTest,
                score = resultScore!!,
                reward = Reward(resultEarned, resultStreakBonus, resultStreak),
                onDone = { sessionId = null; resultScore = null },
                onRetry = { resultScore = null; attempt++ },
            )
            lesson != null -> key(attempt) {
                SessionScreen(
                    lesson = lesson,
                    isTest = isTest,
                    onExit = { services.tts.stop(); sessionId = null },
                    onFinished = { outcome ->
                        val alreadyPassed = isTest && services.progress.testScore(lesson.id) >= PASS_SCORE
                        if (isTest) services.progress.recordTest(lesson.id, outcome.score)
                        else services.progress.markLessonDone(lesson.id)
                        val earned = outcome.earned + completionBonus(isTest, outcome, alreadyPassed)
                        val reward = services.points.add(earned)
                        scope.launch {
                            runCatching { services.leaderboard.push(reward.total, services.settings.nicknameOrDefault()) }
                        }
                        resultEarned = reward.earned
                        resultStreakBonus = reward.streakBonus
                        resultStreak = reward.streak
                        resultScore = outcome.score
                    },
                )
            }
            unit != null && tab == Tab.LEARN -> UnitScreen(
                unit = unit,
                onBack = { unitId = null },
                onStart = { l, test -> sessionId = l.id; isTest = test; resultScore = null },
            )
            else -> Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (tab) {
                        Tab.LEARN -> HomeScreen(onOpenUnit = { unitId = it.id }, onOpenSettings = { overlay = "settings" })
                        Tab.PROGRESS -> ProgressScreen()
                        Tab.RANKING -> RankingScreen(onEditNickname = { overlay = "nickname" })
                    }
                }
                NavigationBar(containerColor = Color.White) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t; unitId = null },
                            icon = { Icon(t.icon, null) },
                            label = { Text(t.label) },
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(selectedIconColor = Primary, selectedTextColor = Primary),
                        )
                    }
                }
            }
        }
    }
}
