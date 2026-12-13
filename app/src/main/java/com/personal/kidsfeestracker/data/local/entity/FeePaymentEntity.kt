package com.personal.kidsfeestracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fee_payments",
    foreignKeys = [
        ForeignKey(
            entity = KidEntity::class,
            parentColumns = ["id"],
            childColumns = ["kidId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("kidId"),
        Index(value = ["kidId", "year", "month"]),
    ],
)
data class FeePaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kidId: Long,
    val year: Int,
    val month: Int,
    val schoolName: String,
    val schoolClass: String,
    val amountMinor: Long,
    val updatedAtEpochMillis: Long,
)