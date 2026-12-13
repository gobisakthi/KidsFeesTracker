package com.personal.kidsfeestracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.personal.kidsfeestracker.data.local.entity.FeePaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeePaymentDao {
    @Query(
        """
        SELECT * FROM fee_payments
        WHERE kidId = :kidId
        ORDER BY year DESC, month DESC, id DESC
        """,
    )
    fun observeForKid(kidId: Long): Flow<List<FeePaymentEntity>>

    @Query("SELECT COALESCE(SUM(amountMinor), 0) FROM fee_payments WHERE kidId = :kidId")
    fun observeTotalMinorForKid(kidId: Long): Flow<Long>

    @Query("SELECT * FROM fee_payments WHERE id = :feeId")
    suspend fun getById(feeId: Long): FeePaymentEntity?

    @Query("SELECT * FROM fee_payments ORDER BY id ASC")
    suspend fun getAll(): List<FeePaymentEntity>

    @Query("DELETE FROM fee_payments")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReplace(fees: List<FeePaymentEntity>)

    @Insert
    suspend fun insert(fee: FeePaymentEntity): Long

    @Update
    suspend fun update(fee: FeePaymentEntity)

    @Delete
    suspend fun delete(fee: FeePaymentEntity)
}