package com.test.stockmarketapp.domain.model

import java.time.LocalDate

data class DailyPrice(
    val date: LocalDate,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long
)
