package com.test.stockmarketapp.presentation.company_listings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.test.stockmarketapp.presentation.Message
import com.test.stockmarketapp.presentation.destinations.CompanyInfoScreenDestination

@Composable
@Destination(start = true)
fun CompanyListingsScreen(
    navigator: DestinationsNavigator,
    viewModel: CompanyListingsViewModel = hiltViewModel()
) {
    val state = viewModel.state
    val search = { text: String -> viewModel.onEvent(CompanyListingsEvent.OnSearchQueryChange(text)) }
    val refresh = { viewModel.onEvent(CompanyListingsEvent.Refresh) }
    Column(Modifier.fillMaxSize()) {
        Text(
            "Stocks", fontSize = 30.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 20.dp, top = 20.dp)
        )
        TextField(
            value = state.searchQuery,
            onValueChange = search,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 14.dp),
            placeholder = { Text("Company or symbol") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { search("") }) { Icon(Icons.Default.Close, contentDescription = "Clear") }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = TextFieldDefaults.textFieldColors(
                backgroundColor = MaterialTheme.colors.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        if (state.companies.isEmpty() && !state.isLoading) {
            Message(state.error ?: "No company matches your search.", onRetry = refresh.takeIf { state.error != null })
            return@Column
        }
        SwipeRefresh(rememberSwipeRefreshState(state.isLoading), onRefresh = refresh) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp, 0.dp, 20.dp, 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.companies) { company ->
                    CompanyItem(company) { navigator.navigate(CompanyInfoScreenDestination(company.symbol)) }
                }
            }
        }
    }
}
