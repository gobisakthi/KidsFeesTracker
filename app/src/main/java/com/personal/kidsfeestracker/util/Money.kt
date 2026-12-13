package com.personal.kidsfeestracker.util

import java.math.BigDecimal
import java.math.RoundingMode

@JvmInline
value class Money(val amountMinor: Long) {
    init {
        require(amountMinor >= 0) { "Money amount must be non-negative" }
    }

    companion object {
        fun fromRupeesString(rupees: String): Money? {
            val trimmed = rupees.trim()
            if (trimmed.isEmpty()) return null
            return try {
                val scaled = BigDecimal(trimmed).setScale(2, RoundingMode.HALF_UP)
                val minor = scaled.movePointRight(2).longValueExact()
                Money(minor)
            } catch (_: Exception) {
                null
            }
        }
    }
}