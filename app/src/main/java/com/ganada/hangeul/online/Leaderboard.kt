package com.ganada.hangeul.online

import com.ganada.hangeul.R
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.IsoFields
import java.util.Locale

/**
 * Ranking público en Firestore. Cada periodo es una colección:
 *   boards/{periodo}/entries/{uid} = { nickname, points, updated }
 * Ej.: d2026-12-04, w2026-49, m2026-12, y2026.
 * Leer es público; para sumar puntos hay que iniciar sesión con Google.
 * En el ranking solo se publica el apodo, nunca el nombre ni el correo de Google.
 */
class Leaderboard(context: Context) {
    enum class Period(val label: String) { DAY("오늘"), WEEK("이번 주"), MONTH("이번 달"), YEAR("올해") }

    data class Entry(val uid: String, val nickname: String, val points: Long)

    /** Falso si la app se compiló sin google-services.json. */
    val available: Boolean = FirebaseApp.getApps(context).isNotEmpty()

    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    /**
     * ID de cliente web (OAuth) que el plugin de Google Services genera desde google-services.json.
     * Solo existe si el proveedor Google está activado en Firebase y el JSON se descargó después.
     */
    private val webClientId: String? = context.resources
        .getIdentifier("default_web_client_id", "string", context.resources.getResourcePackageName(R.string.app_name))
        .takeIf { it != 0 }?.let(context::getString)

    /** Correo de la cuenta de Google con sesión iniciada, o null. Es estado de Compose. */
    var account by mutableStateOf<String?>(null)
        private set

    init {
        if (available) auth.addAuthStateListener { a ->
            account = a.currentUser?.takeUnless { it.isAnonymous }?.let { it.email ?: it.uid }
        }
    }

    val signedIn: Boolean get() = account != null

    /** Sube cada vez que el servidor ya tiene datos nuevos; las pantallas lo usan para recargar. */
    var revision by mutableIntStateOf(0)
        private set

    /** Para escrituras que deben terminar aunque se cierre la pantalla que las pidió. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun uid(): String? = if (available) auth.currentUser?.takeUnless { it.isAnonymous }?.uid else null

    /**
     * Muestra el selector de cuentas de Google. Necesita el contexto de la actividad.
     * Devuelve false si el usuario lo cerró; lanza excepción ante errores reales.
     */
    suspend fun signIn(activity: Context): Boolean {
        check(available) { "Firebase no está configurado" }
        val clientId = checkNotNull(webClientId) {
            "Falta default_web_client_id: activa Google en Firebase Authentication y vuelve a descargar google-services.json"
        }
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()
        val credential = try {
            CredentialManager.create(activity).getCredential(activity, request).credential
        } catch (e: GetCredentialCancellationException) {
            return false
        }
        check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "Credencial inesperada: ${credential.type}"
        }
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        return true
    }

    suspend fun signOut(context: Context) {
        if (!available) return
        auth.signOut()
        // Para que la próxima vez vuelva a preguntar qué cuenta usar.
        runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
    }

    private fun entries(period: Period, now: ZonedDateTime = ZonedDateTime.now(ZONE)) =
        db.collection("boards").document(periodId(period, now)).collection("entries")

    /**
     * Suma puntos en los cuatro periodos a la vez. Sin conexión, Firestore lo envía después.
     * Sin sesión de Google no se envía nada.
     */
    suspend fun push(points: Int, nickname: String) {
        if (points <= 0) return
        val uid = uid() ?: return
        val now = ZonedDateTime.now(ZONE)
        val batch = db.batch()
        for (p in Period.entries) {
            batch.set(
                entries(p, now).document(uid),
                mapOf(
                    "nickname" to nickname,
                    "points" to FieldValue.increment(points.toLong()),
                    "updated" to FieldValue.serverTimestamp(),
                ),
                SetOptions.merge(),
            )
        }
        batch.commit().await()
        revision++
    }

    /**
     * Cambia el apodo en los periodos vigentes donde ya hay registro.
     * Corre en el alcance del Leaderboard: no se cancela al cerrar la pantalla del apodo.
     */
    fun rename(nickname: String) {
        val uid = uid() ?: return
        scope.launch {
            try {
                val now = ZonedDateTime.now(ZONE)
                val docs = Period.entries.map { entries(it, now).document(uid) }
                    .filter { it.get().await().exists() }
                if (docs.isEmpty()) return@launch
                val batch = db.batch()
                docs.forEach { batch.update(it, "nickname", nickname) }
                batch.commit().await()
                revision++
            } catch (e: Exception) {
                Log.w("Leaderboard", "No se pudo cambiar el apodo en el ranking", e)
            }
        }
    }

    suspend fun top(period: Period, limit: Long = 10): List<Entry> {
        if (!available) return emptyList()
        return entries(period).orderBy("points", Query.Direction.DESCENDING).limit(limit).get().await()
            .documents.map { Entry(it.id, it.getString("nickname").orEmpty(), it.getLong("points") ?: 0) }
    }

    /** Lugar y puntos propios en el periodo (null si aún no tiene puntos). */
    suspend fun myRank(period: Period): Pair<Long, Long>? {
        val uid = uid() ?: return null
        val col = entries(period)
        val mine = col.document(uid).get().await().getLong("points") ?: return null
        val above = col.whereGreaterThan("points", mine).count().get(AggregateSource.SERVER).await().count
        return (above + 1) to mine
    }

    companion object {
        /** Los periodos se cortan con la hora del centro de México. */
        val ZONE: ZoneId = ZoneId.of("America/Mexico_City")

        fun periodId(p: Period, t: ZonedDateTime): String = when (p) {
            Period.DAY -> "d" + t.toLocalDate()
            Period.WEEK -> "w%d-%02d".format(Locale.ROOT, t.get(IsoFields.WEEK_BASED_YEAR), t.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR))
            Period.MONTH -> "m%d-%02d".format(Locale.ROOT, t.year, t.monthValue)
            Period.YEAR -> "y${t.year}"
        }
    }
}
