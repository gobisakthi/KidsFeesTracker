package com.personal.kidsfeestracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.personal.kidsfeestracker.data.local.dao.FeePaymentDao
import com.personal.kidsfeestracker.data.local.dao.KidDao
import com.personal.kidsfeestracker.data.local.entity.FeePaymentEntity
import com.personal.kidsfeestracker.data.local.entity.KidEntity

@Database(
    entities = [KidEntity::class, FeePaymentEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class KidsFeesDatabase : RoomDatabase() {
    abstract fun kidDao(): KidDao
    abstract fun feePaymentDao(): FeePaymentDao

    companion object {
        const val DATABASE_NAME = "kids_fees_tracker.db"
    }
}