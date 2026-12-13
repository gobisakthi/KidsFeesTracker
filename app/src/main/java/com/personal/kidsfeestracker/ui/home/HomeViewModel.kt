package com.personal.kidsfeestracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.kidsfeestracker.data.repository.KidRepository
import com.personal.kidsfeestracker.data.repository.KidWithTotalFees
import com.personal.kidsfeestracker.util.asOfDateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val kids: List<KidWithTotalFees> = emptyList(),
    val grandTotalFeesMinor: Long = 0L,
    val grandTotalInterestMinor: Long = 0L,
    val grandTotalIncludingInterestMinor: Long = 0L,
)

class HomeViewModel(
    kidRepository: KidRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        kidRepository.observeKidsWithTotals(asOfDateFlow())
            .map { list ->
                HomeUiState(
                    kids = list,
                    grandTotalFeesMinor = list.sumOf { it.totalFeesMinor },
                    grandTotalInterestMinor = list.sumOf { it.accruedInterestMinor },
                    grandTotalIncludingInterestMinor = list.sumOf { it.totalIncludingInterestMinor },
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}