package com.upper.trading.presentation.features.trade.terminal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview

/** Minimal terminal entry point for Phase 1 navigation; order execution remains out of scope. */
@Composable
internal fun TradingTerminalScreen(
    symbol: String,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back))
            }
        },
    ) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Text(stringResource(R.string.market_terminal_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = stringResource(R.string.market_terminal_instrument, symbol),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                stringResource(R.string.market_terminal_phase_one_notice),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewTradingTerminalScreen() {
    TradingPreview {
        TradingTerminalScreen("BTC/USDT", {})
    }
}
