package com.ashish.briefly.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "briefly_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        private val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        private val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        private val SELECTED_INTERESTS = stringSetPreferencesKey("selected_interests")
    }

    val onboardingComplete: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETE] ?: false
    }

    val selectedLanguage: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_LANGUAGE] ?: "en"
    }

    val selectedInterests: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_INTERESTS] ?: emptySet()
    }

    suspend fun completeOnboarding(language: String, interests: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETE] = true
            prefs[SELECTED_LANGUAGE] = language
            prefs[SELECTED_INTERESTS] = interests
        }
    }
}
