package com.zaidiinteractive.playx.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaidiinteractive.playx.player.FfmpegDecoderBridge
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val preferences: PlayXPreferences = PlayXPreferences(),
    val ffmpegCapability: FfmpegDecoderBridge.CapabilityStatus = FfmpegDecoderBridge.CapabilityStatus(
        buildFlagEnabled = false,
        libraryPresentOnClasspath = false,
        nativeLibraryAvailable = false
    )
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val ffmpegDecoderBridge: FfmpegDecoderBridge
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.preferences
        .map { prefs ->
            SettingsUiState(
                preferences = prefs,
                ffmpegCapability = ffmpegDecoderBridge.inspectCapabilities()
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SettingsUiState(
                ffmpegCapability = ffmpegDecoderBridge.inspectCapabilities()
            )
        )

    fun setDecoderPreference(preference: DecoderPreference) {
        viewModelScope.launch {
            settingsRepository.setDecoderPreference(preference)
        }
    }

    fun setBackgroundAudioEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBackgroundAudioEnabled(enabled)
        }
    }

    fun setResumePlaybackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setResumePlaybackEnabled(enabled)
        }
    }

    fun removeSafFolder(uriString: String) {
        viewModelScope.launch {
            settingsRepository.removeSafTreeUri(uriString)
        }
    }
}
