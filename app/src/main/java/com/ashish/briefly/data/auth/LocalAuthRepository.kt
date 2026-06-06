package com.ashish.briefly.data.auth

import android.app.Activity
import com.ashish.briefly.domain.auth.AuthState
import com.ashish.briefly.domain.auth.AuthUser
import com.ashish.briefly.domain.result.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalAuthRepository @Inject constructor() : AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private var demoUser: AuthUser? = null

    override suspend fun initializeAuth(): AppResult<AuthUser> {
        val guest = demoUser ?: AuthUser(
            uid = "local_guest",
            displayName = "Guest Reader",
            email = null,
            photoUrl = null,
            isGuest = true
        )
        _authState.value = AuthState.Authenticated(guest)
        return AppResult.Success(guest)
    }

    override suspend fun continueAsGuest(): AppResult<AuthUser> = initializeAuth()

    override suspend fun signInWithGoogle(idToken: String): AppResult<AuthUser> =
        AppResult.Error("Add google-services.json and enable Firebase to use Google Sign-In")

    override suspend fun sendPhoneOtp(phoneNumber: String, activity: Activity): AppResult<String> =
        AppResult.Error("Add google-services.json and enable Firebase to use Phone OTP")

    override suspend fun verifyPhoneOtp(verificationId: String, code: String): AppResult<AuthUser> =
        AppResult.Error("Add google-services.json and enable Firebase to use Phone OTP")

    override suspend fun signOut(): AppResult<Unit> {
        demoUser = null
        initializeAuth()
        return AppResult.Success(Unit)
    }

    override fun demoSignIn(): AppResult<AuthUser> {
        val user = AuthUser(
            uid = "demo_user",
            displayName = "Demo User",
            email = "demo@briefly.app",
            photoUrl = null,
            isGuest = false
        )
        demoUser = user
        _authState.value = AuthState.Authenticated(user)
        return AppResult.Success(user)
    }

    override fun currentUser(): AuthUser? = when (val state = _authState.value) {
        is AuthState.Authenticated -> state.user
        else -> null
    }

    override fun canPerformAuthenticatedAction(): Boolean {
        val user = currentUser()
        return user != null && !user.isGuest
    }
}
