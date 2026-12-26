package com.test.stockmarketapp.data.csv

import com.opencsv.CSVReader
import com.test.stockmarketapp.domain.model.DailyPrice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.InputStreamReader
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Oldest day first. Empty when the service sends a message in place of prices. */
@Singleton
class DailyPriceParser @Inject constructor() : CSVParser<DailyPrice> {
    override suspend fun parse(stream: InputStream): List<DailyPrice> = withContext(Dispatchers.IO) {
        CSVReader(InputStreamReader(stream)).use { reader ->
            reader.readAll().drop(1).mapNotNull { line ->
                if (line.size < 6) return@mapNotNull null
                DailyPrice(
                    date = LocalDate.parse(line[0]),
                    open = line[1].toDouble(),
                    high = line[2].toDouble(),
                    low = line[3].toDouble(),
                    close = line[4].toDouble(),
                    volume = line[5].toLong()
                )
            }
        }
            // Holidays are listed with no trades
            .filter { it.volume > 0 }
            .sortedBy { it.date }
    }
}
