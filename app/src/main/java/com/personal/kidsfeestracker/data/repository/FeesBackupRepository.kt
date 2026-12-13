package com.personal.kidsfeestracker.data.repository

import androidx.room.withTransaction
import com.personal.kidsfeestracker.data.backup.FeesBackupCodec
import com.personal.kidsfeestracker.data.backup.FeesBackupPayload
import com.personal.kidsfeestracker.data.local.KidsFeesDatabase
import com.personal.kidsfeestracker.data.local.dao.FeePaymentDao
import com.personal.kidsfeestracker.data.local.dao.KidDao

class FeesBackupRepository(
    private val database: KidsFeesDatabase,
    private val kidDao: KidDao,
    private val feePaymentDao: FeePaymentDao,
) {
    suspend fun exportJson(): String {
        val payload = FeesBackupPayload(
            kids = kidDao.getAll(),
            feePayments = feePaymentDao.getAll(),
        )
        return FeesBackupCodec.encode(payload, System.currentTimeMillis())
    }

    suspend fun importJson(json: String): Result<Unit> = runCatching {
        val payload = FeesBackupCodec.decode(json).getOrThrow()
        database.withTransaction {
            feePaymentDao.deleteAll()
            kidDao.deleteAll()
            kidDao.insertAllReplace(payload.kids)
            feePaymentDao.insertAllReplace(payload.feePayments)
        }
    }
}