package com.upper.trading.presentation.features.trade.home.markets.components.bottomsheet

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeIntent
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.darkMainHeaderColors
import com.upper.trading.presentation.theme.lightMainHeaderColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeMarketFilterBottomSheet(
    filter: TradeMarketsHomeState.Filter,
    sort: TradeMarketsHomeState.Sort,
    onIntent: (TradeMarketsHomeIntent) -> Unit,
    sheetState: SheetState? = null,
) {
    val resolvedSheetState = sheetState ?: rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = { onIntent(TradeMarketsHomeIntent.FilterDismiss) },
        sheetState = resolvedSheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                Modifier.padding(vertical = 12.dp).size(width = 32.dp, height = 4.dp)
                    .background(Color.LightGray.copy(alpha = 0.5f), CircleShape)
            )
        },
    ) {
        MarketFilterContent(
            filter = filter,
            sort = sort,
            onIntent = onIntent,
            onDone = {
                scope.launch {
                    resolvedSheetState.hide()
                    onIntent(TradeMarketsHomeIntent.FilterDismiss)
                }
            },
            modifier = Modifier.navigationBarsPadding(),
        )
    }
}

@Composable
private fun MarketFilterContent(
    filter: TradeMarketsHomeState.Filter,
    sort: TradeMarketsHomeState.Sort,
    onIntent: (TradeMarketsHomeIntent) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.market_filter_sort),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            TextButton(
                enabled = filter != TradeMarketsHomeState.Filter.All || sort != TradeMarketsHomeState.Sort.Default,
                onClick = { onIntent(TradeMarketsHomeIntent.FilterReset) },
            ) {
                Text(stringResource(R.string.market_filter_reset), style = MaterialTheme.typography.labelMedium)
            }
        }

        Column(
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(R.string.market_movement),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                MarketMovementChoices(filter) { onIntent(TradeMarketsHomeIntent.FilterSelected(it)) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.market_sort_by),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(Modifier.selectableGroup()) {
                    TradeMarketsHomeState.Sort.entries.forEach { option ->
                        MarketSortOption(option.label, selected = option == sort) {
                            onIntent(TradeMarketsHomeIntent.SortSelected(option))
                        }
                    }
                }
            }
        }

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(stringResource(R.string.market_filter_done), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun MarketMovementChoices(
    selected: TradeMarketsHomeState.Filter,
    onSelect: (TradeMarketsHomeState.Filter) -> Unit,
) {
    val colors = if (LocalIsDarkTheme.current) darkMainHeaderColors else lightMainHeaderColors
    FlowRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TradeMarketsHomeState.Filter.entries.forEach { option ->
            val isSelected = option == selected
            val background by animateColorAsState(
                if (isSelected) colors.selectedContainer else colors.controlContainer,
                tween(180),
                label = "market_filter_chip_background",
            )
            val foreground by animateColorAsState(
                if (isSelected) colors.selectedText else MaterialTheme.colorScheme.onSurface,
                tween(180),
                label = "market_filter_chip_text",
            )
            Box(
                modifier = Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp))
                    .selectable(
                        selected = isSelected,
                        interactionSource = null,
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.heightIn(min = 36.dp)
                        .background(background, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(option.label),
                        style = MaterialTheme.typography.labelSmall,
                        color = foreground,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketSortOption(label: Int, selected: Boolean, onClick: () -> Unit) {
    val colors = if (LocalIsDarkTheme.current) darkMainHeaderColors else lightMainHeaderColors
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .background(if (selected) colors.selectedContainer else Color.Transparent)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(label),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.selectedText else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(20.dp)) {
            if (selected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colors.selectedText,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@ThemePreviews
@Composable
private fun PreviewTradeMarketFilterBottomSheet() {
    TradingPreview(modifier = Modifier.fillMaxSize()) {
        val previewSheetState = rememberBottomSheetState(
            initialValue = SheetValue.Expanded,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
        TradeMarketFilterBottomSheet(
            filter = TradeMarketsHomeState.Filter.All,
            sort = TradeMarketsHomeState.Sort.Default,
            onIntent = {},
            sheetState = previewSheetState,
        )
    }
}
