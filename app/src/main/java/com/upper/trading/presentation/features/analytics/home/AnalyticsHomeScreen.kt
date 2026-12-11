package com.upper.trading.presentation.features.analytics.home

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
import com.upper.trading.presentation.features.analytics.home.components.AnalyticsHomeContent

@Composable
internal fun AnalyticsHomeRoute(
    modifier: Modifier = Modifier,
    viewModel: AnalyticsHomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AnalyticsHomeScreen(state = state, modifier = modifier)
}

@Composable
internal fun AnalyticsHomeScreen(state: AnalyticsHomeState, modifier: Modifier = Modifier) {
    if (state.contentStatus == ContentStatus.Failed) {
        UnavailableContent(R.string.main_home, modifier)
    } else {
        val isLoading = state.contentStatus != ContentStatus.Ready
        LoadingContent(modifier, enabled = isLoading) { loadingModifier ->
            AnalyticsHomeContent(isLoading = isLoading, modifier = loadingModifier)
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewAnalyticsHomeLoading() {
    TradingPreview {
        AnalyticsHomeScreen(state = AnalyticsHomeState(contentStatus = ContentStatus.InitialLoading))
    }
}

@ThemePreviews
@Composable
private fun PreviewAnalyticsHomeContent() {
    TradingPreview {
        AnalyticsHomeScreen(state = AnalyticsHomeState(contentStatus = ContentStatus.Ready))
    }
}
