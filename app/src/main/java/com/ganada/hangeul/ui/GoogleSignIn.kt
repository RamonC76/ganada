package com.ganada.hangeul.ui

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganada.hangeul.ui.theme.Primary
import kotlinx.coroutines.launch
import com.ganada.hangeul.ui.theme.Sora

/** Botón "Iniciar sesión con Google" para el ranking. */
@Composable
fun GoogleSignInButton(modifier: Modifier = Modifier) {
    val s = LocalServices.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }

    Surface(
        onClick = {
            if (busy) return@Surface
            busy = true
            scope.launch {
                try {
                    s.leaderboard.signIn(context)
                } catch (e: Exception) {
                    Log.w("GoogleSignIn", "Fallo al iniciar sesión", e)
                    Toast.makeText(context, "No se pudo iniciar sesión con Google", Toast.LENGTH_LONG).show()
                }
                busy = false
            }
        },
        shape = RoundedCornerShape(50),
        color = Color.White,
        border = BorderStroke(2.dp, Primary),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            if (busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text("G", fontSize = 22.sp, fontFamily = Sora, fontWeight = FontWeight.ExtraBold, color = Primary)
            Spacer(Modifier.width(12.dp))
            Text("Google 로그인", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.Login, null, tint = Primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.weight(1f))
        }
    }
}
