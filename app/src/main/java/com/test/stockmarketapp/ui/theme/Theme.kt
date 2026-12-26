package com.test.stockmarketapp.ui.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColors(
    primary = Up,
    onPrimary = Color(0xFF05281A),
    background = Page,
    onBackground = Ink,
    surface = Card,
    onSurface = Ink,
    error = Down
)

@Composable
fun StockMarketAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colors = Colors, typography = Typography, shapes = Shapes, content = content)
}
