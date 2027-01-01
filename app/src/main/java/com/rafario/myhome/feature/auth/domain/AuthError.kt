package com.rafario.myhome.feature.auth.domain

enum class AuthError {
    NoEligibleAccounts,
    UnsupportedProvider,
    InvalidConfiguration,
    Network,
    Authentication
}