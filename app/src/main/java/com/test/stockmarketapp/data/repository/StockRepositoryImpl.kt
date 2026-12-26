package com.test.stockmarketapp.data.repository

import com.test.stockmarketapp.data.csv.CSVParser
import com.test.stockmarketapp.data.local.StockDatabase
import com.test.stockmarketapp.data.mapper.toCompanyListing
import com.test.stockmarketapp.data.mapper.toCompanyListingEntity
import com.test.stockmarketapp.data.remote.StockApi
import com.test.stockmarketapp.domain.model.CompanyListing
import com.test.stockmarketapp.domain.model.DailyPrice
import com.test.stockmarketapp.domain.repository.StockRepository
import com.test.stockmarketapp.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private const val NO_CONNECTION = "Couldn't load this. Check your connection and try again."
private const val NO_DATA = "No prices right now. The free service allows 25 lookups a day, so try again later."

@Singleton
class StockRepositoryImpl @Inject constructor(
    private val api: StockApi,
    db: StockDatabase,
    private val listingsParser: CSVParser<CompanyListing>,
    private val pricesParser: CSVParser<DailyPrice>
) : StockRepository {
    private val dao = db.dao

    // Prices change once a day, and lookups are limited
    private val prices = mutableMapOf<String, List<DailyPrice>>()

    override fun getCompanyListings(fetchFromRemote: Boolean, query: String): Flow<Resource<List<CompanyListing>>> =
        flow {
            emit(Resource.Loading(true))
            val saved = search(query)
            emit(Resource.Success(saved))
            if (fetchFromRemote || (saved.isEmpty() && query.isBlank())) {
                val listings = load { listingsParser.parse(api.getListings().byteStream()) }
                if (listings.isNullOrEmpty()) {
                    emit(Resource.Error(if (listings == null) NO_CONNECTION else NO_DATA))
                } else {
                    dao.clearCompanyListings()
                    dao.insertCompanyListings(listings.map { it.toCompanyListingEntity() })
                    emit(Resource.Success(search(query)))
                }
            }
            emit(Resource.Loading(false))
        }

    override suspend fun getCompany(symbol: String) = dao.getCompany(symbol)?.toCompanyListing()

    override suspend fun getDailyPrices(symbol: String): Resource<List<DailyPrice>> {
        prices[symbol]?.let { return Resource.Success(it) }
        val loaded = load { pricesParser.parse(api.getDailyPrices(symbol).byteStream()) }
            ?: return Resource.Error(NO_CONNECTION)
        if (loaded.isEmpty()) return Resource.Error(NO_DATA)
        prices[symbol] = loaded
        return Resource.Success(loaded)
    }

    private suspend fun search(query: String) = dao.searchCompanyListing(query).map { it.toCompanyListing() }

    private suspend fun <T> load(block: suspend () -> List<T>): List<T>? = try {
        block()
    } catch (e: IOException) {
        null
    } catch (e: HttpException) {
        null
    }
}
