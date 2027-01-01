package com.rafario.myhome.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AuthOperationTest {
    @Test
    fun idleAndInFlightOperationsAreDistinct() {
        val operations = setOf<AuthOperation>(
            AuthOperation.Idle,
            AuthOperation.AwaitingCredential,
            AuthOperation.SigningIn,
            AuthOperation.SigningOut
        )

        assertEquals(4, operations.size)
    }

    @Test
    fun failurePreservesTheSpecificDomainError() {
        for (error in AuthError.entries) {
            assertEquals(error, AuthOperation.Error(error).authError)
        }

        assertNotEquals(
            AuthOperation.Error(AuthError.NoEligibleAccounts),
            AuthOperation.Error(AuthError.UnsupportedProvider)
        )
    }
}
