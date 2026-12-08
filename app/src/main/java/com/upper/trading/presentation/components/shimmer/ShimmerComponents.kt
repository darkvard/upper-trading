package com.upper.trading.presentation.components.shimmer

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.purple4

/** Keeps the text slot's measured height identical in both preview states. */
@Composable
internal fun ShimmerTextSlot(
    @StringRes text: Int,
    shimmer: SharedShimmer?,
    style: TextStyle,
    width: Dp,
    modifier: Modifier = Modifier,
    lines: Int = 1
) {
    val height = with(LocalDensity.current) { style.lineHeight.toDp() * lines }
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        if (shimmer != null) {
            ShimmerShapeSlot(
                shimmer = shimmer,
                modifier = Modifier.width(width).height(height),
                shape = RoundedCornerShape(4.dp)
            )
        } else {
            Text(
                text = stringResource(text),
                modifier = Modifier.height(height),
                style = style,
                maxLines = lines,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Keeps a single-line skeleton the same height as the corresponding text. */
@Composable
internal fun SkeletonTextLine(
    @StringRes text: Int,
    shimmer: SharedShimmer,
    style: TextStyle,
    modifier: Modifier
) {
    val height = rememberTextMeasurer().measure(
        text = stringResource(text),
        style = style,
        maxLines = 1
    ).size.height
    ShimmerShapeSlot(
        shimmer = shimmer,
        modifier = modifier.height(with(LocalDensity.current) { height.toDp() }),
        shape = RoundedCornerShape(4.dp)
    )
}

/** Fills a fixed-size preview slot with either a neutral sample or the shared shimmer. */
@Composable
internal fun ShimmerShapeSlot(shimmer: SharedShimmer?, modifier: Modifier, shape: Shape) {
    Box(
        modifier = if (shimmer != null) {
            modifier
                .sharedShimmer(shimmer, shape)
                .clearAndSetSemantics {}
        } else {
            modifier.background(
                color = if (LocalIsDarkTheme.current) purple4 else MaterialTheme.colorScheme.primaryContainer,
                shape = shape
            )
        }
    )
}

/** Draws one locally swept placeholder using the host clock and the current draw bounds. */
private fun Modifier.sharedShimmer(
    shimmer: SharedShimmer,
    shape: Shape
): Modifier = clip(shape).drawWithCache {
    val progress = shimmer.progress
    val width = size.width
    if (progress == null || width <= 0f) {
        return@drawWithCache onDrawBehind { drawRect(shimmer.baseColor) }
    }

    val bandWidth = width * 0.45f
    val brush = Brush.linearGradient(
        colors = listOf(shimmer.baseColor, shimmer.highlightColor, shimmer.baseColor),
        start = Offset.Zero,
        end = Offset(bandWidth, 0f)
    )
    onDrawBehind {
        val offset = (width + bandWidth) * progress.value - bandWidth
        // Move the cached shader with the canvas while keeping the drawn rect in its original bounds.
        translate(left = offset) {
            drawRect(brush = brush, topLeft = Offset(-offset, 0f), size = size)
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewShimmerShapes() {
    TradingPreview {
        LoadingContent { shimmer, loadingModifier ->
            Column(
                modifier = loadingModifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerShapeSlot(
                    shimmer = shimmer,
                    modifier = Modifier.size(width = 120.dp, height = 16.dp),
                    shape = RoundedCornerShape(4.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShimmerShapeSlot(
                        shimmer = shimmer,
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape
                    )
                    ShimmerShapeSlot(
                        shimmer = shimmer,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewDataSlots() {
    TradingPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DataSlotPreviewRow(shimmer = null)
            LoadingContent { shimmer, _ -> DataSlotPreviewRow(shimmer) }
        }
    }
}

@Composable
private fun DataSlotPreviewRow(shimmer: SharedShimmer?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ShimmerShapeSlot(shimmer, Modifier.size(36.dp), RoundedCornerShape(4.dp))
        ShimmerTextSlot(
            R.string.main_preview_asset_name,
            shimmer,
            MaterialTheme.typography.bodyMedium,
            width = 64.dp
        )
    }
}
