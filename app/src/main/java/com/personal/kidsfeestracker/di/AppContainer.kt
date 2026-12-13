package com.personal.kidsfeestracker.di

import com.personal.kidsfeestracker.data.local.KidsFeesDatabase
import com.personal.kidsfeestracker.data.repository.FeeRepository
import com.personal.kidsfeestracker.data.repository.FeesBackupRepository
import com.personal.kidsfeestracker.data.repository.KidRepository

class AppContainer(database: KidsFeesDatabase) {
    val kidRepository: KidRepository = KidRepository(database.kidDao(), database.feePaymentDao())
    val feeRepository: FeeRepository = FeeRepository(database.feePaymentDao())
    val feesBackupRepository: FeesBackupRepository =
        FeesBackupRepository(database, database.kidDao(), database.feePaymentDao())
}