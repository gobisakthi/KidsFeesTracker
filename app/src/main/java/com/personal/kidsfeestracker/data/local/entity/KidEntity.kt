package com.personal.kidsfeestracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kids")
data class KidEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Annual return assumption for fee deposits (basis points), default 7%. */
    val annualInterestRateBasisPoints: Int = 700,
    val createdAtEpochMillis: Long,
)