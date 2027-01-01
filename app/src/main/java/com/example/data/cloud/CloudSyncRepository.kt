package com.example.data.cloud

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.annotation.Keep
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.local.UserSettingsState
import com.example.domain.AlertMode
import com.example.domain.AppThemeId
import com.example.domain.AsrMethod
import com.example.domain.CalculationMethod
import com.example.domain.PrayerOffsets
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        if (task.isCanceled) {
            cont.cancel()
        } else {
            val ex = task.exception
            if (ex != null) {
                cont.resumeWithException(ex)
            } else {
                cont.resume(task.result)
            }
        }
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Keep
@IgnoreExtraProperties
data class SyncedUserSettingsDto(
    val userId: String = "",
    val displayName: String? = null,
    val cityId: String = "makkah",
    val cityName: String = "مكة المكرمة",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val timezoneOffsetHours: Double = 3.0,
    val calculationMethod: String = "UMM_AL_QURA",
    val asrMethod: String = "STANDARD",
    val offsetFajr: Long = 0L,
    val offsetSunrise: Long = 0L,
    val offsetDhuhr: Long = 0L,
    val offsetAsr: Long = 0L,
    val offsetMaghrib: Long = 0L,
    val offsetIsha: Long = 0L,
    val muazzinId: String = "adhan_makkah",
    val alertMode: String = "SOUND",
    val themeId: String = "ISLAMIC_GREEN",
    val fontScale: Double = 1.0,
    val use24Hour: Boolean = false,
    val quranLastSurahId: Long = 1L,
    val quranLastPage: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google قبل المزامنة.")

    suspend fun uploadSettings(local: UserSettingsState, displayName: String?): Result<Long> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val existingSnap = docRef.get().awaitTask()
            val baseMap = mutableMapOf<String, Any?>(
                "cityId" to local.cityId.take(64).ifBlank { "makkah" },
                "cityName" to local.cityName.take(80).ifBlank { "مكة المكرمة" },
                "latitude" to local.latitude.coerceIn(-90.0, 90.0),
                "longitude" to local.longitude.coerceIn(-180.0, 180.0),
                "timezoneOffsetHours" to local.timezoneOffsetHours.coerceIn(-12.0, 14.0),
                "calculationMethod" to local.calculationMethod.id,
                "asrMethod" to local.asrMethod.id,
                "offsetFajr" to local.offsets.fajr.coerceIn(-60, 60),
                "offsetSunrise" to local.offsets.sunrise.coerceIn(-60, 60),
                "offsetDhuhr" to local.offsets.dhuhr.coerceIn(-60, 60),
                "offsetAsr" to local.offsets.asr.coerceIn(-60, 60),
                "offsetMaghrib" to local.offsets.maghrib.coerceIn(-60, 60),
                "offsetIsha" to local.offsets.isha.coerceIn(-60, 60),
                "muazzinId" to local.muazzinId.take(64).ifBlank { "adhan_makkah" },
                "alertMode" to local.alertMode.id,
                "themeId" to local.themeId.id,
                "fontScale" to local.fontScale.toDouble().coerceIn(0.85, 1.5),
                "use24Hour" to local.use24Hour,
                "quranLastSurahId" to local.quranLastSurahId.coerceIn(1, 114),
                "quranLastPage" to local.quranLastPage.coerceIn(1, 604),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!displayName.isNullOrBlank()) {
                baseMap["displayName"] = displayName.take(120)
            }

            if (existingSnap.exists()) {
                @Suppress("UNCHECKED_CAST")
                val updatePayload = baseMap.filterValues { it != null } as Map<String, Any>
                docRef.update(updatePayload).awaitTask()
            } else {
                baseMap["userId"] = uid
                baseMap["createdAt"] = FieldValue.serverTimestamp()
                @Suppress("UNCHECKED_CAST")
                val createPayload = baseMap.filterValues { it != null } as Map<String, Any>
                docRef.set(createPayload).awaitTask()
            }
            Result.success(System.currentTimeMillis())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun downloadSettings(): Result<UserSettingsState?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().awaitTask()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val data = snap.data ?: return Result.success(null)
            val parsed = UserSettingsState(
                cityId = (data["cityId"] as? String).orEmpty().ifBlank { "makkah" },
                cityName = (data["cityName"] as? String).orEmpty().ifBlank { "مكة المكرمة" },
                latitude = (data["latitude"] as? Number)?.toDouble() ?: 21.4225,
                longitude = (data["longitude"] as? Number)?.toDouble() ?: 39.8262,
                timezoneOffsetHours = (data["timezoneOffsetHours"] as? Number)?.toDouble() ?: 3.0,
                calculationMethod = CalculationMethod.fromId((data["calculationMethod"] as? String).orEmpty()),
                asrMethod = AsrMethod.fromId((data["asrMethod"] as? String).orEmpty()),
                offsets = PrayerOffsets(
                    fajr = (data["offsetFajr"] as? Number)?.toInt() ?: 0,
                    sunrise = (data["offsetSunrise"] as? Number)?.toInt() ?: 0,
                    dhuhr = (data["offsetDhuhr"] as? Number)?.toInt() ?: 0,
                    asr = (data["offsetAsr"] as? Number)?.toInt() ?: 0,
                    maghrib = (data["offsetMaghrib"] as? Number)?.toInt() ?: 0,
                    isha = (data["offsetIsha"] as? Number)?.toInt() ?: 0
                ),
                muazzinId = (data["muazzinId"] as? String).orEmpty().ifBlank { "adhan_makkah" },
                alertMode = AlertMode.fromId((data["alertMode"] as? String).orEmpty()),
                themeId = AppThemeId.fromId((data["themeId"] as? String).orEmpty()),
                fontScale = ((data["fontScale"] as? Number)?.toFloat() ?: 1.0f).coerceIn(0.85f, 1.5f),
                use24Hour = (data["use24Hour"] as? Boolean) ?: false,
                quranLastSurahId = ((data["quranLastSurahId"] as? Number)?.toInt() ?: 1).coerceIn(1, 114),
                quranLastPage = ((data["quranLastPage"] as? Number)?.toInt() ?: 1).coerceIn(1, 604),
                lastSyncedAtMillis = snap.getTimestamp(
                    "updatedAt",
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.toDate()?.time ?: System.currentTimeMillis()
            )
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }
}

fun attemptSilentGoogleSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignedIn: (FirebaseUser) -> Unit
) {
    val current = Firebase.auth.currentUser
    if (current != null) {
        onSignedIn(current)
        return
    }
    val activity = context.findActivity() ?: return
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        return
    }
    val option = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()
    scope.launch {
        try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val result = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .awaitTask()
                result.user?.let(onSignedIn)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Silent check stays quiet on unauthenticated devices
        }
    }
}

fun launchInteractiveGoogleSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSuccess: (FirebaseUser) -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
) {
    val activity = context.findActivity() ?: run {
        onError("تعذّر فتح نافذة تسجيل الدخول")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onError("إعدادات Google Sign-In غير مكتملة")
        return
    }
    val option = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()
    scope.launch {
        try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val result = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .awaitTask()
                val user = result.user
                if (user != null) {
                    onSuccess(user)
                } else {
                    onError("لم يتم استلام بيانات الحساب")
                }
            } else {
                onError("نوع بيانات الاعتماد غير مدعوم")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onError(e.localizedMessage ?: "تعذّر تسجيل الدخول بحساب Google")
        }
    }
}

fun signOutGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onComplete: () -> Unit
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onComplete()
            }
        }
    }
}
