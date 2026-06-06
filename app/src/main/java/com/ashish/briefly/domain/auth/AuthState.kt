package com.ashish.briefly.domain.auth

data class AuthUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?,
    val isGuest: Boolean,
    val isExpert: Boolean = false
)

sealed class AuthState {
    data object Loading : AuthState()
    data object Unauthenticated : AuthState()
    data class Authenticated(val user: AuthUser) : AuthState()
}

enum class AuthAction {
    BOOKMARK,
    EXPERT_OPINION,
    FOLLOW_EXPERT
}
