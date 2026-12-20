package com.ganada.hangeul.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.online.Leaderboard
import com.ganada.hangeul.online.Leaderboard.Period
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Line
import com.ganada.hangeul.ui.theme.Muted
import com.ganada.hangeul.ui.theme.CormenNavy
import com.ganada.hangeul.ui.theme.CormenTealOnLight
import com.ganada.hangeul.ui.theme.CormenTealSoft
import com.ganada.hangeul.ui.theme.Sora

/** 순위: top 10 de hoy, la semana, el mes y el año. */
@Composable
fun RankingScreen(onEditNickname: () -> Unit) {
    val s = LocalServices.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var reload by remember { mutableIntStateOf(0) }
    val period = Period.entries[tab]

    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var top by remember { mutableStateOf<List<Leaderboard.Entry>>(emptyList()) }
    var mine by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    var myUid by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(period, reload, s.points.version, s.settings.nickname, s.leaderboard.account, s.leaderboard.revision) {
        if (!s.leaderboard.available) { loading = false; return@LaunchedEffect }
        loading = true; failed = false
        try {
            myUid = s.leaderboard.uid()
            top = s.leaderboard.top(period)
            mine = s.leaderboard.myRank(period)
        } catch (e: Exception) {
            failed = true
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
            Text("순위", fontSize = 32.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Surface(onClick = onEditNickname, shape = RoundedCornerShape(50), color = Color.White, border = BorderStroke(1.dp, Line)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Person, null, tint = Primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.settings.nickname.ifEmpty { "?" }, fontSize = 16.sp)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.Edit, null, tint = Muted, modifier = Modifier.size(16.dp))
                }
            }
            IconButton(onClick = { reload++ }) { Icon(Icons.Filled.Refresh, null, tint = Muted) }
        }

        PrimaryTabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
            Period.entries.forEachIndexed { i, p ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(p.label, fontSize = 15.sp) })
            }
        }
        Spacer(Modifier.size(12.dp))

        // Sin sesión de Google se ve el ranking, pero los puntos no se suben.
        if (s.leaderboard.available && !s.leaderboard.signedIn) {
            GoogleSignInButton(Modifier.padding(bottom = 12.dp))
        }

        when {
            !s.leaderboard.available || failed -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.CloudOff, null, tint = Muted, modifier = Modifier.size(64.dp))
            }
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else -> Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                top.forEachIndexed { i, e -> RankRow(i + 1L, e.nickname, e.points, e.uid == myUid) }
                if (top.isEmpty()) Text("🏁", fontSize = 64.sp, modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center)
                val m = mine
                if (m != null && top.none { it.uid == myUid }) {
                    Text("⋯", fontSize = 24.sp, color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    RankRow(m.first, s.settings.nickname, m.second, true)
                }
            }
        }
    }
}

@Composable
private fun RankRow(rank: Long, nickname: String, points: Long, isMe: Boolean) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isMe) CormenTealSoft else Color.White,
        border = BorderStroke(if (isMe) 2.dp else 1.dp, if (isMe) Primary else Line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            val medal = when (rank) { 1L -> "🥇"; 2L -> "🥈"; 3L -> "🥉"; else -> null }
            if (medal != null) Text(medal, fontSize = 28.sp, modifier = Modifier.width(44.dp))
            else Text("$rank", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Muted, modifier = Modifier.width(44.dp))
            Text(nickname, fontSize = 20.sp, fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.Bolt, null, tint = CormenTealOnLight, modifier = Modifier.size(20.dp))
            Text("$points", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (rank <= 3) CormenNavy else Color.Unspecified)
        }
    }
}
