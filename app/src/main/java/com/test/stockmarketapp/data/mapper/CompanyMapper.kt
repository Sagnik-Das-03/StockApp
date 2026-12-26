package com.test.stockmarketapp.data.mapper

import com.test.stockmarketapp.data.local.CompanyListingEntity
import com.test.stockmarketapp.domain.model.CompanyListing

fun CompanyListingEntity.toCompanyListing() = CompanyListing(name = name, symbol = symbol, exchange = exchange)

fun CompanyListing.toCompanyListingEntity() = CompanyListingEntity(name = name, symbol = symbol, exchange = exchange)
