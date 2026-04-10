package com.storyforge.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "storyforge_settings")

@Singleton
class DataStoreApiKeyProvider @Inject constructor(
    @ApplicationContext private val context: Context
) : ApiKeyProvider {

    private val apiKeyKey = stringPreferencesKey("openai_api_key")

    override suspend fun getApiKey(): String =
        context.dataStore.data
            .map { preferences -> preferences[apiKeyKey] ?: "" }
            .first()

    override suspend fun setApiKey(key: String) {
        context.dataStore.edit { preferences ->
            preferences[apiKeyKey] = key
        }
    }
}
