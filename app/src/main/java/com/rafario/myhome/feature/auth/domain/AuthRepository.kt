package com.rafario.myhome.feature.auth.domain

import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    /**
     * Observes the locally recognized authentication session.
     *
     * A signed-in session does not guarantee that its
     * credentials are still valid on the server.
     */
    fun observeSession(): Flow<AuthSession>

    /**
     * Signs in using an ephemeral Google ID token.
     *
     * The resulting session is exposed through observeSession().
     * Coroutine cancellation does not guarantee cancellation
     * of the underlying authentication operation.
     */
    suspend fun signIn(googleIdToken: String): AuthResult

    /**
     * Signs out of the current authentication session.
     *
     * Credential provider cleanup is handled separately.
     * Coroutine cancellation does not guarantee cancellation
     * of the underlying authentication operation.
     */
    suspend fun signOut(): AuthResult
}