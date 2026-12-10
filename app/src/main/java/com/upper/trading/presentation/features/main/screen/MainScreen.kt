package com.upper.trading.presentation.features.main.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.findActivity
import com.upper.trading.presentation.base.ContentStatus
import com.upper.trading.presentation.components.layout.UnavailableContent
import com.upper.trading.presentation.features.analytics.home.AnalyticsHomeRoute
import com.upper.trading.presentation.features.main.screen.components.drawer.MainDrawerContent
import com.upper.trading.presentation.features.main.screen.components.drawer.RevealNavigationDrawer
import com.upper.trading.presentation.features.main.screen.components.drawer.rememberDrawerMotion
import com.upper.trading.presentation.features.main.screen.components.bottombar.MainBottomBar
import com.upper.trading.presentation.features.main.screen.components.bottombar.TradeActionOverhang
import com.upper.trading.presentation.features.main.screen.components.MainHeader
import com.upper.trading.presentation.features.trade.markets.TradeMarketsRoute
import com.upper.trading.presentation.features.trade.markets.TradeMarketsScreen
import com.upper.trading.presentation.features.trade.markets.TradeMarketsState
import com.upper.trading.presentation.features.trade.markets.components.TradeMarketsContent
import com.upper.trading.presentation.features.trade.markets.components.TradeMarketsLoadingContent
import com.upper.trading.presentation.features.trade.markets.components.previewMarketTickers
import com.upper.trading.presentation.features.trade.services.TradeServicesRoute
import com.upper.trading.presentation.features.trade.services.TradeServicesScreen
import com.upper.trading.presentation.features.trade.services.TradeServicesState
import com.upper.trading.presentation.features.wallet.home.WalletHomeRoute
import com.upper.trading.presentation.features.wallet.home.WalletHomeScreen
import com.upper.trading.presentation.features.wallet.home.WalletHomeState
import com.upper.trading.presentation.theme.LocalIsDarkTheme

@Composable
internal fun MainRoute(viewModel: MainViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val motion = rememberDrawerMotion(state.isDrawerOpen)
    val menuFocus = remember { FocusRequester() }
    val drawerFocus = remember { FocusRequester() }
    val screenStates = rememberSaveableStateHolder()
    var isServicesTooltipVisible by remember { mutableStateOf(false) }

    MainSystemBars(drawerVisible = motion.blocksForeground)
    BackHandler(enabled = motion.blocksForeground) { viewModel.onIntent(MainIntent.BackClick) }

    RevealNavigationDrawer(
        motion = motion,
        menuFocus = menuFocus,
        drawerFocus = drawerFocus,
        onClose = { viewModel.onIntent(MainIntent.ForegroundClick) },
        modifier = Modifier
            .fillMaxSize()
            .drawWithContent {
                drawContent()
                if (isServicesTooltipVisible) drawRect(Color.Black.copy(alpha = 0.24f))
            },
        drawer = { MainDrawerContent(drawerFocus, preview = false) }
    ) {
        MainScreen(
            state = state,
            onIntent = viewModel::onIntent,
            menuFocus = menuFocus
        ) { padding ->
            val modifier = Modifier.padding(padding)
            when (state.selectedModule) {
                MainModule.Trade -> screenStates.SaveableStateProvider("Trade:${state.selectedTradeTab.name}") {
                    when (state.selectedTradeTab) {
                        TradeTab.Markets -> {
                            TradeMarketsRoute(modifier.consumeWindowInsets(padding))
                        }
                        TradeTab.Services -> {
                            TradeServicesRoute(
                                modifier = modifier.consumeWindowInsets(padding),
                                onTooltipVisibilityChanged = { isServicesTooltipVisible = it },
                            )
                        }
                    }
                }

                MainModule.Wallet -> screenStates.SaveableStateProvider("Wallet:${state.selectedWalletTab.name}") {
                    when (val tab = state.selectedWalletTab) {
                        WalletTab.Home -> WalletHomeRoute(modifier)
                        else -> UnavailableContent(tab.label, modifier)
                    }
                }

                MainModule.Analytics -> screenStates.SaveableStateProvider("Analytics:${state.selectedAnalyticsTab.name}") {
                    when (val tab = state.selectedAnalyticsTab) {
                        AnalyticsTab.Home -> AnalyticsHomeRoute(modifier)
                        else -> UnavailableContent(tab.label, modifier)
                    }
                }
            }
        }
    }
}

@Composable
internal fun MainScreen(
    state: MainState,
    onIntent: (MainIntent) -> Unit,
    menuFocus: FocusRequester = FocusRequester.Default,
    preview: Boolean = false,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
        topBar = {
            MainHeader(
                module = state.selectedModule,
                onModuleSelected = { onIntent(MainIntent.ModuleTabClick(it)) },
                onOpenDrawer = { onIntent(MainIntent.MenuClick) },
                onNotificationClick = null,
                menuFocus = menuFocus,
                preview = preview
            )
        },
        bottomBar = {
            MainBottomBar(state = state, onIntent = onIntent)
        },
    ) { padding ->
        if (state.selectedModule == MainModule.Trade) {
            // Let content extend to the solid bar behind the raised action.
            val layoutDirection = LocalLayoutDirection.current
            content(
                PaddingValues(
                    start = padding.calculateStartPadding(layoutDirection),
                    top = padding.calculateTopPadding(),
                    end = padding.calculateEndPadding(layoutDirection),
                    bottom = (padding.calculateBottomPadding() - TradeActionOverhang).coerceAtLeast(
                        0.dp
                    ),
                )
            )
        } else {
            content(padding)
        }
    }
}

/** Uses the shell's own backgrounds behind the transparent Android system bars. */
@Composable
private fun MainSystemBars(drawerVisible: Boolean) {
    val view = LocalView.current
    val window = LocalContext.current.findActivity()?.window
    val darkTheme by rememberUpdatedState(LocalIsDarkTheme.current)
    if (view.isInEditMode || window == null) return

    DisposableEffect(window, view) {
        val navigationContrastEnforced = window.isNavigationBarContrastEnforced
        window.isNavigationBarContrastEnforced = false
        onDispose {
            window.isNavigationBarContrastEnforced = navigationContrastEnforced
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    SideEffect {
        val controller = WindowCompat.getInsetsController(window, view)
        val useDarkIcons = !darkTheme && !drawerVisible
        controller.isAppearanceLightStatusBars = useDarkIcons
        controller.isAppearanceLightNavigationBars = useDarkIcons
    }
}

@ThemePreviews
@Composable
private fun PreviewMainScreen() {
    PreviewMainWallet(drawerOpen = false)
}

@ThemePreviews
@Composable
private fun PreviewMainWalletLoadingDrawer() {
    PreviewMainWallet(drawerOpen = true)
}

@Composable
private fun PreviewMainWallet(drawerOpen: Boolean) {
    TradingPreview {
        val menuFocus = remember { FocusRequester() }
        val drawerFocus = remember { FocusRequester() }
        RevealNavigationDrawer(
            motion = rememberDrawerMotion(open = drawerOpen),
            menuFocus = menuFocus,
            drawerFocus = drawerFocus,
            onClose = {},
            modifier = Modifier.fillMaxSize(),
            drawer = { MainDrawerContent(drawerFocus, preview = true) }
        ) {
            MainScreen(
                state = MainState(selectedModule = MainModule.Wallet, isDrawerOpen = drawerOpen),
                onIntent = {},
                menuFocus = menuFocus,
                preview = true
            ) { padding ->

            }
        }
    }
}
