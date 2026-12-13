package com.personal.kidsfeestracker.data.repository

import com.personal.kidsfeestracker.data.local.dao.FeePaymentDao
import com.personal.kidsfeestracker.data.local.entity.FeePaymentEntity
import kotlinx.coroutines.flow.Flow

class FeeRepository(
    private val feePaymentDao: FeePaymentDao,
) {
    fun observeFeesForKid(kidId: Long): Flow<List<FeePaymentEntity>> =
        feePaymentDao.observeForKid(kidId)

    suspend fun getFee(feeId: Long): FeePaymentEntity? = feePaymentDao.getById(feeId)

    suspend fun insertFee(
        kidId: Long,
        year: Int,
        month: Int,
        schoolName: String,
        schoolClass: String,
        amountMinor: Long,
    ): Long {
        val entity = FeePaymentEntity(
            kidId = kidId,
            year = year,
            month = month,
            schoolName = schoolName.trim(),
            schoolClass = schoolClass.trim(),
            amountMinor = amountMinor,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
        return feePaymentDao.insert(entity)
    }

    suspend fun updateFee(
        feeId: Long,
        year: Int,
        month: Int,
        schoolName: String,
        schoolClass: String,
        amountMinor: Long,
    ) {
        val existing = feePaymentDao.getById(feeId) ?: error("Fee not found.")
        feePaymentDao.update(
            existing.copy(
                year = year,
                month = month,
                schoolName = schoolName.trim(),
                schoolClass = schoolClass.trim(),
                amountMinor = amountMinor,
                updatedAtEpochMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteFee(feeId: Long) {
        val existing = feePaymentDao.getById(feeId) ?: return
        feePaymentDao.delete(existing)
    }
}