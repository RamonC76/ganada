package com.ganada.hangeul.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.Item
import com.ganada.hangeul.data.ItemType
import com.ganada.hangeul.data.Lesson
import com.ganada.hangeul.ui.exercises.ChooseExercise
import com.ganada.hangeul.ui.exercises.BuildCard
import com.ganada.hangeul.ui.exercises.IntroCard
import com.ganada.hangeul.ui.exercises.SpeakExercise
import com.ganada.hangeul.ui.exercises.StoryCard
import com.ganada.hangeul.ui.exercises.TypeExercise
import com.ganada.hangeul.ui.exercises.WriteExercise
import com.ganada.hangeul.ui.theme.Bad
import com.ganada.hangeul.ui.theme.BadSoft
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Good
import com.ganada.hangeul.ui.theme.GoodSoft
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Accent
import com.ganada.hangeul.ui.theme.Sora

@Composable
fun SessionScreen(lesson: Lesson, isTest: Boolean, onExit: () -> Unit, onFinished: (SessionOutcome) -> Unit) {
    val services = LocalServices.current
    val session = remember(lesson.id, isTest) { Session(lesson, isTest, services.settings.oralPractice) }
    BackHandler(onBack = onExit)

    LaunchedEffect(session.isFinished) {
        if (session.isFinished) onFinished(session.outcome)
    }
    val item = session.current ?: return

    // Al responder se escucha la respuesta correcta: refuerzo sonido ↔ forma ↔ significado.
    LaunchedEffect(session.feedback) {
        if (session.feedback != null) services.tts.speak(answerAudio(item))
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onExit) { Icon(Icons.Filled.Close, null) }
                if (isTest) Icon(Icons.Filled.Quiz, null, tint = Accent, modifier = Modifier.padding(end = 8.dp))
                LinearProgressIndicator(
                    progress = { session.progress },
                    modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)),
                    color = if (isTest) Accent else Good,
                    trackColor = Line,
                )
                Spacer(Modifier.width(12.dp))
                PointsChip(session.earned)
                Spacer(Modifier.width(12.dp))
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                key(session.currentKey) {
                    ExerciseBody(
                        item = item,
                        isTest = isTest,
                        answered = session.feedback != null,
                        onSubmit = session::submit,
                        onSkip = session::skip,
                    )
                }
            }
            if (!item.type.isGraded) {
                ContinueButton(onClick = session::next, modifier = Modifier.padding(16.dp))
            }
        }

        AnimatedVisibility(
            visible = session.feedback != null,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
        ) {
            val fb = session.feedback
            if (fb != null) FeedbackPanel(item, fb, onNext = session::next)
        }
    }
}

private fun answerAudio(item: Item): String = when (item.type) {
    ItemType.SENTENCE_CHOOSE, ItemType.SENTENCE_TYPE -> item.prompt.replace("___", item.answer)
    ItemType.SPEAK -> item.text
    else -> item.spoken
}

private fun answerText(item: Item): String = when (item.type) {
    ItemType.SENTENCE_CHOOSE, ItemType.SENTENCE_TYPE -> item.prompt.replace("___", item.answer)
    ItemType.SPEAK -> item.text
    else -> item.answer
}

@Composable
private fun ExerciseBody(
    item: Item,
    isTest: Boolean,
    answered: Boolean,
    onSubmit: (Boolean, String) -> Unit,
    onSkip: () -> Unit,
) {
    when (item.type) {
        ItemType.INTRO -> IntroCard(item)
        ItemType.BUILD -> BuildCard(item)
        ItemType.STORY -> StoryCard(item)
        ItemType.LISTEN_CHOOSE, ItemType.PICTURE_CHOOSE, ItemType.TEXT_PICTURE, ItemType.SENTENCE_CHOOSE ->
            ChooseExercise(item, answered, onSubmit)
        ItemType.LISTEN_WRITE, ItemType.LOOK_WRITE, ItemType.PICTURE_WRITE ->
            WriteExercise(item, isTest, answered, onSubmit)
        ItemType.PICTURE_TYPE, ItemType.LISTEN_TYPE, ItemType.SENTENCE_TYPE ->
            TypeExercise(item, isTest, answered, onSubmit)
        ItemType.SPEAK -> SpeakExercise(item, isTest, answered, onSubmit, onSkip)
    }
}

@Composable
fun ContinueButton(onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Primary) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(30.dp))
    }
}

@Composable
private fun FeedbackPanel(item: Item, fb: Feedback, onNext: () -> Unit) {
    val bg = if (fb.correct) GoodSoft else BadSoft
    val fg = if (fb.correct) Good else Bad
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(bg)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (fb.correct) Icons.Filled.CheckCircle else Icons.Filled.Cancel, null, tint = fg, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(12.dp))
            Text(if (fb.correct) "맞아요!" else "정답", color = fg, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (fb.points > 0) Text("+${fb.points}", color = fg, fontSize = 24.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Picture(item.emoji, size = 40)
            if (item.emoji.isNotEmpty()) Spacer(Modifier.width(8.dp))
            Text(answerText(item), fontSize = 30.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            SpeakerButtons(answerAudio(item), big = false)
        }
        if (!fb.correct && fb.given.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Cancel, null, tint = fg.copy(alpha = 0.6f), modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(fb.given, fontSize = 22.sp, color = fg.copy(alpha = 0.8f))
            }
        }
        ContinueButton(onNext, color = fg)
    }
}
