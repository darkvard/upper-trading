package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.local.datasource.FavoriteLocalDataSource
import com.upper.trading.data.local.datasource.TradingSymbolLocalDataSource
import com.upper.trading.data.remote.datasource.TradingSymbolRemoteDataSource
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradeTradingSymbolRule
import com.upper.trading.domain.repository.TradingSymbolRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class TradingSymbolRepositoryImpl @Inject constructor(
    private val symbolRemote: TradingSymbolRemoteDataSource,
    private val symbolLocal: TradingSymbolLocalDataSource,
    private val favoriteLocal: FavoriteLocalDataSource,
) : TradingSymbolRepository {

    override suspend fun listTradingSymbolRules(): Result<List<TradeTradingSymbolRule>> =
        tradingResult {
            symbolRemote.listTradingSymbolRules().map { it.toDomain() }
        }

    override suspend fun listMarketTickers(
        category: TradeTickerCategory,
        search: String?,
    ): Result<List<TradeTickerItem>> = tradingResult {
        val cachedTickers = symbolLocal.getFreshTickers(category, search)
        val tickers = cachedTickers ?: symbolRemote.listMarketTickers(category, search)
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.symbol })
        if (category == TradeTickerCategory.FAVORITES && tickers.isEmpty()) {
            val query = search.orEmpty().trim()
            return@tradingResult observeWatchlist().first().filter { ticker ->
                query.isEmpty() || ticker.symbol.contains(query, ignoreCase = true) ||
                        ticker.baseAsset.contains(query, ignoreCase = true) ||
                        ticker.baseName.contains(query, ignoreCase = true)
            }
        }
        if (cachedTickers == null) {
            symbolLocal.saveTickers(
                category = category,
                tickers = tickers,
                isCompleteSnapshot = search.isNullOrBlank() && category != TradeTickerCategory.FAVORITES,
            )
            favoriteLocal.updateFromServer(
                tickers = tickers,
                replaceOwnerFavorites = category == TradeTickerCategory.FAVORITES && search.isNullOrBlank(),
            )
        }
        val favoriteStates = favoriteLocal.getFavorites()
        tickers.map { ticker ->
            ticker.copy(isFavorite = favoriteStates[ticker.id] ?: ticker.isFavorite).toDomain()
        }
    }

    override fun observeFavoriteStates(): Flow<Map<String, Boolean>> =
        favoriteLocal.observeFavorites()

    override suspend fun getFavorites(): Map<String, Boolean> =
        favoriteLocal.getFavorites()

    override suspend fun getFavoriteState(symbolId: String): Boolean? =
        favoriteLocal.getFavorites()[symbolId]

    override suspend fun setFavorite(
        symbolId: String,
        symbol: String,
        isFavorite: Boolean,
    ): Result<Unit> = tradingResult {
        if (isFavorite) {
            symbolRemote.addWatchlistSymbol(WatchlistSymbolParamsDto(symbol))
        } else {
            symbolRemote.removeWatchlistSymbol(symbol)
        }
        if (symbolId.isNotBlank()) favoriteLocal.setFavorite(symbolId, isFavorite)
    }

    override suspend fun saveTicker(ticker: TradeTickerItem) {
        val tickerDto = ticker.toDto()
        symbolLocal.saveTickers(
            category = TradeTickerCategory.FAVORITES,
            tickers = listOf(tickerDto),
            isCompleteSnapshot = false,
        )
        favoriteLocal.updateFromServer(listOf(tickerDto), replaceOwnerFavorites = false)
    }

    override fun observeWatchlist(): Flow<List<TradeTickerItem>> = combine(
        symbolLocal.observeSymbols(),
        favoriteLocal.observeFavorites(),
    ) { tickers, favoriteStates ->
        tickers.map { ticker ->
            ticker.copy(isFavorite = favoriteStates[ticker.id] ?: false).toDomain()
        }.filter(TradeTickerItem::isFavorite)
    }

    override suspend fun refreshWatchlist(): Result<List<TradeTickerItem>> =
        listMarketTickers(TradeTickerCategory.FAVORITES)
}

private fun TradeTickerItem.toDto() = TradingSymbolTickerDto(
    id = id,
    symbol = symbol,
    baseAsset = baseAsset,
    baseName = baseName,
    quoteAsset = quoteAsset,
    lastPrice = lastPrice,
    localFiatDisplay = localFiatDisplay,
    change24HPercent = change24HPercent,
    high24H = high24H,
    low24H = low24H,
    volume24HQuote = volume24HQuote,
    isHot = isHot,
    isFavorite = isFavorite,
    assetCategory = assetCategory.name,
)
