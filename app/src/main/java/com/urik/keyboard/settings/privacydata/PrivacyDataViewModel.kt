package com.urik.keyboard.settings.privacydata

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urik.keyboard.service.DictionaryBackupManager
import com.urik.keyboard.service.SettingsBackupManager
import com.urik.keyboard.settings.ClipboardRetention
import com.urik.keyboard.settings.SettingsEvent
import com.urik.keyboard.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PrivacyDataViewModel
@Inject
constructor(
    private val settingsRepository: SettingsRepository,
    private val dictionaryBackupManager: DictionaryBackupManager,
    private val settingsBackupManager: SettingsBackupManager
) : ViewModel() {
    private val _events = MutableSharedFlow<SettingsEvent>()
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    data class PrivacyDataUiState(
        val clipboardActive: Boolean = false,
        val clipboardOptedIn: Boolean = false,
        val clipboardRetention: ClipboardRetention = ClipboardRetention.ONE_HOUR
    )

    val uiState: StateFlow<PrivacyDataUiState> =
        settingsRepository.settings
            .map { settings ->
                PrivacyDataUiState(
                    clipboardActive = settings.isClipboardFullyActive,
                    clipboardOptedIn = settings.clipboardOptedIn,
                    clipboardRetention = settings.clipboardRetention
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = PrivacyDataUiState()
            )

    /**
     * Turns clipboard history on (after the user accepted the opt-in) or fully off. Off also
     * withdraws the opt-in, and the application then deletes the stored history.
     */
    fun setClipboardHistory(on: Boolean) {
        viewModelScope.launch {
            settingsRepository
                .setClipboardHistory(on)
                .onFailure { _events.emit(SettingsEvent.Error.ClipboardToggleFailed) }
        }
    }

    fun updateClipboardRetention(retention: ClipboardRetention) {
        viewModelScope.launch {
            settingsRepository
                .updateClipboardRetention(retention)
                .onFailure { _events.emit(SettingsEvent.Error.ClipboardToggleFailed) }
        }
    }

    fun clearLearnedWords() {
        viewModelScope.launch {
            settingsRepository
                .clearLearnedWords()
                .onSuccess { _events.emit(SettingsEvent.Success.LearnedWordsCleared) }
                .onFailure { _events.emit(SettingsEvent.Error.ClearLearnedWordsFailed) }
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            settingsRepository
                .resetToDefaults()
                .onSuccess { _events.emit(SettingsEvent.Success.SettingsReset) }
                .onFailure { _events.emit(SettingsEvent.Error.ResetToDefaultsFailed) }
        }
    }

    fun exportDictionary(uri: Uri) {
        viewModelScope.launch {
            dictionaryBackupManager
                .exportToUri(uri)
                .onSuccess { result ->
                    _events.emit(SettingsEvent.Success.DictionaryExported(result.wordCount))
                }.onFailure { _events.emit(SettingsEvent.Error.DictionaryExportFailed) }
        }
    }

    fun importDictionary(uri: Uri) {
        viewModelScope.launch {
            dictionaryBackupManager
                .importFromUri(uri)
                .onSuccess { result ->
                    _events.emit(
                        SettingsEvent.Success.DictionaryImported(
                            result.newWords,
                            result.updatedWords
                        )
                    )
                }.onFailure { _events.emit(SettingsEvent.Error.DictionaryImportFailed) }
        }
    }

    fun exportSettings(uri: Uri) {
        viewModelScope.launch {
            settingsBackupManager
                .exportToUri(uri)
                .onSuccess { result ->
                    _events.emit(SettingsEvent.Success.SettingsExported(result.mappingCount))
                }.onFailure { _events.emit(SettingsEvent.Error.SettingsExportFailed) }
        }
    }

    fun importSettings(uri: Uri) {
        viewModelScope.launch {
            settingsBackupManager
                .importFromUri(uri)
                .onSuccess { result ->
                    _events.emit(SettingsEvent.Success.SettingsImported(result.mappingCount))
                }.onFailure { _events.emit(SettingsEvent.Error.SettingsImportFailed) }
        }
    }
}
