package com.test.stockmarketapp.presentation.company_info

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.test.stockmarketapp.domain.repository.StockRepository
import com.test.stockmarketapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompanyInfoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: StockRepository
) : ViewModel() {
    var state by mutableStateOf(CompanyInfoState())
        private set
    private val symbol = checkNotNull(savedStateHandle.get<String>("symbol"))

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null, company = repository.getCompany(symbol))
            val result = repository.getDailyPrices(symbol)
            state = state.copy(
                prices = result.data.orEmpty(),
                error = (result as? Resource.Error)?.message,
                isLoading = false
            )
        }
    }

    fun show(range: Range) {
        state = state.copy(range = range)
    }
}
