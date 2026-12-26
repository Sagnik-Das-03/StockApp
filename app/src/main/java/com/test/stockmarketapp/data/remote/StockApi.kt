package com.test.stockmarketapp.data.remote

import com.test.stockmarketapp.BuildConfig
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

/** Alpha Vantage's free endpoints. They allow 25 calls a day. */
interface StockApi {
    @GET("query?function=LISTING_STATUS")
    suspend fun getListings(@Query("apikey") apiKey: String = BuildConfig.ALPHA_VANTAGE_KEY): ResponseBody

    @GET("query?function=TIME_SERIES_DAILY&datatype=csv")
    suspend fun getDailyPrices(
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String = BuildConfig.ALPHA_VANTAGE_KEY
    ): ResponseBody

    companion object {
        const val BASE_URL = "https://www.alphavantage.co"
    }
}
