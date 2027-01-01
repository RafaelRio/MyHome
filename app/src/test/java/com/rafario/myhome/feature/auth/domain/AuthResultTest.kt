package com.rafario.myhome.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AuthResultTest {
    @Test
    fun eachFailureRetainsItsDomainError() {
        val failures = AuthError.entries.map { error -> AuthResult.Failure(error) }

        assertEquals(AuthError.entries.toList(), failures.map { it.authError })
        assertEquals(AuthError.entries.size, failures.toSet().size)
    }

    @Test
    fun failureIsDistinctFromSuccess() {
        assertNotEquals(AuthResult.Success, AuthResult.Failure(AuthError.Authentication))
    }
}
