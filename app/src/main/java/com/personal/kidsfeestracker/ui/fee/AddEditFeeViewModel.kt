package com.personal.kidsfeestracker.ui.fee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.kidsfeestracker.data.cloud.CloudSyncCoordinator
import com.personal.kidsfeestracker.data.repository.FeeRepository
import com.personal.kidsfeestracker.util.Money
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditFeeUiState(
    val year: String = YearMonth.now().year.toString(),
    val month: String = YearMonth.now().monthValue.toString(),
    val schoolName: String = "",
    val schoolClass: String = "",
    val amount: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errors: List<String> = emptyList(),
)

class AddEditFeeViewModel(
    private val feeRepository: FeeRepository,
    private val cloudSyncCoordinator: CloudSyncCoordinator,
    private val kidId: Long,
    private val feeId: Long?,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditFeeUiState())
    val uiState: StateFlow<AddEditFeeUiState> = _uiState.asStateFlow()

    init {
        if (feeId != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                val fee = feeRepository.getFee(feeId)
                if (fee != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            year = fee.year.toString(),
                            month = fee.month.toString(),
                            schoolName = fee.schoolName,
                            schoolClass = fee.schoolClass,
                            amount = formatAmountInput(fee.amountMinor),
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, errors = listOf("Payment not found.")) }
                }
            }
        }
    }

    fun onYearChange(v: String) = update { copy(year = v, errors = emptyList()) }
    fun onMonthChange(v: String) = update { copy(month = v, errors = emptyList()) }
    fun onSchoolNameChange(v: String) = update { copy(schoolName = v, errors = emptyList()) }
    fun onClassChange(v: String) = update { copy(schoolClass = v, errors = emptyList()) }
    fun onAmountChange(v: String) = update { copy(amount = v, errors = emptyList()) }

    fun save(onSuccess: () -> Unit) {
        val s = _uiState.value
        val errors = mutableListOf<String>()
        val year = s.year.trim().toIntOrNull()
        val month = s.month.trim().toIntOrNull()
        if (year == null || year < 2000 || year > 2100) errors.add("Enter a valid year (2000–2100).")
        if (month == null || month !in 1..12) errors.add("Enter month 1–12.")
        if (s.schoolName.trim().isEmpty()) errors.add("School name is required.")
        if (s.schoolClass.trim().isEmpty()) errors.add("Class is required.")
        val money = Money.fromRupeesString(s.amount)
        if (money == null) errors.add("Enter a valid amount in INR.")
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errors = emptyList()) }
            try {
                val id = feeId
                if (id == null) {
                    feeRepository.insertFee(
                        kidId = kidId,
                        year = year!!,
                        month = month!!,
                        schoolName = s.schoolName,
                        schoolClass = s.schoolClass,
                        amountMinor = money!!.amountMinor,
                    )
                } else {
                    feeRepository.updateFee(
                        feeId = id,
                        year = year!!,
                        month = month!!,
                        schoolName = s.schoolName,
                        schoolClass = s.schoolClass,
                        amountMinor = money!!.amountMinor,
                    )
                }
                cloudSyncCoordinator.schedulePushAfterLocalChange()
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errors = listOf(e.message ?: "Save failed.")) }
            }
        }
    }

    fun delete(onSuccess: () -> Unit) {
        val id = feeId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            feeRepository.deleteFee(id)
            cloudSyncCoordinator.schedulePushAfterLocalChange()
            _uiState.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }

    private fun update(block: AddEditFeeUiState.() -> AddEditFeeUiState) {
        _uiState.update(block)
    }

    private fun formatAmountInput(amountMinor: Long): String {
        val rupees = amountMinor / 100
        val paise = amountMinor % 100
        return if (paise == 0L) rupees.toString() else "%d.%02d".format(rupees, paise)
    }
}