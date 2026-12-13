package com.personal.kidsfeestracker.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.personal.kidsfeestracker.ui.backup.DataBackupViewModel
import com.personal.kidsfeestracker.ui.fee.AddEditFeeViewModel
import com.personal.kidsfeestracker.ui.home.HomeViewModel
import com.personal.kidsfeestracker.ui.kid.AddEditKidViewModel
import com.personal.kidsfeestracker.ui.kid.KidDetailViewModel

class KidsFeesViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.kidRepository) as T
            modelClass.isAssignableFrom(AddEditKidViewModel::class.java) ->
                AddEditKidViewModel(container.kidRepository) as T
            modelClass.isAssignableFrom(DataBackupViewModel::class.java) ->
                DataBackupViewModel(container.feesBackupRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }

    fun createKidDetailViewModel(kidId: Long): KidDetailViewModel =
        KidDetailViewModel(container.kidRepository, container.feeRepository, kidId)

    fun createAddEditFeeViewModel(kidId: Long, feeId: Long?): AddEditFeeViewModel =
        AddEditFeeViewModel(container.feeRepository, kidId, feeId)
}