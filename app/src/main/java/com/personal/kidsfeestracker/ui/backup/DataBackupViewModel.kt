package com.personal.kidsfeestracker.ui.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.kidsfeestracker.data.cloud.CloudSyncCoordinator
import com.personal.kidsfeestracker.data.repository.FeesBackupRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DataBackupUiState(
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null,
)

class DataBackupViewModel(
    private val backupRepository: FeesBackupRepository,
    private val cloudSyncCoordinator: CloudSyncCoordinator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DataBackupUiState())
    val uiState: StateFlow<DataBackupUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(message = null, errorMessage = null) }
    }

    fun syncToCloudNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, message = null, errorMessage = null) }
            try {
                cloudSyncCoordinator.schedulePushAfterLocalChange()
                delay(2_500)
                _uiState.update {
                    it.copy(isBusy = false, message = "Cloud sync queued. Other signed-in devices update automatically.")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isBusy = false, errorMessage = e.message ?: "Cloud sync failed.")
                }
            }
        }
    }

    fun pullFromCloudNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, message = null, errorMessage = null) }
            try {
                cloudSyncCoordinator.pullIfRemoteNewer().getOrThrow()
                _uiState.update {
                    it.copy(isBusy = false, message = "Checked cloud. Latest data is on this device.")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isBusy = false, errorMessage = e.message ?: "Could not pull from cloud.")
                }
            }
        }
    }

    fun exportTo(writeContent: suspend (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, message = null, errorMessage = null) }
            try {
                val json = backupRepository.exportJson()
                writeContent(json)
                _uiState.update {
                    it.copy(isBusy = false, message = "Export saved. Use import on a new phone to restore.")
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, errorMessage = e.message ?: "Export failed.") }
            }
        }
    }

    fun importFrom(readContent: suspend () -> String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, message = null, errorMessage = null) }
            try {
                val json = readContent()
                backupRepository.importJson(json).getOrThrow()
                cloudSyncCoordinator.schedulePushAfterLocalChange()
                _uiState.update {
                    it.copy(isBusy = false, message = "Import complete. All kids and fees are restored.")
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isBusy = false, errorMessage = e.message ?: "Import failed.") }
            }
        }
    }
}