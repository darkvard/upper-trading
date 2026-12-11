package com.upper.trading.presentation.features.wallet.home

import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

internal data class WalletHomeState(
    val contentStatus: ContentStatus = ContentStatus.InitialLoading,
    val selectedSection: Section = Section.Review,
    val balanceDisplay: String? = null,
    val dateDisplay: String? = null,
    val chartPoints: List<ChartPoint> = emptyList(),
    val isChartExpanded: Boolean = false,
    val assetCards: List<AssetCard> = emptyList(),
    val blockchainAllocations: List<BlockchainAllocation> = emptyList(),
    val strategySearchQuery: String = "",
    val isStrategyFilterOpen: Boolean = false,
    val strategies: List<Strategy> = emptyList()
) : UiState {
    enum class Section { Review, Cryptocurrency, Nft }

    data class ChartPoint(val timeMillis: Long, val value: Double)

    data class AssetCard(
        val section: Section,
        val balanceDisplay: String,
        val portfolioShareDisplay: String
    )

    data class BlockchainAllocation(val name: String, val fraction: Float)

    data class Strategy(val id: String, val title: String, val description: String)
}

internal sealed interface WalletHomeIntent : UiIntent {
    data class SectionTabClick(val section: WalletHomeState.Section) : WalletHomeIntent
    data object ChartExpandClick : WalletHomeIntent
    data object ChartCollapseClick : WalletHomeIntent
    data object BuyClick : WalletHomeIntent
    data object BlockchainViewAllClick : WalletHomeIntent
    data class StrategySearchQueryChanged(val value: String) : WalletHomeIntent
    data object StrategyFilterClick : WalletHomeIntent
    data object StrategyFilterDismiss : WalletHomeIntent
    data class StrategyClick(val id: String) : WalletHomeIntent
    data object StrategiesViewAllClick : WalletHomeIntent
}

internal sealed interface WalletHomeEffect : UiEffect {
    data object OpenBuy : WalletHomeEffect
    data object OpenBlockchains : WalletHomeEffect
    data class OpenStrategy(val id: String) : WalletHomeEffect
    data object OpenStrategies : WalletHomeEffect
}
