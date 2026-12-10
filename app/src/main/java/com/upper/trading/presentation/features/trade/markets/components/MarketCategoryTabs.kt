package com.upper.trading.presentation.features.trade.markets.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
import com.upper.trading.presentation.features.trade.markets.MarketsState.Category
import kotlinx.coroutines.launch

@Composable
internal fun MarketCategoryTabs(
    selected: Category,
    onSelect: (Category) -> Unit,
    shimmer: SharedShimmer? = null,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val textStyle = MaterialTheme.typography.labelMedium
    val spacing = 8.dp
    val labelPadding = 8.dp
    val labels = Category.entries.map { stringResource(it.label) }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val visibleTabCount = if (maxWidth >= 480.dp) 5.5f else 4.5f
        val baseWidth = ((maxWidth - spacing * visibleTabCount.toInt()) / visibleTabCount)
            .coerceAtLeast(64.dp)
        fun labelMetrics(index: Int) =
            textMeasurer.measure(labels[index], style = textStyle, maxLines = 1, softWrap = false)

        fun tabWidthPx(index: Int): Int = with(density) {
            maxOf(baseWidth.roundToPx(), labelMetrics(index).size.width + (labelPadding * 2).roundToPx())
        }

        Box {
            LazyRow(
                modifier = if (shimmer == null) {
                    Modifier
                        .padding(bottom = 1.dp)
                        .selectableGroup()
                        .scrollEdgeFade(listState, MaterialTheme.colorScheme.background)
                } else {
                    Modifier.padding(bottom = 1.dp)
                },
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(spacing),
                userScrollEnabled = shimmer == null,
            ) {
                items(Category.entries, key = { it.name }) { category ->
                    val label = labels[category.ordinal]
                    val metrics = labelMetrics(category.ordinal)
                    val labelWidth = with(density) { metrics.size.width.toDp() }
                    val labelHeight = with(density) { metrics.size.height.toDp() }
                    val tabWidth = with(density) { tabWidthPx(category.ordinal).toDp() }
                    if (shimmer != null) {
                        Box(
                            modifier = Modifier.width(tabWidth).heightIn(min = 44.dp).padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ShimmerShapeSlot(
                                shimmer,
                                Modifier.width(labelWidth).height(labelHeight),
                                RoundedCornerShape(4.dp),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.width(tabWidth).heightIn(min = 44.dp)
                                .selectable(
                                    selected = category == selected,
                                    role = Role.Tab,
                                    onClick = {
                                        onSelect(category)
                                        scope.launch {
                                            listState.revealTabWithNeighbors(
                                                index = category.ordinal,
                                                itemSpacing = with(density) { spacing.roundToPx() },
                                                tabWidth = ::tabWidthPx,
                                            )
                                        }
                                    },
                                ),
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.align(Alignment.Center).padding(vertical = 8.dp),
                                style = textStyle,
                                maxLines = 1,
                                softWrap = false,
                                color = if (category == selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                            )
                            if (category == selected) {
                                Box(
                                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            )
        }
    }
}

private suspend fun LazyListState.revealTabWithNeighbors(
    index: Int,
    itemSpacing: Int,
    tabWidth: (Int) -> Int,
) {
    stopScroll()
    val layout = layoutInfo
    val tab = layout.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val previousWidth = if (index > 0) tabWidth(index - 1) else 0
    val previousPeek = if (previousWidth > 0) previousWidth / 2 + itemSpacing else 0
    val nextPeek = if (index + 1 < layout.totalItemsCount) tabWidth(index + 1) / 2 + itemSpacing else 0

    // Keep the current position when the chosen tab and most of both peeks are already visible.
    if (tab.offset - layout.viewportStartOffset >= (previousPeek - 1).coerceAtLeast(0) &&
        layout.viewportEndOffset - (tab.offset + tab.size) >= (nextPeek - 1).coerceAtLeast(0)
    ) return

    val viewportWidth = layout.viewportEndOffset - layout.viewportStartOffset
    if (index > 0 && tab.size + previousPeek <= viewportWidth) {
        animateScrollToItem(index - 1, scrollOffset = previousWidth / 2)
    } else {
        animateScrollToItem(index)
    }
}

private fun Modifier.scrollEdgeFade(state: LazyListState, background: Color): Modifier = drawWithCache {
    val width = minOf(12.dp.toPx(), size.width / 2)
    val transparent = background.copy(alpha = 0f)
    val leftBrush = Brush.horizontalGradient(listOf(background, transparent), endX = width)
    val rightBrush = Brush.horizontalGradient(
        listOf(transparent, background),
        startX = size.width - width,
        endX = size.width,
    )
    val isLtr = layoutDirection == LayoutDirection.Ltr
    onDrawWithContent {
        drawContent()
        if (if (isLtr) state.canScrollBackward else state.canScrollForward) {
            drawRect(brush = leftBrush, size = Size(width, size.height))
        }
        if (if (isLtr) state.canScrollForward else state.canScrollBackward) {
            drawRect(
                brush = rightBrush,
                topLeft = Offset(size.width - width, 0f),
                size = Size(width, size.height),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketCategoryTabs() {
    TradingPreview {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            MarketCategoryTabs(
                selected = Category.Cryptocurrency,
                onSelect = {},
            )
            LoadingContent { shimmer, _ ->
                MarketCategoryTabs(
                    selected = Category.Cryptocurrency,
                    onSelect = {},
                    shimmer = shimmer,
                )
            }
        }
    }
}
