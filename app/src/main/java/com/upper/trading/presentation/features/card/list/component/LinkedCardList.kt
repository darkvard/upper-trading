package com.upper.trading.presentation.features.card.list.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.features.card.list.ListCardIntent
import com.upper.trading.presentation.features.card.list.ListCardState

@Composable
internal fun LinkedCardList(
    state: ListCardState,
    onIntent: (ListCardIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = state.isLoading && state.items.isEmpty()
    LoadingContent(modifier, enabled = isLoading) { loadingModifier ->
        Column(loadingModifier.fillMaxWidth()) {
            ShimmerSlotText(
                isLoading = isLoading,
                text = stringResource(R.string.card_list),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
                placeholderWidth = 112.dp,
            )

            if (!isLoading && state.items.isEmpty()) {
                EmptyCardListState(Modifier.weight(1f).fillMaxWidth())
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    userScrollEnabled = !isLoading,
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (isLoading) {
                        items(3, key = { "card-placeholder-$it" }) { CardRow(card = null) }
                    } else {
                        items(state.items, key = { it.card.id }) { item ->
                            SwipeableCardRow(
                                card = item.card,
                                isRevealed = item.isSwipeRevealed,
                                onRevealChange = { onIntent(ListCardIntent.ToggleCardSwipe(item.card.id, it)) },
                                onDeleteClick = { onIntent(ListCardIntent.RequestDeleteCard(item.card)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCardListState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CreditCard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(R.string.no_cards_linked),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.no_cards_linked_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
