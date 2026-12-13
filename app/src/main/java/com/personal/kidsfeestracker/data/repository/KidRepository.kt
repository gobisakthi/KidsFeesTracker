package com.personal.kidsfeestracker.data.repository

import com.personal.kidsfeestracker.data.local.dao.FeePaymentDao
import com.personal.kidsfeestracker.data.local.dao.KidDao
import com.personal.kidsfeestracker.data.local.entity.KidEntity
import com.personal.kidsfeestracker.domain.totalAccruedInterestMinor
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

data class KidWithTotalFees(
    val kid: KidEntity,
    val totalFeesMinor: Long,
    val accruedInterestMinor: Long,
    val totalIncludingInterestMinor: Long,
    val paymentCount: Int,
)

@OptIn(ExperimentalCoroutinesApi::class)
class KidRepository(
    private val kidDao: KidDao,
    private val feePaymentDao: FeePaymentDao,
) {
    fun observeKidsWithTotals(asOfDate: Flow<LocalDate>): Flow<List<KidWithTotalFees>> =
        asOfDate.flatMapLatest { asOf ->
            kidDao.observeAll().flatMapLatest { kids ->
                if (kids.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    combine(
                        kids.map { kid ->
                            combine(
                                feePaymentDao.observeTotalMinorForKid(kid.id),
                                feePaymentDao.observeForKid(kid.id),
                            ) { totalMinor, payments ->
                                val interest = payments.totalAccruedInterestMinor(
                                    kid.annualInterestRateBasisPoints,
                                    asOf,
                                )
                                KidWithTotalFees(
                                    kid = kid,
                                    totalFeesMinor = totalMinor,
                                    accruedInterestMinor = interest,
                                    totalIncludingInterestMinor = totalMinor + interest,
                                    paymentCount = payments.size,
                                )
                            }
                        },
                    ) { rows -> rows.toList() }
                }
            }
        }

    fun observeKid(kidId: Long): Flow<KidEntity?> = kidDao.observeById(kidId)

    suspend fun getKid(kidId: Long): KidEntity? = kidDao.getById(kidId)

    suspend fun insertKid(name: String, annualInterestRateBasisPoints: Int = 700): Long {
        val entity = KidEntity(
            name = name.trim(),
            annualInterestRateBasisPoints = annualInterestRateBasisPoints,
            createdAtEpochMillis = System.currentTimeMillis(),
        )
        return kidDao.insert(entity)
    }

    suspend fun updateKid(kidId: Long, name: String, annualInterestRateBasisPoints: Int) {
        val existing = kidDao.getById(kidId) ?: error("Kid not found.")
        kidDao.update(
            existing.copy(
                name = name.trim(),
                annualInterestRateBasisPoints = annualInterestRateBasisPoints,
            ),
        )
    }

    suspend fun deleteKid(kidId: Long) {
        val existing = kidDao.getById(kidId) ?: return
        kidDao.delete(existing)
    }
}