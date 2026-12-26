package com.test.stockmarketapp.presentation.company_info

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.test.stockmarketapp.domain.model.DailyPrice
import com.test.stockmarketapp.presentation.Message
import com.test.stockmarketapp.ui.theme.Down
import com.test.stockmarketapp.ui.theme.Muted
import com.test.stockmarketapp.ui.theme.Up
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DAY = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private fun money(value: Double) = String.format(Locale.US, "%,.2f", value)

@Composable
@Destination
fun CompanyInfoScreen(
    symbol: String,
    navigator: DestinationsNavigator,
    viewModel: CompanyInfoViewModel = hiltViewModel()
) {
    val state = viewModel.state
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(start = 8.dp, top = 12.dp, end = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navigator.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.padding(start = 4.dp)) {
                Text(state.company?.name ?: symbol, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                Text(listOfNotNull(symbol, state.company?.exchange).joinToString(" · "), color = Muted, fontSize = 14.sp)
            }
        }
        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            state.error != null -> Message(state.error, onRetry = viewModel::load)
            else -> Prices(state, viewModel::show)
        }
    }
}

@Composable
private fun Prices(state: CompanyInfoState, onRange: (Range) -> Unit) {
    val shown = state.shown
    val last = shown.last()
    val change = last.close - shown.first().close
    val percent = change / shown.first().close * 100
    val color = if (change >= 0) Up else Down
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("$" + money(last.close), fontSize = 42.sp, fontWeight = FontWeight.Bold)
        Text(
            String.format(Locale.US, "%s%,.2f (%.2f%%)", if (change >= 0) "+" else "−", Math.abs(change), Math.abs(percent)),
            color = color, fontWeight = FontWeight.SemiBold
        )
        StockChart(
            closes = shown.map { it.close },
            color = color,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .padding(top = 20.dp)
        )
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), Arrangement.SpaceBetween) {
            Text(shown.first().date.format(DAY), color = Muted, fontSize = 12.sp)
            Text(last.date.format(DAY), color = Muted, fontSize = 12.sp)
        }
        RangePicker(state.range, onRange)
        Stats(shown, last)
        Text(
            "Closing prices from Alpha Vantage, updated after each trading day.",
            color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 18.dp)
        )
    }
}

@Composable
private fun RangePicker(selected: Range, onRange: (Range) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colors.surface)
            .padding(4.dp)
    ) {
        Range.values().forEach { range ->
            val on = range == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (on) MaterialTheme.colors.primary else MaterialTheme.colors.surface)
                    .clickable { onRange(range) }
                    .padding(vertical = 12.dp),
                Alignment.Center
            ) {
                Text(
                    range.label,
                    color = if (on) MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun Stats(shown: List<DailyPrice>, last: DailyPrice) {
    val stats = listOf(
        "Open" to money(last.open),
        "Volume" to String.format(Locale.US, "%,d", last.volume),
        "Day high" to money(last.high),
        "Day low" to money(last.low),
        "Highest in range" to money(shown.maxOf { it.high }),
        "Lowest in range" to money(shown.minOf { it.low })
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (label, value) ->
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colors.surface)
                            .padding(16.dp)
                    ) {
                        Text(label, color = Muted, fontSize = 13.sp)
                        Text(value, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
