package com.personal.kidsfeestracker.domain

import androidx.compose.ui.graphics.Color
import com.personal.kidsfeestracker.data.local.entity.FeePaymentEntity
import com.personal.kidsfeestracker.ui.theme.PiePalette

data class ClassFeeSlice(
    val schoolClass: String,
    val totalMinor: Long,
    val color: Color,
)

fun List<FeePaymentEntity>.slicesBySchoolClass(): List<ClassFeeSlice> {
    if (isEmpty()) return emptyList()
    return groupBy { it.schoolClass.trim().ifEmpty { "—" } }
        .map { (classLabel, payments) -> classLabel to payments.sumOf { it.amountMinor } }
        .filter { (_, total) -> total > 0L }
        .sortedByDescending { (_, total) -> total }
        .mapIndexed { index, (classLabel, totalMinor) ->
            ClassFeeSlice(
                schoolClass = classLabel,
                totalMinor = totalMinor,
                color = PiePalette[index % PiePalette.size],
            )
        }
}