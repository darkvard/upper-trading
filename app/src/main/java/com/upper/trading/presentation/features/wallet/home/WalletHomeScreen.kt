package com.upper.trading.presentation.features.wallet.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.components.layout.UnavailableContent
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.features.wallet.home.components.WalletHomeContent

@Composable
internal fun WalletHomeRoute(
    modifier: Modifier = Modifier,
    viewModel: WalletHomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WalletHomeScreen(state = state, modifier = modifier)
}

@Composable
internal fun WalletHomeScreen(state: WalletHomeState, modifier: Modifier = Modifier) {
    if (state.contentStatus == ContentStatus.Failed) {
        UnavailableContent(R.string.main_home, modifier)
    } else {
        val isLoading = state.contentStatus != ContentStatus.Ready
        LoadingContent(modifier, enabled = isLoading) { loadingModifier ->
            WalletHomeContent(isLoading = isLoading, modifier = loadingModifier)
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewWalletHomeLoading() {
    TradingPreview {
        WalletHomeScreen(state = WalletHomeState(contentStatus = ContentStatus.InitialLoading))
    }
}

@ThemePreviews
@Composable
private fun PreviewWalletHomeContent() {
    TradingPreview {
        WalletHomeScreen(state = WalletHomeState(contentStatus = ContentStatus.Ready))
    }
}
