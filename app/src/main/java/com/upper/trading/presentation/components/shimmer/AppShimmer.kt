package com.upper.trading.presentation.components.shimmer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview

/**
 * Applies a sweeping shimmer placeholder overlay when [visible] is true,
 * hiding the underlying content while preserving its measured bounds.
 */
fun Modifier.shimmerPlaceholder(
    visible: Boolean = true,
    shape: Shape = RoundedCornerShape(8.dp)
): Modifier = composed {
    if (!visible) return@composed this

    var size by remember { mutableStateOf(IntSize.Zero) }
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val widthPx = size.width.toFloat().coerceAtLeast(1f)
    val startOffsetX by transition.animateFloat(
        initialValue = -widthPx,
        targetValue = widthPx * 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset_x"
    )

    val baseColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val highlightColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)

    this
        .clip(shape)
        .onGloballyPositioned { size = it.size }
        .drawWithContent {
            val height = size.height.toFloat().coerceAtLeast(1f)
            drawRect(color = baseColor)
            drawRect(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to baseColor,
                        0.35f to baseColor,
                        0.5f to highlightColor,
                        0.65f to baseColor,
                        1.0f to baseColor
                    ),
                    start = Offset(startOffsetX, 0f),
                    end = Offset(startOffsetX + widthPx, height * 0.4f)
                )
            )
        }
}

/** Convenience skeleton placeholder box using [shimmerPlaceholder]. */
@Composable
fun AppShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    Box(modifier = modifier.shimmerPlaceholder(visible = true, shape = shape))
}

@ThemePreviews
@Composable
private fun PreviewAppShimmer() {
    TradingPreview {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppShimmerBox(
                modifier = Modifier.size(width = 120.dp, height = 16.dp),
                shape = RoundedCornerShape(4.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppShimmerBox(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape
                )
                AppShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}
