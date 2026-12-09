package com.upper.trading.presentation.features.main.screen.components.bottombar

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.features.main.screen.AnalyticsTab
import com.upper.trading.presentation.features.main.screen.MainIntent
import com.upper.trading.presentation.features.main.screen.MainState
import com.upper.trading.presentation.features.main.screen.TradeTab
import com.upper.trading.presentation.features.main.screen.WalletTab
import com.upper.trading.presentation.features.main.screen.MainModule

private data class MainBottomItem<T>(
    val tab: T,
    @param:DrawableRes @get:DrawableRes val icon: Int,
    @param:DrawableRes @get:DrawableRes val selectedIcon: Int = icon
)

private val tradeItems = listOf(
    MainBottomItem(TradeTab.Markets, R.drawable.ic_markets_outline, R.drawable.ic_markets_fill),
    MainBottomItem(TradeTab.Services, R.drawable.ic_services_outline, R.drawable.ic_services_fill)
)

private val walletItems = listOf(
    MainBottomItem(WalletTab.Home, R.drawable.ic_wallet_outline, R.drawable.ic_wallet_fill),
    MainBottomItem(WalletTab.Confirmation, R.drawable.ic_confirmation_outline, R.drawable.ic_confirmation_fill),
    MainBottomItem(WalletTab.Exchange, R.drawable.ic_exchange),
    MainBottomItem(WalletTab.Story, R.drawable.ic_story_outline, R.drawable.ic_story_fill)
)

private val analyticsItems = listOf(
    MainBottomItem(AnalyticsTab.Home, R.drawable.ic_home_outline, R.drawable.ic_home_fill),
    MainBottomItem(AnalyticsTab.Calendar, R.drawable.ic_calendar_outline, R.drawable.ic_calendar_fill),
    MainBottomItem(AnalyticsTab.Tools, R.drawable.ic_tool_outline, R.drawable.ic_tool_fill),
    MainBottomItem(AnalyticsTab.Learning, R.drawable.ic_learning_outline, R.drawable.ic_learning_fill)
)

internal val TradeActionOverhang = 24.dp

private val itemShape = RoundedCornerShape(4.dp)

@Composable
internal fun MainBottomBar(state: MainState, onIntent: (MainIntent) -> Unit) {
    when (state.selectedModule) {
        MainModule.Trade -> BottomTabs(
            items = tradeItems,
            selectedTab = state.selectedTradeTab,
            tabLabel = TradeTab::label,
            hasTradeAction = true,
            onTabClick = { onIntent(MainIntent.TradeBottomTabClick(it)) }
        )

        MainModule.Wallet -> BottomTabs(
            items = walletItems,
            selectedTab = state.selectedWalletTab,
            tabLabel = WalletTab::label,
            onTabClick = { onIntent(MainIntent.WalletBottomTabClick(it)) }
        )

        MainModule.Analytics -> BottomTabs(
            items = analyticsItems,
            selectedTab = state.selectedAnalyticsTab,
            tabLabel = AnalyticsTab::label,
            onTabClick = { onIntent(MainIntent.AnalyticsBottomTabClick(it)) }
        )
    }
}

@Composable
private fun <T> BottomTabs(
    items: List<MainBottomItem<T>>,
    selectedTab: T,
    tabLabel: (T) -> Int,
    hasTradeAction: Boolean = false,
    onTabClick: (T) -> Unit
) {
    Box(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(top = if (hasTradeAction) TradeActionOverhang else 0.dp)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .windowInsetsPadding(
                    WindowInsets.systemBars.union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                )
                .selectableGroup()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                if (hasTradeAction && index == 1) {
                    Spacer(Modifier.width(60.dp))
                }
                BottomBarItem(
                    item = item,
                    label = tabLabel(item.tab),
                    selected = selectedTab == item.tab,
                    onClick = { onTabClick(item.tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (hasTradeAction) {
            val actionLabel = stringResource(R.string.main_trade)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(width = 56.dp, height = 48.dp)
                    .background(MaterialTheme.colorScheme.primary, itemShape)
                    .semantics {
                        contentDescription = actionLabel
                        role = Role.Button
                        disabled()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_trade_fill),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    item: MainBottomItem<*>,
    @StringRes label: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 48.dp)
                .height(28.dp)
                .background(if (selected) colors.primary else Color.Transparent, itemShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(if (selected) item.selectedIcon else item.icon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (selected) colors.onPrimary else colors.onSurface
            )
        }
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeBottomBar() {
    TradingPreview {
        MainBottomBar(state = MainState(selectedModule = MainModule.Trade), onIntent = {})
    }
}

@ThemePreviews
@Composable
private fun PreviewWalletBottomBar() {
    TradingPreview {
        MainBottomBar(state = MainState(selectedModule = MainModule.Wallet), onIntent = {})
    }
}

@ThemePreviews
@Composable
private fun PreviewAnalyticsBottomBar() {
    TradingPreview {
        MainBottomBar(state = MainState(selectedModule = MainModule.Analytics), onIntent = {})
    }
}
