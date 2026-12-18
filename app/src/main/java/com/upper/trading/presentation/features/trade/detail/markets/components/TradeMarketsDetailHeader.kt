package com.upper.trading.presentation.features.trade.detail.markets.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.presentation.components.button.AppIconButton
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.features.trade.detail.markets.TradeMarketsDetailIntent
import com.upper.trading.presentation.features.trade.detail.markets.MarketInstrumentUiModel
import com.upper.trading.presentation.theme.AppColor

@Composable
internal fun TradeMarketsDetailHeader(
    model: MarketInstrumentUiModel,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onIntent: (TradeMarketsDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LoadingContent(
        modifier = modifier,
        enabled = isLoading,
    ) { loadingModifier ->
        Row(
            modifier = loadingModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconButton(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                visualSize = 40.dp,
                containerShape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                onClick = onBackClick,
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ShimmerSlotText(
                    isLoading = isLoading,
                    text = model.symbol.replace('_', '/'),
                    style = MaterialTheme.typography.titleMedium,
                    placeholderWidth = 120.dp,
                )
                ShimmerSlotText(
                    isLoading = isLoading,
                    text = model.marketTypeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    placeholderWidth = 100.dp,
                )
            }
            AppIconButton(
                imageVector = if (model.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                visualSize = 40.dp,
                containerShape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                iconSize = 24.dp,
                iconTint = if (model.isFavorite) {
                    AppColor.attention
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                backgroundColor = MaterialTheme.colorScheme.surface,
                onClick = { onIntent(TradeMarketsDetailIntent.OnToggleFavoriteClick) },
            )
        }
    }
}
