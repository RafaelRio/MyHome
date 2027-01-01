package com.rafario.myhome.feature.auth.data

import com.google.firebase.auth.FirebaseAuth
import com.rafario.myhome.feature.auth.domain.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseSessionObserver(
        firebaseAuth: FirebaseAuth
    ): FirebaseSessionObserver = FirebaseSessionObserver(firebaseAuth)

    @Provides
    @Singleton
    fun provideAuthRepository(
        firebaseSessionObserver: FirebaseSessionObserver
    ): AuthRepository = FirebaseAuthRepository(firebaseSessionObserver)
}