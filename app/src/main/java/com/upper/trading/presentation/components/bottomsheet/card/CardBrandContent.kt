package com.upper.trading.presentation.components.bottomsheet.card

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardGroup
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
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

    when {
        isLoading -> {
            CardBrandShimmerContent(style = style, modifier = modifier)
        }
        isEmpty && searchQuery.isNotBlank() -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_results_for_query, searchQuery),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
        isEmpty -> {
            CardBrandShimmerContent(style = style, modifier = modifier)
        }
        else -> {
            LazyColumn(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(style.cardListSpacing)
            ) {
                if (popularCards.isNotEmpty()) {
                    popularCardHeader(
                        items = popularCards,
                        itemSelected = selectedCard,
                        onClick = onCardClick,
                        style = style
                    )
                }

                stickyHeaderWithCardGroupSection(
                    groupedCards = groupedCards,
                    selectedCard = selectedCard,
                    onCardClick = onCardClick,
                    style = style
                )
            }
        }
    }
}

@Composable
private fun CardBrandShimmerContent(
    style: CardBrandBottomSheetStyle,
    modifier: Modifier = Modifier
) {
    val shimmerSections = remember {
        listOf(
            listOf(72.dp, 96.dp, 120.dp, 84.dp),
            listOf(80.dp, 68.dp),
            listOf(88.dp, 74.dp, 64.dp, 90.dp)
        )
    }

    LoadingContent(modifier) { shimmer, loadingModifier ->
        LazyColumn(
            modifier = loadingModifier,
            userScrollEnabled = false,
            verticalArrangement = Arrangement.spacedBy(style.cardListSpacing)
        ) {
            item(key = "SHIMMER_POPULAR_CARDS") {
                CardPopularSectionShimmer(shimmer = shimmer, style = style)
            }

            shimmerSections.forEachIndexed { sectionIndex, nameWidths ->
                item(key = "SHIMMER_CARD_HEADER_$sectionIndex") {
                    CardGroupHeaderShimmer(shimmer = shimmer, style = style)
                }

                items(
                    count = nameWidths.size,
                    key = { rowIndex -> "SHIMMER_CARD_ROW_${sectionIndex}_$rowIndex" }
                ) { rowIndex ->
                    CardBrandRowItemShimmer(
                        shimmer = shimmer,
                        nameWidth = nameWidths[rowIndex],
                        style = style
                    )
                }
            }
        }
    }
}

@Composable
private fun CardPopularSectionShimmer(
    shimmer: SharedShimmer,
    style: CardBrandBottomSheetStyle,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.popular_cards).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(style.popularHeaderSpacingBottom))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
            verticalArrangement = Arrangement.spacedBy(style.popularChipSpacing)
        ) {
            listOf(44.dp, 76.dp, 96.dp, 40.dp, 68.dp).forEach { chipWidth ->
                PopularCardChipShimmer(
                    shimmer = shimmer,
                    labelWidth = chipWidth,
                    style = style
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = style.dividerPaddingVertical),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun CardGroupHeaderShimmer(
    shimmer: SharedShimmer,
    style: CardBrandBottomSheetStyle,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                vertical = style.stickyHeaderPaddingVertical,
                horizontal = style.itemRowPaddingHorizontal
            )
    ) {
        ShimmerShapeSlot(
            shimmer = shimmer,
            modifier = Modifier.size(width = 64.dp, height = 16.dp),
            shape = RoundedCornerShape(4.dp)
        )
    }
}

private fun LazyListScope.popularCardHeader(
    items: ImmutableList<CardBrand>,
    itemSelected: CardBrand?,
    onClick: (CardBrand) -> Unit,
    modifier: Modifier = Modifier,
    style: CardBrandBottomSheetStyle = CardBrandBottomSheetDefaults.style
) {
    item(key = POPULAR_CARDS_KEY) {
        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.popular_cards).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(style.popularHeaderSpacingBottom))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
                verticalArrangement = Arrangement.spacedBy(style.popularChipSpacing)
            ) {
                items.forEach { card ->
                    PopularCardChip(
                        item = card,
                        isSelected = card.type == itemSelected?.type,
                        onClick = { onClick(card) },
                        style = style
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = style.dividerPaddingVertical),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

private fun LazyListScope.stickyHeaderWithCardGroupSection(
    groupedCards: ImmutableMap<CardGroup, List<CardBrand>>,
    selectedCard: CardBrand?,
    onCardClick: (CardBrand) -> Unit,
    modifier: Modifier = Modifier,
    style: CardBrandBottomSheetStyle = CardBrandBottomSheetDefaults.style
) {
    groupedCards.forEach { (group, cards) ->
        stickyHeader(
            key = "${STICKY_HEADER_KEY}_${group.name}",
            contentType = STICKY_HEADER_KEY
        ) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(
                        vertical = style.stickyHeaderPaddingVertical,
                        horizontal = style.itemRowPaddingHorizontal
                    )
            ) {
                Text(
                    text = stringResource(group.titleRes),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        items(
            count = cards.size,
            key = { index -> cards[index].type.name },
            contentType = { CARDS_KEY }
        ) { index ->
            val card = cards[index]
            CardBrandRowItem(
                item = card,
                isSelected = card.type == selectedCard?.type,
                onClick = { onCardClick(card) },
                style = style
            )
        }
    }
}
