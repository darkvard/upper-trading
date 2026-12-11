package com.upper.trading.presentation.features.card.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardGroup
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap

private const val POPULAR_CARDS_KEY = "POPULAR_CARDS_KEY"
private const val STICKY_HEADER_KEY = "CARD_STICKY_HEADER_KEY"
private const val CARDS_KEY = "CARDS_KEY"

@Composable
fun CardBrandContent(
    groupedCards: ImmutableMap<CardGroup, List<CardBrand>>,
    popularCards: ImmutableList<CardBrand>,
    selectedCard: CardBrand?,
    onCardClick: (CardBrand) -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    isLoading: Boolean = false,
    style: CardBrandBottomSheetStyle = CardBrandBottomSheetDefaults.style
) {
    val isEmpty = popularCards.isEmpty() && groupedCards.isEmpty()
    if (!isLoading && isEmpty && searchQuery.isNotBlank()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.no_results_for_query, searchQuery),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
        return
    }

    val showPlaceholders = isLoading || isEmpty
    LoadingContent(modifier, enabled = showPlaceholders) { loadingModifier ->
        LazyColumn(
            modifier = loadingModifier,
            userScrollEnabled = !showPlaceholders,
            verticalArrangement = Arrangement.spacedBy(style.cardListSpacing),
        ) {
            if (showPlaceholders || popularCards.isNotEmpty()) {
                item(key = POPULAR_CARDS_KEY) {
                    PopularSection(style, showPlaceholders) {
                        if (showPlaceholders) {
                            placeholderChipWidths.forEach { width ->
                                PopularCardChip(
                                    item = null,
                                    onClick = {},
                                    style = style,
                                    placeholderWidth = width
                                )
                            }
                        } else {
                            popularCards.forEach { item ->
                                PopularCardChip(
                                    item = item,
                                    isSelected = item.type == selectedCard?.type,
                                    onClick = { onCardClick(item) },
                                    style = style,
                                )
                            }
                        }
                    }
                }
            }

            if (showPlaceholders) {
                placeholderRowWidths.forEachIndexed { section, widths ->
                    item(key = "placeholder-header-$section", contentType = STICKY_HEADER_KEY) {
                        GroupHeader(text = "", isLoading = true, style = style)
                    }
                    items(
                        count = widths.size,
                        key = { index -> "placeholder-row-$section-$index" },
                        contentType = { CARDS_KEY },
                    ) { index ->
                        CardBrandRowItem(
                            item = null,
                            onClick = {},
                            style = style,
                            placeholderWidth = widths[index]
                        )
                    }
                }
            } else {
                groupedCards.forEach { (group, rows) ->
                    stickyHeader(
                        key = "${STICKY_HEADER_KEY}_${group.name}",
                        contentType = STICKY_HEADER_KEY
                    ) {
                        GroupHeader(
                            text = stringResource(group.titleRes),
                            isLoading = false,
                            style = style
                        )
                    }
                    items(rows, key = { it.type.name }, contentType = { CARDS_KEY }) { item ->
                        CardBrandRowItem(
                            item = item,
                            isSelected = item.type == selectedCard?.type,
                            onClick = { onCardClick(item) },
                            style = style,
                        )
                    }
                }
            }
        }
    }
}

private val placeholderChipWidths = listOf(44.dp, 76.dp, 96.dp, 40.dp, 68.dp)
private val placeholderRowWidths = listOf(
    listOf(72.dp, 96.dp, 120.dp, 84.dp),
    listOf(80.dp, 68.dp),
    listOf(88.dp, 74.dp, 64.dp, 90.dp),
)

@Composable
private fun PopularSection(
    style: CardBrandBottomSheetStyle,
    isLoading: Boolean,
    chips: @Composable androidx.compose.foundation.layout.FlowRowScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        ShimmerSlotText(
            isLoading = isLoading,
            text = stringResource(R.string.popular_cards).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            placeholderWidth = 100.dp,
        )
        Spacer(Modifier.height(style.popularHeaderSpacingBottom))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
            verticalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
            content = chips,
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = style.dividerPaddingVertical),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun GroupHeader(text: String, isLoading: Boolean, style: CardBrandBottomSheetStyle) {
    ShimmerSlotText(
        isLoading = isLoading,
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                vertical = style.stickyHeaderPaddingVertical,
                horizontal = style.itemRowPaddingHorizontal
            ),
        color = MaterialTheme.colorScheme.primary,
        placeholderWidth = 64.dp,
    )
}
