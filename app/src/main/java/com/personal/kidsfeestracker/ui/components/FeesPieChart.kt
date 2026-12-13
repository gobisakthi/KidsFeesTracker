package com.personal.kidsfeestracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personal.kidsfeestracker.domain.ClassFeeSlice
import com.personal.kidsfeestracker.util.formatInrMinor
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private const val PIE_SLICE_GAP_DEG = 2.4f

private data class SliceLayout(
    val slice: ClassFeeSlice,
    val percent: Double,
    val startAngleDeg: Float,
    val midAngleDeg: Float,
    val sweepDeg: Float,
)

private fun buildLayouts(active: List<ClassFeeSlice>, total: Double): List<SliceLayout> {
    val gap = if (active.size > 1) PIE_SLICE_GAP_DEG else 0f
    var start = -90f
    return active.map { slice ->
        var sweep = (360.0 * slice.totalMinor / total).toFloat()
        if (gap > 0f && sweep > gap) {
            start += gap / 2f
            sweep -= gap
        }
        val layout = SliceLayout(
            slice = slice,
            percent = slice.totalMinor / total * 100.0,
            startAngleDeg = start,
            midAngleDeg = start + sweep / 2f,
            sweepDeg = sweep,
        )
        start += sweep + gap / 2f
        layout
    }
}

private fun Color.onPieLabel(): Color =
    if (luminance() > 0.55f) Color(0xFF1F2937) else Color.White

@Composable
fun FeesByClassPieChart(
    slices: List<ClassFeeSlice>,
    modifier: Modifier = Modifier,
) {
    val active = slices.filter { it.totalMinor > 0L }
    if (active.isEmpty()) {
        Text(
            "Add fee payments to see breakdown by class.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val total = active.sumOf { it.totalMinor }.toDouble().coerceAtLeast(1.0)
    val layouts = remember(active, total) { buildLayouts(active, total) }

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(contentAlignment = Alignment.Center) {
            val chartSize = minOf(maxWidth, 280.dp)
            Box(Modifier.size(chartSize)) {
                Canvas(Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f * 0.92f
                    val topLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(radius * 2, radius * 2)
                    layouts.forEach { layout ->
                        if (layout.sweepDeg <= 0f) return@forEach
                        drawArc(
                            color = layout.slice.color,
                            startAngle = layout.startAngleDeg,
                            sweepAngle = layout.sweepDeg,
                            useCenter = true,
                            topLeft = topLeft,
                            size = arcSize,
                        )
                    }
                }
                layouts.forEach { layout ->
                    if (layout.sweepDeg < 8f) return@forEach
                    PieInnerLabel(
                        label = "Class ${layout.slice.schoolClass}",
                        percent = layout.percent,
                        midAngleDeg = layout.midAngleDeg,
                        sweepDeg = layout.sweepDeg,
                        chartRadius = chartSize / 2,
                        labelColor = layout.slice.color.onPieLabel(),
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        active.forEach { slice ->
            val pct = slice.totalMinor / total * 100.0
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(slice.color),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Class ${slice.schoolClass}", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${"%.1f".format(Locale.US, pct)}% · ${formatInrMinor(slice.totalMinor)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.PieInnerLabel(
    label: String,
    percent: Double,
    midAngleDeg: Float,
    sweepDeg: Float,
    chartRadius: Dp,
    labelColor: Color,
) {
    val rad = Math.toRadians(midAngleDeg.toDouble())
    val labelRadius = chartRadius * 0.55f
    val offsetX = labelRadius * cos(rad).toFloat()
    val offsetY = labelRadius * sin(rad).toFloat()
    val maxChars = when {
        sweepDeg >= 45f -> 12
        sweepDeg >= 22f -> 8
        sweepDeg >= 12f -> 5
        else -> 0
    }
    val display = if (maxChars > 0) {
        label.take(maxChars).let { if (it.length < label.length) "$it…" else it }
    } else {
        ""
    }

    Column(
        modifier = Modifier
            .align(Alignment.Center)
            .offset(x = offsetX, y = offsetY),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (display.isNotEmpty()) {
            Text(
                text = display,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium,
            )
        }
        if (sweepDeg >= 8f) {
            Text(
                text = "${"%.1f".format(Locale.US, percent)}%",
                style = MaterialTheme.typography.titleSmall,
                color = labelColor,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}