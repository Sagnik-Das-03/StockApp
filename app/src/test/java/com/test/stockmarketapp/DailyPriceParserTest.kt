package com.test.stockmarketapp

import com.test.stockmarketapp.data.csv.DailyPriceParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPriceParserTest {
    private fun parse(text: String) = runBlocking { DailyPriceParser().parse(text.byteInputStream()) }

    @Test
    fun readsPricesOldestFirstWithoutHolidays() {
        val prices = parse(
            "timestamp,open,high,low,close,volume\n" +
                "2026-12-25,284.53,284.53,284.53,284.53,0\n" +
                "2026-12-24,281.59,285.779,280.985,284.53,1722487\n" +
                "2026-12-23,281.5,282.4699,278.53,280.08,2905770\n"
        )
        assertEquals(listOf(280.08, 284.53), prices.map { it.close })
    }

    @Test
    fun treatsAMessageAsNoPrices() {
        assertEquals(0, parse("{\n    \"Information\": \"You have reached the limit\"\n}").size)
    }
}
