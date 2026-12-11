package com.upper.trading.presentation.components.tab

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText

/** Displays the platform Material 3 tab strip. The selected item must be in [items]. */
@Composable
internal fun <T : Any> AppTabLayout(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val selectedIndex = items.indexOf(selected)
    if (selectedIndex < 0) return

    val colors = MaterialTheme.colorScheme
    val textStyle = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val spacing = 8.dp

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val visibleTabs = if (maxWidth >= 480.dp) 5.5f else 4.5f
        val tabWidth = ((maxWidth - spacing * visibleTabs.toInt()) / visibleTabs)
            .coerceAtLeast(64.dp)

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedIndex,
            modifier = if (isLoading) {
                Modifier
                    .clearAndSetSemantics {}
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                            }
                        }
                    }
            } else {
                Modifier
            },
            edgePadding = 0.dp,
            minTabWidth = 64.dp,
            containerColor = colors.background,
            indicator = {
                if (!isLoading) TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(selectedIndex)
                        .padding(end = if (selectedIndex < items.lastIndex) spacing else 0.dp),
                    height = 2.dp,
                    color = colors.primary,
                )
            },
            divider = { HorizontalDivider(color = colors.outline.copy(alpha = 0.5f)) },
        ) {
            items.forEachIndexed { index, item ->
                val title = label(item)
                val labelWidth = with(density) {
                    measurer.measure(title, style = textStyle, maxLines = 1, softWrap = false)
                        .size.width.toDp()
                }
                val endGap = if (index < items.lastIndex) spacing else 0.dp
                val itemModifier = Modifier
                    .width(maxOf(tabWidth, labelWidth + 16.dp) + endGap)
                    .padding(end = endGap)
                    .heightIn(min = 44.dp)
                if (isLoading) {
                    ShimmerSlotText(
                        isLoading = true,
                        text = title,
                        style = textStyle,
                        modifier = itemModifier.padding(vertical = 8.dp),
                        placeholderWidth = 32.dp,
                        textAlign = TextAlign.Center,
                    )
                    return@forEachIndexed
                }
                Tab(
                    selected = index == selectedIndex,
                    onClick = { onSelect(item) },
                    modifier = itemModifier,
                    selectedContentColor = colors.primary,
                    unselectedContentColor = colors.onSurface,
                ) {
                    Text(
                        title,
                        modifier = Modifier.padding(vertical = 8.dp),
                        style = textStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private val previewTabs = listOf(
    R.string.main_all,
    R.string.market_category_crypto,
    R.string.market_category_stocks,
    R.string.market_category_forex,
    R.string.market_category_indices,
    R.string.market_category_commodities,
)

@ThemePreviews
@Composable
private fun PreviewAppTabLayout() {
    var selectedTab by rememberSaveable { mutableIntStateOf(previewTabs.first()) }
    TradingPreview {
        AppTabLayout(
            items = previewTabs,
            selected = selectedTab,
            onSelect = { selectedTab = it },
            label = { stringResource(it) },
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewAppTabLayoutShimmer() {
    TradingPreview {
        LoadingContent { loadingModifier ->
            AppTabLayout(
                items = previewTabs,
                selected = previewTabs.first(),
                onSelect = {},
                label = { stringResource(it) },
                isLoading = true,
                modifier = loadingModifier,
            )
        }
    }
}
