package com.ashish.briefly.data.auth

import com.ashish.briefly.domain.auth.AuthState
import com.ashish.briefly.domain.auth.AuthUser
import com.ashish.briefly.domain.result.AppResult
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authState: StateFlow<AuthState>
    suspend fun initializeAuth(): AppResult<AuthUser>
    suspend fun continueAsGuest(): AppResult<AuthUser>
    suspend fun signInWithGoogle(idToken: String): AppResult<AuthUser>
    suspend fun sendPhoneOtp(phoneNumber: String, activity: android.app.Activity): AppResult<String>
    suspend fun verifyPhoneOtp(verificationId: String, code: String): AppResult<AuthUser>
    suspend     fun signOut(): AppResult<Unit>
    fun demoSignIn(): AppResult<AuthUser>
    fun currentUser(): AuthUser?
    fun canPerformAuthenticatedAction(): Boolean
}
