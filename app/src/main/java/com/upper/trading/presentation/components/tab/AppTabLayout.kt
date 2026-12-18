package com.upper.trading.presentation.components.tab

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabIndicatorScope
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

enum class AppTabLayoutMode { Scrollable, Centered, Fixed }

/** Displays fixed or scrollable Material 3 tabs. The selected item must be in [items]. */
@Composable
internal fun <T : Any> AppTabLayout(
    items: ImmutableList<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    mode: AppTabLayoutMode = AppTabLayoutMode.Scrollable,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    indicatorColor: Color = selectedColor,
    unselectedColor: Color = MaterialTheme.colorScheme.onSurface,
    minimumHeight: Dp = 44.dp,
) {
    val selectedIndex = items.indexOf(selected)
    if (selectedIndex < 0) return

    val colors = MaterialTheme.colorScheme
    val spacing = 8.dp

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val rowModifier = if (isLoading) {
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
        }
        val divider: @Composable () -> Unit = {
            HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
        }

        if (mode == AppTabLayoutMode.Fixed) {
            val fixedTabWidth = maxWidth / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = fixedTabWidth * selectedIndex,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "AppTabIndicatorOffset",
            )
            Column(modifier = rowModifier.background(colors.background)) {
                Row(Modifier.fillMaxWidth()) {
                    items.forEachIndexed { index, item ->
                        AppTabItem(
                            selected = index == selectedIndex,
                            onSelect = { onSelect(item) },
                            title = label(item),
                            isLoading = isLoading,
                            textStyle = textStyle,
                            selectedColor = selectedColor,
                            unselectedColor = unselectedColor,
                            modifier = Modifier.weight(1f).heightIn(min = minimumHeight),
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().heightIn(min = 2.dp)) {
                    Box(
                        Modifier
                            .align(Alignment.CenterStart)
                            .offset {
                                IntOffset(x = indicatorOffset.roundToPx(), y = 0)
                            }
                            .width(fixedTabWidth)
                            .heightIn(min = 2.dp)
                            .background(if (isLoading) Color.Transparent else indicatorColor),
                    )
                }
                divider()
            }
        } else {
            val indicator: @Composable TabIndicatorScope.() -> Unit = {
                if (!isLoading) TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(selectedIndex)
                        .padding(end = if (mode == AppTabLayoutMode.Scrollable && selectedIndex < items.lastIndex) spacing else 0.dp),
                    height = 2.dp,
                    color = indicatorColor,
                )
            }
            val measurer = rememberTextMeasurer()
            val density = LocalDensity.current
            val visibleTabs = if (maxWidth >= 480.dp) 5.5f else 4.5f
            val tabWidth = ((maxWidth - spacing * visibleTabs.toInt()) / visibleTabs)
                .coerceAtLeast(64.dp)
            val widths = items.map { item ->
                with(density) { measurer.measure(label(item), style = textStyle).size.width.toDp() } + 24.dp
            }
            val groupWidth = widths.fold(0.dp) { sum, width -> sum + width.coerceAtLeast(64.dp) }

            PrimaryScrollableTabRow(
                selectedTabIndex = selectedIndex,
                modifier = rowModifier,
                edgePadding = if (mode == AppTabLayoutMode.Centered) {
                    ((maxWidth - groupWidth) / 2).coerceAtLeast(0.dp)
                } else {
                    0.dp
                },
                minTabWidth = 64.dp,
                containerColor = colors.background,
                indicator = indicator,
                divider = divider,
            ) {
                items.forEachIndexed { index, item ->
                    val title = label(item)
                    val labelWidth = with(density) {
                        measurer.measure(title, style = textStyle, maxLines = 1, softWrap = false)
                            .size.width.toDp()
                    }
                    val endGap = if (index < items.lastIndex) spacing else 0.dp
                    val itemModifier = Modifier
                        .width(if (mode == AppTabLayoutMode.Centered) {
                            widths[index].coerceAtLeast(64.dp)
                        } else {
                            maxOf(tabWidth, labelWidth + 16.dp) + endGap
                        })
                        .padding(end = endGap)
                        .heightIn(min = minimumHeight)
                    AppTabItem(
                        selected = index == selectedIndex,
                        onSelect = { onSelect(item) },
                        title = title,
                        isLoading = isLoading,
                        textStyle = textStyle,
                        selectedColor = selectedColor,
                        unselectedColor = unselectedColor,
                        modifier = itemModifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppTabItem(
    selected: Boolean,
    onSelect: () -> Unit,
    title: String,
    isLoading: Boolean,
    textStyle: TextStyle,
    selectedColor: Color,
    unselectedColor: Color,
    modifier: Modifier,
) {
    if (isLoading) {
        ShimmerSlotText(
            isLoading = true,
            text = title,
            style = textStyle,
            modifier = modifier.padding(vertical = 8.dp),
            placeholderWidth = 32.dp,
            textAlign = TextAlign.Center,
        )
        return
    }
    Tab(
        selected = selected,
        onClick = onSelect,
        modifier = modifier,
        selectedContentColor = selectedColor,
        unselectedContentColor = unselectedColor,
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

private val previewTabs = persistentListOf(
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
