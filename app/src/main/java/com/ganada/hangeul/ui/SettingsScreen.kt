package com.ganada.hangeul.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.AboutInfo
import com.ganada.hangeul.BuildConfig
import com.ganada.hangeul.R
import com.ganada.hangeul.ui.theme.Primary
import com.ganada.hangeul.ui.theme.Muted
import com.ganada.hangeul.ui.theme.Accent
import kotlinx.coroutines.launch
import com.ganada.hangeul.ui.theme.CormenNavy
import com.ganada.hangeul.ui.theme.CormenNavyDeep
import com.ganada.hangeul.ui.theme.CormenTealBright
import com.ganada.hangeul.ui.theme.Inter
import com.ganada.hangeul.ui.theme.Sora

/** 설정: práctica oral opcional, apodo y 정보 (acerca de). */
@Composable
fun SettingsScreen(onBack: () -> Unit, onEditNickname: () -> Unit) {
    val s = LocalServices.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var versionTaps by remember { mutableIntStateOf(0) }
    BackHandler(onBack = onBack)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
            Text("설정", fontSize = 30.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold)
        }

        Section {
            // Práctica oral opcional: apagada, no aparecen ejercicios de pronunciación.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Mic, null, tint = Primary, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("말하기 연습", fontSize = 20.sp, modifier = Modifier.weight(1f))
                Switch(checked = s.settings.oralPractice, onCheckedChange = s.settings::updateOralPractice)
            }
        }
        Section(onClick = onEditNickname) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, null, tint = Primary, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("별명", fontSize = 20.sp)
                Spacer(Modifier.weight(1f))
                Text(s.settings.nickname.ifEmpty { "?" }, fontSize = 18.sp, color = Muted)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.Edit, null, tint = Muted, modifier = Modifier.size(18.dp))
            }
        }
        // Cuenta de Google del ranking.
        if (s.leaderboard.available) {
            val account = s.leaderboard.account
            if (account == null) GoogleSignInButton()
            else Section {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, null, tint = Primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(account, fontSize = 16.sp, color = Muted, modifier = Modifier.weight(1f))
                    IconButton(onClick = { scope.launch { s.leaderboard.signOut(context) } }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "로그아웃", tint = Accent)
                    }
                }
            }
        }

        // 정보 — datos de la empresa.
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
            Icon(Icons.Filled.Info, null, tint = Muted)
            Spacer(Modifier.width(8.dp))
            Text("정보", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Section {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("가나다", fontSize = 34.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold, color = CormenNavy)
                Text(
                    "v${BuildConfig.VERSION_NAME}",
                    fontSize = 15.sp, color = Muted,
                    modifier = Modifier.padding(4.dp),

                )
                Spacer(Modifier.size(16.dp))
                Surface(shape = RoundedCornerShape(18.dp), color = CormenNavyDeep) {
                    Row(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_logo_icon), null, Modifier.size(44.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("CorMen", fontSize = 22.sp, fontFamily = Sora, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("DATA", fontSize = 12.sp, fontFamily = Inter, fontWeight = FontWeight.SemiBold, color = CormenTealBright, letterSpacing = 3.5.sp)
                        }
                    }
                }
                Spacer(Modifier.size(10.dp))
                Text(AboutInfo.TAGLINE, fontSize = 15.sp, color = Muted)
                Text(AboutInfo.COUNTRY, fontSize = 15.sp, color = Muted)
            }
        }
        if (AboutInfo.WEBSITE.isNotBlank()) LinkRow(Icons.Filled.Public, AboutInfo.WEBSITE) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AboutInfo.WEBSITE)))
        }
        if (AboutInfo.EMAIL.isNotBlank()) LinkRow(Icons.Filled.Email, AboutInfo.EMAIL) {
            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${AboutInfo.EMAIL}")))
        }
        if (AboutInfo.PRIVACY_URL.isNotBlank()) LinkRow(Icons.Filled.Policy, "Aviso de privacidad") {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AboutInfo.PRIVACY_URL)))
        }

        // 7 toques en el aviso de derechos: modo de prueba que abre todos los niveles.
        Surface(
            onClick = {
                versionTaps++
                if (versionTaps >= 7) { versionTaps = 0; s.settings.toggleDevUnlock() }
            },
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                if (s.settings.devUnlock) Icon(Icons.Filled.LockOpen, null, tint = Accent, modifier = Modifier.size(16.dp))
                Text(
                    "© ${java.time.Year.now().value} ${AboutInfo.COMPANY}. Todos los derechos reservados.",
                    fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun Section(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val mod = Modifier.fillMaxWidth()
    if (onClick != null) {
        Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 1.dp, modifier = mod) {
            Column(Modifier.padding(16.dp)) { content() }
        }
    } else {
        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 1.dp, modifier = mod) {
            Column(Modifier.padding(16.dp)) { content() }
        }
    }
}

@Composable
private fun LinkRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    Section(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Primary)
            Spacer(Modifier.width(12.dp))
            Text(text, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.OpenInNew, null, tint = Muted, modifier = Modifier.size(18.dp))
        }
    }
}
