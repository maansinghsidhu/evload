package com.northfield.evload.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.evload.BuildConfig
import com.northfield.evload.domain.model.PanelSurveyInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInUid: String? = null,
    val signedInEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long? = null,
    val statusMessage: String? = null,
)

class CloudSyncRepository(private val context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAuthState() {
        val configured = isFirebaseReady()
        if (!configured) {
            _state.update { it.copy(isFirebaseConfigured = false, signedInUid = null, signedInEmail = null) }
            return
        }
        runCatching {
            val auth = getTenantAuth()
            val user = auth.currentUser
            _state.update {
                it.copy(
                    isFirebaseConfigured = true,
                    signedInUid = user?.uid,
                    signedInEmail = user?.email,
                )
            }
        }.onFailure {
            _state.update { it.copy(isFirebaseConfigured = false) }
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isFirebaseReady()) {
            _state.update { it.copy(statusMessage = "Cloud sync unavailable in offline preview mode") }
            return@withContext Result.failure(IllegalStateException("Firebase not configured"))
        }

        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (webClientIdRes == 0) {
            _state.update {
                it.copy(statusMessage = "Google OAuth Web Client ID not configured; offline local storage active")
            }
            return@withContext Result.failure(IllegalStateException("Missing default_web_client_id"))
        }

        return@withContext runCatching {
            val webClientId = appContext.getString(webClientIdRes)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val auth = getTenantAuth()
            auth.signInWithCredential(firebaseCredential).await()
            refreshAuthState()
            _state.update { it.copy(statusMessage = "Signed in to EVLoad Cloud") }
        }.onFailure { err ->
            _state.update { it.copy(statusMessage = err.localizedMessage ?: "Sign-in cancelled") }
        }
    }

    fun signOut() {
        if (isFirebaseReady()) {
            runCatching { getTenantAuth().signOut() }
        }
        _state.update {
            it.copy(
                signedInUid = null,
                signedInEmail = null,
                statusMessage = "Signed out; local surveys preserved",
            )
        }
    }

    suspend fun syncSurvey(survey: PanelSurveyInput): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isFirebaseReady()) {
            _state.update { it.copy(statusMessage = "Saved locally (cloud offline)") }
            return@withContext Result.failure(IllegalStateException("Firebase not configured"))
        }
        val uid = runCatching { getTenantAuth().currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            _state.update { it.copy(statusMessage = "Sign in inside Settings to sync across devices") }
            return@withContext Result.failure(IllegalStateException("Not signed in"))
        }

        _state.update { it.copy(isSyncing = true) }
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val payload = mapOf(
                "id" to survey.id,
                "projectName" to survey.projectName,
                "address" to survey.address,
                "serviceRatingAmps" to survey.serviceRating.amps,
                "homeSqFt" to survey.homeSqFt,
                "evseAmps" to survey.evseAmperage.continuousAmps,
                "evemsEnabled" to survey.evemsEnabled,
                "oneWayRunFeet" to survey.oneWayRunFeet,
                "updatedAtEpochMs" to System.currentTimeMillis(),
            )
            db.collection("users")
                .document(uid)
                .collection("records")
                .document("ev_site_surveys")
                .collection("items")
                .document(survey.id)
                .set(payload, SetOptions.merge())
                .await()

            val now = System.currentTimeMillis()
            _state.update {
                it.copy(
                    isSyncing = false,
                    lastSyncEpochMs = now,
                    statusMessage = "Synced to tenant DB ${BuildConfig.FIRESTORE_DATABASE_ID}",
                )
            }
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = err.localizedMessage ?: "Cloud sync failed",
                )
            }
        }
    }

    private fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth = FirebaseAuth.getInstance().apply {
        setTenantId(BuildConfig.FIREBASE_TENANT_ID)
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }
}
