package com.test.stockmarketapp.presentation.company_info

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun StockChart(closes: List<Double>, color: Color, modifier: Modifier = Modifier) {
    if (closes.size < 2) return
    Canvas(modifier) {
        val low = closes.minOf { it }
        // A flat week would otherwise divide by zero
        val spread = (closes.maxOf { it } - low).takeIf { it > 0 } ?: 1.0
        val edge = 8.dp.toPx()
        val points = closes.mapIndexed { i, close ->
            Offset(
                x = edge + i * (size.width - 2 * edge) / closes.lastIndex,
                y = edge + ((1 - (close - low) / spread) * (size.height - 2 * edge)).toFloat()
            )
        }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val area = Path().apply {
            addPath(line)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.35f), Color.Transparent)))
        drawPath(line, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color.copy(alpha = 0.3f), 8.dp.toPx(), points.last())
        drawCircle(color, 4.dp.toPx(), points.last())
    }
}
