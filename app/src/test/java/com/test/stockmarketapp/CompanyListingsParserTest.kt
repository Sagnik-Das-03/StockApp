package com.test.stockmarketapp

import com.test.stockmarketapp.data.csv.CompanyListingsParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CompanyListingsParserTest {
    @Test
    fun `companies without a name are left out`() = runBlocking {
        val csv = "symbol,name,exchange\nACFN,,NASDAQ\nAAPL,Apple Inc,NASDAQ"
        val companies = CompanyListingsParser().parse(csv.byteInputStream())
        assertEquals(listOf("AAPL"), companies.map { it.symbol })
    }
}
