package com.rafario.myhome.feature.auth.domain

sealed interface AuthSession {
    data object Loading : AuthSession
    data object SignedOut : AuthSession
    data class SignedIn(val authProfile: AuthProfile) : AuthSession
}