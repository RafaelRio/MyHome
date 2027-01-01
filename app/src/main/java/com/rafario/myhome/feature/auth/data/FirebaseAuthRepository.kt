package com.rafario.myhome.feature.auth.data

import com.rafario.myhome.feature.auth.domain.AuthRepository
import com.rafario.myhome.feature.auth.domain.AuthResult
import com.rafario.myhome.feature.auth.domain.AuthSession
import kotlinx.coroutines.flow.Flow

class FirebaseAuthRepository(
    private val firebaseSessionObserver: FirebaseSessionObserver
): AuthRepository {

    override fun observeSession(): Flow<AuthSession> {
        return firebaseSessionObserver.observeSession()
    }

    override suspend fun signIn(googleIdToken: String): AuthResult {
        TODO("Not yet implemented")
    }

    override suspend fun signOut(): AuthResult {
        TODO("Not yet implemented")
    }
}