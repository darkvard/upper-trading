package com.upper.trading.presentation.features.trade.markets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.base.ContentStatus
import com.upper.trading.presentation.components.layout.UnavailableContent
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.features.trade.markets.components.MarketsContent

@Composable
internal fun MarketsRoute(
    modifier: Modifier = Modifier,
    viewModel: MarketsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MarketsScreen(state = state, modifier = modifier)
}

@Composable
internal fun MarketsScreen(state: MarketsState, modifier: Modifier = Modifier) {
    when (state.contentStatus) {
        ContentStatus.Unavailable -> UnavailableContent(R.string.main_markets, modifier)
        ContentStatus.Loading -> LoadingContent(modifier) { shimmer, loadingModifier ->
            MarketsContent(shimmer, loadingModifier)
        }
        ContentStatus.Ready -> MarketsContent(shimmer = null, modifier = modifier)
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketsLoading() {
    TradingPreview {
        MarketsScreen(state = MarketsState(contentStatus = ContentStatus.Loading))
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketsContent() {
    TradingPreview {
        MarketsScreen(state = MarketsState(contentStatus = ContentStatus.Ready))
    }
}
