package com.test.stockmarketapp.domain.repository

import com.test.stockmarketapp.domain.model.CompanyListing
import com.test.stockmarketapp.domain.model.DailyPrice
import com.test.stockmarketapp.util.Resource
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun getCompanyListings(fetchFromRemote: Boolean, query: String): Flow<Resource<List<CompanyListing>>>

    suspend fun getCompany(symbol: String): CompanyListing?

    suspend fun getDailyPrices(symbol: String): Resource<List<DailyPrice>>
}
