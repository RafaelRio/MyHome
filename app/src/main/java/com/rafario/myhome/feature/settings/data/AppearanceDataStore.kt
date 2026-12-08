package com.rafario.myhome.feature.settings.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.appearanceDataStore: DataStore<Preferences> by preferencesDataStore(name = "appearance_preferences")