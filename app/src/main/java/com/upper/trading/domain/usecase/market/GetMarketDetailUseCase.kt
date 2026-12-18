package com.upper.trading.domain.usecase.market

import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeMarketDetail
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.repository.MarketRepository
import com.upper.trading.domain.repository.TradingSymbolRepository
import javax.inject.Inject

class GetMarketDetailUseCase @Inject constructor(
    private val marketRepository: MarketRepository,
    private val tradingSymbolRepository: TradingSymbolRepository,
) {
    suspend operator fun invoke(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int = 100,
        depth: Int = 20,
        tradesLimit: Int = 30,
    ): Result<TradeMarketDetail> {
        val favorites = tradingSymbolRepository.getFavorites()

        return marketRepository.getMarketDetail(
            symbol = symbol,
            interval = interval,
            limit = limit,
            depth = depth,
            tradesLimit = tradesLimit,
        ).mapCatching { detail ->
            tradingSymbolRepository.saveTicker(detail.toTickerItem())
            detail.copy(
                isFavorite = favorites[detail.id] ?: detail.isFavorite,
            )
        }
    }
}

private fun TradeMarketDetail.toTickerItem() = TradeTickerItem(
    id = id,
    symbol = symbol,
    baseAsset = baseAsset,
    baseName = baseName,
    quoteAsset = quoteAsset,
    lastPrice = lastPrice,
    change24HPercent = change24HPercent.removeSuffix("%").toDoubleOrNull() ?: 0.0,
    high24H = high24H,
    low24H = low24H,
    volume24HQuote = dailyQuoteVolume,
    isFavorite = isFavorite,
    assetCategory = assetCategory,
)
