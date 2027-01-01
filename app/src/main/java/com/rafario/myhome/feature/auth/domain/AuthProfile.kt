package com.rafario.myhome.feature.auth.domain

data class AuthProfile(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?
)
