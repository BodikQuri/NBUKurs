package ua.bodikquri.kurs.feature.details

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Minimal line chart: values are scaled between their own min and max, oldest
 * on the left. Drawing only; all numbers shown as text live outside.
 *
 * @param description read by TalkBack instead of the (invisible to it) drawing.
 */
@Composable
internal fun RateChart(
    values: List<Double>,
    lineColor: Color,
    description: String,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        if (values.size < 2) return@Canvas
        val min = values.min()
        val max = values.max()
        // A flat line (all values equal) is drawn in the middle instead of dividing by 0.
        val span = (max - min).takeIf { it > 0.0 }
        val strokeWidth = 2.dp.toPx()
        val stepX = size.width / (values.size - 1)

        fun yOf(value: Double): Float {
            val fraction = if (span == null) 0.5 else (value - min) / span
            // Inset by half the stroke so the extremes aren't clipped.
            val usable = size.height - strokeWidth
            return (size.height - strokeWidth / 2 - fraction * usable).toFloat()
        }

        val path = Path().apply {
            values.forEachIndexed { index, value ->
                val point = Offset(index * stepX, yOf(value))
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
