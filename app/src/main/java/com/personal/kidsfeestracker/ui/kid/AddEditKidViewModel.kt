package com.personal.kidsfeestracker.ui.kid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.kidsfeestracker.data.cloud.CloudSyncCoordinator
import com.personal.kidsfeestracker.data.repository.KidRepository
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditKidUiState(
    val name: String = "",
    val annualRatePercent: String = "7",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

class AddEditKidViewModel(
    private val kidRepository: KidRepository,
    private val cloudSyncCoordinator: CloudSyncCoordinator,
) : ViewModel() {

    private var kidId: Long? = null

    private val _uiState = MutableStateFlow(AddEditKidUiState())
    val uiState: StateFlow<AddEditKidUiState> = _uiState.asStateFlow()

    fun load(kidId: Long?) {
        this.kidId = kidId
        if (kidId == null) {
            _uiState.value = AddEditKidUiState()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val kid = kidRepository.getKid(kidId)
            val ratePercent = kid?.annualInterestRateBasisPoints?.let { bps ->
                BigDecimal(bps).divide(BigDecimal(100), 2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
            }.orEmpty()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    name = kid?.name.orEmpty(),
                    annualRatePercent = ratePercent.ifEmpty { "7" },
                )
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onRateChange(value: String) {
        _uiState.update { it.copy(annualRatePercent = value, errorMessage = null) }
    }

    fun save(onSuccess: () -> Unit) {
        val state = _uiState.value
        val name = state.name.trim()
        if (name.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Name is required.") }
            return
        }
        val rateBps = parseRateBps(state.annualRatePercent)
        if (rateBps == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid interest rate (%).") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val id = kidId
                if (id == null) {
                    kidRepository.insertKid(name, rateBps)
                } else {
                    kidRepository.updateKid(id, name, rateBps)
                }
                cloudSyncCoordinator.schedulePushAfterLocalChange()
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message ?: "Save failed.") }
            }
        }
    }

    fun delete(onSuccess: () -> Unit) {
        val id = kidId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                kidRepository.deleteKid(id)
                cloudSyncCoordinator.schedulePushAfterLocalChange()
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message ?: "Delete failed.") }
            }
        }
    }

    private fun parseRateBps(percentInput: String): Int? {
        val percent = percentInput.trim().toBigDecimalOrNull() ?: return null
        if (percent < BigDecimal.ZERO) return null
        return percent.multiply(BigDecimal(100))
            .setScale(0, RoundingMode.HALF_UP)
            .intValueExact()
    }
}