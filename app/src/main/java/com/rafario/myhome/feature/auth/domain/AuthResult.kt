package com.rafario.myhome.feature.auth.domain

sealed interface AuthResult {
    data object Success : AuthResult
    data class Failure(val authError: AuthError) : AuthResult
}