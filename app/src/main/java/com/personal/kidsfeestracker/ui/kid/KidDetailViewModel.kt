package com.personal.kidsfeestracker.ui.kid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.kidsfeestracker.data.local.entity.FeePaymentEntity
import com.personal.kidsfeestracker.data.cloud.CloudSyncCoordinator
import com.personal.kidsfeestracker.data.repository.FeeRepository
import com.personal.kidsfeestracker.data.repository.KidRepository
import com.personal.kidsfeestracker.domain.ClassFeeSlice
import com.personal.kidsfeestracker.domain.portfolioDailyInterestMinor
import com.personal.kidsfeestracker.domain.slicesBySchoolClass
import com.personal.kidsfeestracker.domain.totalAccruedInterestMinor
import com.personal.kidsfeestracker.util.asOfDateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class KidDetailUiState(
    val kidName: String = "",
    val annualRateBasisPoints: Int = 700,
    val asOfDate: LocalDate = LocalDate.now(),
    val fees: List<FeePaymentEntity> = emptyList(),
    val totalFeesMinor: Long = 0L,
    val accruedInterestMinor: Long = 0L,
    val totalIncludingInterestMinor: Long = 0L,
    val estimatedDailyInterestMinor: Long = 0L,
    val classSlices: List<ClassFeeSlice> = emptyList(),
)

class KidDetailViewModel(
    private val kidRepository: KidRepository,
    private val feeRepository: FeeRepository,
    private val cloudSyncCoordinator: CloudSyncCoordinator,
    private val kidId: Long,
) : ViewModel() {

    val uiState: StateFlow<KidDetailUiState> =
        combine(
            kidRepository.observeKid(kidId),
            feeRepository.observeFeesForKid(kidId),
            asOfDateFlow(),
        ) { kid, fees, asOf ->
            val rateBps = kid?.annualInterestRateBasisPoints ?: 700
            val totalFees = fees.sumOf { it.amountMinor }
            val interest = fees.totalAccruedInterestMinor(rateBps, asOf)
            KidDetailUiState(
                kidName = kid?.name.orEmpty(),
                annualRateBasisPoints = rateBps,
                asOfDate = asOf,
                fees = fees,
                totalFeesMinor = totalFees,
                accruedInterestMinor = interest,
                totalIncludingInterestMinor = totalFees + interest,
                estimatedDailyInterestMinor = fees.portfolioDailyInterestMinor(rateBps, asOf),
                classSlices = fees.slicesBySchoolClass(),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KidDetailUiState())

    fun deleteFee(feeId: Long) {
        viewModelScope.launch {
            feeRepository.deleteFee(feeId)
            cloudSyncCoordinator.schedulePushAfterLocalChange()
        }
    }
}