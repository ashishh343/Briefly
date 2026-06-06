package com.ashish.briefly.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashish.briefly.data.auth.AuthRepository
import com.ashish.briefly.domain.auth.AuthAction
import com.ashish.briefly.domain.auth.AuthState
import com.ashish.briefly.domain.result.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val showAuthSheet: Boolean = false,
    val pendingAction: AuthAction? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val phoneVerificationId: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var onAuthSuccessCallback: (() -> Unit)? = null

    fun requireAuth(action: AuthAction, onSuccess: () -> Unit) {
        if (authRepository.canPerformAuthenticatedAction()) {
            onSuccess()
            return
        }
        onAuthSuccessCallback = onSuccess
        _uiState.value = _uiState.value.copy(showAuthSheet = true, pendingAction = action, errorMessage = null)
    }

    fun dismissAuthSheet() {
        _uiState.value = _uiState.value.copy(showAuthSheet = false, pendingAction = null, errorMessage = null)
        onAuthSuccessCallback = null
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = authRepository.continueAsGuest()) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(isLoading = false, showAuthSheet = false)
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                AppResult.AuthRequired -> _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.signInWithGoogle(idToken)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, showAuthSheet = false)
                    onAuthSuccessCallback?.invoke()
                    onAuthSuccessCallback = null
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                AppResult.AuthRequired -> _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun sendPhoneOtp(phone: String, activity: Activity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.sendPhoneOtp(phone, activity)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    phoneVerificationId = result.data
                )
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                AppResult.AuthRequired -> _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun verifyPhoneOtp(code: String) {
        val verificationId = _uiState.value.phoneVerificationId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.verifyPhoneOtp(verificationId, code)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, showAuthSheet = false)
                    onAuthSuccessCallback?.invoke()
                    onAuthSuccessCallback = null
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                AppResult.AuthRequired -> _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }

    fun demoSignIn(onSuccess: () -> Unit) {
        viewModelScope.launch {
            when (val result = authRepository.demoSignIn()) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(showAuthSheet = false, isLoading = false)
                    onAuthSuccessCallback?.invoke()
                    onAuthSuccessCallback = null
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(errorMessage = result.message)
                AppResult.AuthRequired -> Unit
            }
        }
    }
}
