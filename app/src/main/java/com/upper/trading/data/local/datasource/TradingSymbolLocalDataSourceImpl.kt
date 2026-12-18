package com.upper.trading.data.local.datasource

import com.upper.trading.data.local.db.dao.TradingSymbolDao
import com.upper.trading.data.local.db.entity.SymbolEntity
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.domain.model.TradeTickerCategory
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class TradingSymbolLocalDataSourceImpl @Inject constructor(
    private val dao: TradingSymbolDao,
) : TradingSymbolLocalDataSource {

    override fun observeSymbols(
        assetCategory: String?,
    ): Flow<List<TradingSymbolTickerDto>> = dao.observeAll(assetCategory)
        .map { symbols -> symbols.map(SymbolEntity::toDto) }

    override suspend fun getFreshTickers(
        category: TradeTickerCategory,
        search: String?,
    ): List<TradingSymbolTickerDto>? {
        if (category == TradeTickerCategory.FAVORITES || !search.isNullOrBlank()) return null
        val rows = dao.list(category.takeUnless { it == TradeTickerCategory.ALL }?.name)
        if (rows.isEmpty()) return null

        val timestamps = rows.map(SymbolEntity::cachedAtMillis).distinct()
        // All rows must be cached at the same time to represent one consistent snapshot.
        if (timestamps.size != 1) return null
        val age = (System.currentTimeMillis() - timestamps.single()).coerceAtLeast(0L)
        if (age >= MARKET_TICKER_TTL_MILLIS) return null

        return rows.map(SymbolEntity::toDto)
    }

    override suspend fun saveTickers(
        category: TradeTickerCategory,
        tickers: List<TradingSymbolTickerDto>,
        isCompleteSnapshot: Boolean,
    ) {
        val cachedAtMillis = System.currentTimeMillis()
        val previousSymbols = if (
            category == TradeTickerCategory.FAVORITES && !isCompleteSnapshot
        ) {
            dao.list(assetCategory = null).associateBy(SymbolEntity::id)
        } else {
            emptyMap()
        }
        val symbols = tickers.mapNotNull { ticker ->
            ticker.id.takeIf(String::isNotBlank)?.let {
                ticker.toEntity(
                    cachedAtMillis = if (
                        category == TradeTickerCategory.FAVORITES && !isCompleteSnapshot
                    ) {
                        previousSymbols[ticker.id]?.cachedAtMillis ?: cachedAtMillis
                    } else {
                        cachedAtMillis
                    },
                )
            }
        }
        if (!isCompleteSnapshot) {
            dao.upsertAll(symbols)
        } else {
            when (category) {
                TradeTickerCategory.ALL -> dao.replaceAll(symbols)
                TradeTickerCategory.CRYPTO,
                TradeTickerCategory.STOCKS,
                TradeTickerCategory.FOREX,
                TradeTickerCategory.INDICES,
                TradeTickerCategory.COMMODITIES,
                -> dao.replaceAssetCategory(category.name, symbols)

                TradeTickerCategory.FAVORITES -> dao.upsertAll(symbols)
            }
        }
    }
}

private const val MARKET_TICKER_TTL_MILLIS = 2 * 60 * 1000L

private fun TradingSymbolTickerDto.toEntity(cachedAtMillis: Long) = SymbolEntity(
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
    assetCategory = assetCategory,
    cachedAtMillis = cachedAtMillis,
)

private fun SymbolEntity.toDto() = TradingSymbolTickerDto(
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
    assetCategory = assetCategory,
)
