package com.personal.kidsfeestracker.util

import java.time.Month
import java.util.Locale

fun formatInrMinor(amountMinor: Long): String {
    val rupees = amountMinor / 100
    val paise = amountMinor % 100
    return if (paise == 0L) {
        "₹%,d".format(Locale("en", "IN"), rupees)
    } else {
        "₹%,d.%02d".format(Locale("en", "IN"), rupees, paise)
    }
}

fun formatAnnualRateFromBasisPoints(basisPoints: Int): String =
    "%.2f%%".format(java.util.Locale.US, basisPoints / 100.0)

fun formatSignedChangeMinor(amountMinor: Long): String {
    val prefix = if (amountMinor > 0) "+" else if (amountMinor < 0) "−" else ""
    return prefix + formatInrMinor(kotlin.math.abs(amountMinor))
}

fun formatMonthYear(year: Int, month: Int): String {
    val monthName = Month.of(month.coerceIn(1, 12))
        .getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
    return "$monthName $year"
}