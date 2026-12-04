package com.ganada.hangeul.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Práctica oral opcional: si está apagada, no aparecen ejercicios de pronunciación. */
    var oralPractice by mutableStateOf(prefs.getBoolean("oral", true))
        private set

    /** Apodo público en el ranking. */
    var nickname by mutableStateOf(prefs.getString("nick", "").orEmpty())
        private set

    /** Modo de prueba para quien desarrolla: abre todo. Se activa tocando 7 veces el aviso © en 설정. */
    var devUnlock by mutableStateOf(prefs.getBoolean("dev_unlock", false))
        private set

    fun updateOralPractice(on: Boolean) {
        oralPractice = on
        prefs.edit().putBoolean("oral", on).apply()
    }

    fun updateNickname(name: String) {
        nickname = name.trim()
        prefs.edit().putString("nick", nickname).apply()
    }

    fun toggleDevUnlock() {
        devUnlock = !devUnlock
        prefs.edit().putBoolean("dev_unlock", devUnlock).apply()
    }

    /** Apodo por omisión hasta que el usuario elija uno: 학생 + 4 dígitos. */
    fun nicknameOrDefault(): String {
        if (nickname.isEmpty()) updateNickname("학생" + (1000..9999).random())
        return nickname
    }

    companion object {
        const val NICK_MIN = 2
        const val NICK_MAX = 10
    }
}
