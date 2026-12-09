package com.upper.trading.presentation.features.analytics.home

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
    when (state.contentStatus) {
        ContentStatus.Failed -> UnavailableContent(R.string.main_home, modifier)
        ContentStatus.InitialLoading, ContentStatus.Updating -> LoadingContent(modifier) { shimmer, loadingModifier ->
            AnalyticsHomeContent(shimmer = shimmer, modifier = loadingModifier)
        }
        ContentStatus.Ready -> AnalyticsHomeContent(shimmer = null, modifier = modifier)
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
