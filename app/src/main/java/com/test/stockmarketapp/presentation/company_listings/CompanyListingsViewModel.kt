package com.test.stockmarketapp.presentation.company_listings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.stockmarketapp.domain.repository.StockRepository
import com.test.stockmarketapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompanyListingsViewModel @Inject constructor(private val repository: StockRepository) : ViewModel() {
    var state by mutableStateOf(CompanyListingsState())
        private set
    private var job: Job? = null

    init {
        load()
    }

    fun onEvent(event: CompanyListingsEvent) {
        when (event) {
            is CompanyListingsEvent.Refresh -> load(fetchFromRemote = true)
            is CompanyListingsEvent.OnSearchQueryChange -> {
                state = state.copy(searchQuery = event.query)
                load(wait = 300L)
            }
        }
    }

    // Only the latest search or refresh may change the list
    private fun load(fetchFromRemote: Boolean = false, wait: Long = 0L) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(wait)
            state = state.copy(error = null)
            repository.getCompanyListings(fetchFromRemote, state.searchQuery.trim()).collect { result ->
                state = when (result) {
                    is Resource.Success -> state.copy(companies = result.data.orEmpty())
                    is Resource.Error -> state.copy(error = result.message)
                    is Resource.Loading -> state.copy(isLoading = result.isLoading)
                }
            }
        }
    }
}
