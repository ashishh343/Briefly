package com.ashish.briefly.data.auth

import android.app.Activity
import com.ashish.briefly.BuildConfig
import com.ashish.briefly.data.remote.dto.UserDto
import com.ashish.briefly.domain.auth.AuthState
import com.ashish.briefly.domain.auth.AuthUser
import com.ashish.briefly.domain.result.AppResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class FirebaseAuthRepository @Inject constructor() : AuthRepository {

    private val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    private val firestore: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun initializeAuth(): AppResult<AuthUser> {
        return try {
            val existing = auth.currentUser
            val user = if (existing != null) {
                mapFirebaseUser(existing, isGuest = existing.isAnonymous)
            } else {
                val result = auth.signInAnonymously().await()
                mapFirebaseUser(result.user!!, isGuest = true).also { ensureUserDocument(it) }
            }
            _authState.value = AuthState.Authenticated(user)
            AppResult.Success(user)
        } catch (e: Exception) {
            val fallback = AuthUser("local_guest", "Guest Reader", null, null, isGuest = true)
            _authState.value = AuthState.Authenticated(fallback)
            AppResult.Success(fallback)
        }
    }

    override suspend fun continueAsGuest(): AppResult<AuthUser> = initializeAuth()

    override suspend fun signInWithGoogle(idToken: String): AppResult<AuthUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val current = auth.currentUser
            val result = if (current?.isAnonymous == true) {
                current.linkWithCredential(credential).await()
            } else {
                auth.signInWithCredential(credential).await()
            }
            val user = mapFirebaseUser(result.user!!, isGuest = false)
            ensureUserDocument(user, providers = listOf("google"))
            _authState.value = AuthState.Authenticated(user)
            AppResult.Success(user)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Google sign-in failed", e)
        }
    }

    override suspend fun sendPhoneOtp(phoneNumber: String, activity: Activity): AppResult<String> {
        return suspendCancellableCoroutine { cont ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    if (cont.isActive) cont.resume(AppResult.Error("Auto-verification triggered; enter code manually"))
                }

                override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                    if (cont.isActive) cont.resume(AppResult.Error(e.message ?: "Phone verification failed", e))
                }

                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    if (cont.isActive) cont.resume(AppResult.Success(verificationId))
                }
            }
            PhoneAuthProvider.verifyPhoneNumber(
                PhoneAuthOptions.newBuilder(auth)
                    .setPhoneNumber(phoneNumber)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(activity)
                    .setCallbacks(callbacks)
                    .build()
            )
        }
    }

    override suspend fun verifyPhoneOtp(verificationId: String, code: String): AppResult<AuthUser> {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            val current = auth.currentUser
            val result = if (current?.isAnonymous == true) {
                current.linkWithCredential(credential).await()
            } else {
                auth.signInWithCredential(credential).await()
            }
            val user = mapFirebaseUser(result.user!!, isGuest = false)
            ensureUserDocument(user, providers = listOf("phone"))
            _authState.value = AuthState.Authenticated(user)
            AppResult.Success(user)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Invalid OTP", e)
        }
    }

    override suspend fun signOut(): AppResult<Unit> {
        return try {
            auth.signOut()
            initializeAuth()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Sign out failed", e)
        }
    }

    override fun demoSignIn(): AppResult<AuthUser> =
        AppResult.Error("Demo sign-in is only available in local mode")

    override fun currentUser(): AuthUser? = when (val state = _authState.value) {
        is AuthState.Authenticated -> state.user
        else -> null
    }

    override fun canPerformAuthenticatedAction(): Boolean {
        val user = currentUser()
        return user != null && !user.isGuest
    }

    private suspend fun ensureUserDocument(user: AuthUser, providers: List<String> = listOf("anonymous")) {
        if (!BuildConfig.USE_FIREBASE || user.uid == "local_guest") return
        val doc = UserDto(
            uid = user.uid,
            displayName = user.displayName.orEmpty(),
            email = user.email.orEmpty(),
            photoUrl = user.photoUrl.orEmpty(),
            authProviders = providers,
            role = if (user.isExpert) "expert" else "reader",
            isGuest = user.isGuest,
            interests = emptyList()
        )
        firestore.collection(USERS).document(user.uid)
            .set(doc, SetOptions.merge())
            .await()
    }

    private suspend fun mapFirebaseUser(firebaseUser: FirebaseUser, isGuest: Boolean): AuthUser {
        val role = if (BuildConfig.USE_FIREBASE) {
            runCatching {
                firestore.collection(USERS).document(firebaseUser.uid).get().await()
                    .getString("role")
            }.getOrNull()
        } else null

        return AuthUser(
            uid = firebaseUser.uid,
            displayName = firebaseUser.displayName,
            email = firebaseUser.email,
            photoUrl = firebaseUser.photoUrl?.toString(),
            isGuest = isGuest,
            isExpert = role == "expert"
        )
    }

    companion object {
        const val USERS = "users"
    }
}
