package com.rafario.myhome.feature.auth.data

import com.google.firebase.auth.FirebaseAuth
import com.rafario.myhome.feature.auth.domain.AuthProfile
import com.rafario.myhome.feature.auth.domain.AuthSession
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirebaseSessionObserver(
    private val firebaseAuth: FirebaseAuth
) {
    fun observeSession(): Flow<AuthSession> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->

            val user = auth.currentUser

            val session = if (user == null) {
                AuthSession.SignedOut
            } else {
                AuthSession.SignedIn(
                    AuthProfile(
                        uid = user.uid,
                        displayName = user.displayName,
                        email = user.email,
                        photoUrl = user.photoUrl?.toString()
                    )
                )
            }

            trySend(session)
        }

        firebaseAuth.addAuthStateListener(listener)

        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }
}