package com.zaidiinteractive.playx.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    val preferences: Flow<PlayXPreferences> = dataStore.data.map { prefs ->
        val decoderName = prefs[KEY_DECODER_PREFERENCE] ?: DecoderPreference.HARDWARE_PREFERRED.name
        val decoderPreference = runCatching {
            DecoderPreference.valueOf(decoderName)
        }.getOrDefault(DecoderPreference.HARDWARE_PREFERRED)

        PlayXPreferences(
            decoderPreference = decoderPreference,
            backgroundAudioEnabled = prefs[KEY_BACKGROUND_AUDIO] ?: true,
            resumePlaybackEnabled = prefs[KEY_RESUME_PLAYBACK] ?: true,
            safTreeUris = prefs[KEY_SAF_TREE_URIS] ?: emptySet()
        )
    }

    suspend fun setDecoderPreference(preference: DecoderPreference) {
        dataStore.edit { prefs ->
            prefs[KEY_DECODER_PREFERENCE] = preference.name
        }
    }

    suspend fun setBackgroundAudioEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_BACKGROUND_AUDIO] = enabled
        }
    }

    suspend fun setResumePlaybackEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_RESUME_PLAYBACK] = enabled
        }
    }

    suspend fun addSafTreeUri(uriString: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_SAF_TREE_URIS] ?: emptySet()
            prefs[KEY_SAF_TREE_URIS] = current + uriString
        }
    }

    suspend fun removeSafTreeUri(uriString: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_SAF_TREE_URIS] ?: emptySet()
            prefs[KEY_SAF_TREE_URIS] = current - uriString
        }
    }

    private companion object {
        val KEY_DECODER_PREFERENCE = stringPreferencesKey("decoder_preference")
        val KEY_BACKGROUND_AUDIO = booleanPreferencesKey("background_audio_enabled")
        val KEY_RESUME_PLAYBACK = booleanPreferencesKey("resume_playback_enabled")
        val KEY_SAF_TREE_URIS = stringSetPreferencesKey("saf_tree_uris")
    }
}
