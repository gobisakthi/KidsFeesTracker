package com.personal.kidsfeestracker.domain

import com.personal.kidsfeestracker.data.local.entity.FeePaymentEntity
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private val MATH = RoundingMode.HALF_UP

fun feePaymentStartDate(year: Int, month: Int): LocalDate =
    YearMonth.of(year, month.coerceIn(1, 12)).atDay(1)

/** Annual compounding on each payment anniversary; current period uses 365-day daily accrual on balance. */
fun accruedCompoundInterestMinor(
    principalMinor: Long,
    annualRateBasisPoints: Int,
    fromDate: LocalDate,
    asOfDate: LocalDate,
): Long {
    if (principalMinor <= 0L || annualRateBasisPoints <= 0 || asOfDate.isBefore(fromDate)) return 0L
    var balance = principalMinor
    var interestTotal = 0L
    var nextAnniversary = fromDate.plusYears(1)
    while (true) {
        if (!nextAnniversary.isAfter(asOfDate)) {
            val yearInterest = annualInterestMinor(balance, annualRateBasisPoints)
            interestTotal += yearInterest
            balance += yearInterest
            nextAnniversary = nextAnniversary.plusYears(1)
        } else {
            val periodStart = nextAnniversary.minusYears(1)
            val accrualStart = if (periodStart.isBefore(fromDate)) fromDate else periodStart
            if (!asOfDate.isBefore(accrualStart)) {
                val days = ChronoUnit.DAYS.between(accrualStart, asOfDate) + 1L
                interestTotal += dailyInterestMinor365(balance, annualRateBasisPoints) * days
            }
            break
        }
    }
    return interestTotal
}

fun dailyInterestMinor365(eligibleBalanceMinor: Long, annualRateBasisPoints: Int): Long {
    if (eligibleBalanceMinor == 0L || annualRateBasisPoints == 0) return 0L
    val balance = BigDecimal.valueOf(eligibleBalanceMinor)
    val annualRate = BigDecimal.valueOf(annualRateBasisPoints.toLong())
        .divide(BigDecimal.valueOf(10_000L), 12, MATH)
    return balance.multiply(annualRate)
        .divide(BigDecimal.valueOf(365L), 12, MATH)
        .setScale(0, MATH)
        .longValueExact()
}

private fun annualInterestMinor(balanceMinor: Long, annualRateBasisPoints: Int): Long {
    if (balanceMinor == 0L || annualRateBasisPoints == 0) return 0L
    return BigDecimal.valueOf(balanceMinor)
        .multiply(BigDecimal.valueOf(annualRateBasisPoints.toLong()))
        .divide(BigDecimal.valueOf(10_000L), 0, MATH)
        .longValueExact()
}

fun List<FeePaymentEntity>.totalAccruedInterestMinor(
    annualRateBasisPoints: Int,
    asOfDate: LocalDate,
): Long = sumOf { fee ->
    accruedCompoundInterestMinor(
        principalMinor = fee.amountMinor,
        annualRateBasisPoints = annualRateBasisPoints,
        fromDate = feePaymentStartDate(fee.year, fee.month),
        asOfDate = asOfDate,
    )
}

fun List<FeePaymentEntity>.portfolioDailyInterestMinor(
    annualRateBasisPoints: Int,
    asOfDate: LocalDate,
): Long {
    if (annualRateBasisPoints <= 0) return 0L
    return sumOf { fee ->
        val from = feePaymentStartDate(fee.year, fee.month)
        if (asOfDate.isBefore(from)) return@sumOf 0L
        val principal = fee.amountMinor
        val accrued = accruedCompoundInterestMinor(principal, annualRateBasisPoints, from, asOfDate)
        val balance = principal + accrued
        dailyInterestMinor365(balance, annualRateBasisPoints)
    }
}