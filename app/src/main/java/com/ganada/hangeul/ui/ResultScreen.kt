package com.ganada.hangeul.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.data.PASS_SCORE
import com.ganada.hangeul.data.Reward
import com.ganada.hangeul.data.starsFor
import com.ganada.hangeul.ui.theme.Bad
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Good
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.CormenCoral
import com.ganada.hangeul.ui.theme.CormenCoralOnLight
import com.ganada.hangeul.ui.theme.CormenTealOnLight
import com.ganada.hangeul.ui.theme.Ink
import com.ganada.hangeul.ui.theme.Sora

@Composable
fun ResultScreen(isTest: Boolean, score: Int, reward: Reward, onDone: () -> Unit, onRetry: () -> Unit) {
    BackHandler(onBack = onDone)
    val passed = !isTest || score >= PASS_SCORE
    val stars = starsFor(score)
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(if (passed) "🎉" else "💪", fontSize = 88.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                !isTest -> "잘했어요!"
                passed -> "합격!"
                else -> "다시 해 봐요"
            },
            fontSize = 34.sp, fontWeight = FontWeight.Bold, color = if (passed) Good else Bad,
        )
        Spacer(Modifier.height(12.dp))
        Text("$score", fontSize = 60.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold)
        Row {
            repeat(3) { Icon(Icons.Filled.Star, null, Modifier.size(44.dp), tint = if (it < stars) CormenCoral else Line) }
        }
        Spacer(Modifier.height(24.dp))

        // Puntos ganados y bono de racha.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Bolt, null, tint = CormenTealOnLight, modifier = Modifier.size(36.dp))
            Text("+${reward.earned}", fontSize = 30.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold, color = Ink)
        }
        if (reward.streakBonus > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocalFireDepartment, null, tint = CormenCoralOnLight, modifier = Modifier.size(30.dp))
                Text("${reward.streak}  +${reward.streakBonus}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
        }

        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.Center) {
            OutlinedIconButton(onClick = onRetry, modifier = Modifier.size(72.dp)) {
                Icon(Icons.Filled.Refresh, null, Modifier.size(36.dp))
            }
            Spacer(Modifier.width(24.dp))
            FilledIconButton(
                onClick = onDone, modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Primary),
            ) { Icon(Icons.Filled.Home, null, Modifier.size(36.dp)) }
        }
    }
}
