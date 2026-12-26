package com.test.stockmarketapp.presentation.company_info

import com.test.stockmarketapp.domain.model.CompanyListing
import com.test.stockmarketapp.domain.model.DailyPrice

data class CompanyInfoState(
    val company: CompanyListing? = null,
    val prices: List<DailyPrice> = emptyList(),
    val range: Range = Range.THREE_MONTHS,
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val shown get() = prices.takeLast(range.days)
}

/** Counted in trading days. */
enum class Range(val label: String, val days: Int) {
    WEEK("1W", 6), MONTH("1M", 22), THREE_MONTHS("3M", 64)
}
