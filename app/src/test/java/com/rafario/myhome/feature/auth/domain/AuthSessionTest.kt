package com.rafario.myhome.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthSessionTest {
    @Test
    fun loadingAndSignedOutRepresentDifferentStates() {
        val states = setOf<AuthSession>(AuthSession.Loading, AuthSession.SignedOut)

        assertEquals(2, states.size)
    }

    @Test
    fun signedInPreservesTheCompleteProfile() {
        val profile = AuthProfile(
            uid = "test-user",
            displayName = "Alex García",
            email = "alex@example.com",
            photoUrl = "https://example.com/avatar.jpg"
        )

        val session = AuthSession.SignedIn(profile)

        assertEquals(profile, session.authProfile)
    }

    @Test
    fun profileWithoutOptionalFieldsStillRepresentsASignedInSession() {
        val profile = AuthProfile(
            uid = "test-user",
            displayName = null,
            email = null,
            photoUrl = null
        )

        val session = AuthSession.SignedIn(profile)

        assertEquals("test-user", session.authProfile.uid)
        assertNull(session.authProfile.displayName)
        assertNull(session.authProfile.email)
        assertNull(session.authProfile.photoUrl)
    }
}
