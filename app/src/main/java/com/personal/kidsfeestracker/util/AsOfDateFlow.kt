package com.personal.kidsfeestracker.util

import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Emits today on subscribe and refreshes periodically so interest totals stay current. */
fun asOfDateFlow(refreshMs: Long = 60_000L): Flow<LocalDate> = flow {
    while (true) {
        emit(LocalDate.now())
        delay(refreshMs)
    }
}