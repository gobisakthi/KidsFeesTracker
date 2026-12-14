package com.personal.kidsfeestracker.di

import android.content.Context
import com.personal.kidsfeestracker.data.cloud.AuthRepository
import com.personal.kidsfeestracker.data.cloud.CloudFeesPortfolioRepository
import com.personal.kidsfeestracker.data.cloud.CloudSyncCoordinator
import com.personal.kidsfeestracker.data.cloud.SyncPreferences
import com.personal.kidsfeestracker.data.local.KidsFeesDatabase
import com.personal.kidsfeestracker.data.repository.FeeRepository
import com.personal.kidsfeestracker.data.repository.FeesBackupRepository
import com.personal.kidsfeestracker.data.repository.KidRepository
import com.personal.kidsfeestracker.data.security.PinStore

class AppContainer(
    database: KidsFeesDatabase,
    context: Context,
) {
    val kidRepository: KidRepository = KidRepository(database.kidDao(), database.feePaymentDao())
    val feeRepository: FeeRepository = FeeRepository(database.feePaymentDao())
    val feesBackupRepository: FeesBackupRepository =
        FeesBackupRepository(database, database.kidDao(), database.feePaymentDao())

    val pinStore: PinStore = PinStore(context)
    val authRepository: AuthRepository = AuthRepository()
    private val syncPreferences: SyncPreferences = SyncPreferences(context)
    val cloudSyncCoordinator: CloudSyncCoordinator =
        CloudSyncCoordinator(
            backupRepository = feesBackupRepository,
            cloudRepository = CloudFeesPortfolioRepository(),
            syncPreferences = syncPreferences,
        )
}