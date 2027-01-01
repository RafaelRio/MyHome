package com.rafario.myhome.feature.auth.domain

sealed interface AuthOperation {
    data object Idle : AuthOperation
    data object AwaitingCredential : AuthOperation
    data object SigningIn : AuthOperation
    data object SigningOut : AuthOperation
    data class Error(val authError: AuthError) : AuthOperation
}