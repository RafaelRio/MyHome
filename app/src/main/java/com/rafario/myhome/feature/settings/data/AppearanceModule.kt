package com.rafario.myhome.feature.settings.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.rafario.myhome.feature.settings.domain.AppearancePreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppearanceModule {

    @Provides
    @Singleton
    fun provideAppearanceDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return context.appearanceDataStore
    }

    @Provides
    @Singleton
    fun provideAppearancePreferencesRepository(
        dataStore: DataStore<Preferences>
    ): AppearancePreferencesRepository {
        return DataStoreAppearancePreferencesRepository(dataStore)
    }
}