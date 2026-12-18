package com.upper.trading.core.network.mock

import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.data.remote.dto.market.TradingSymbolCandleDto
import com.upper.trading.data.remote.dto.market.TradingSymbolDetailDto
import com.upper.trading.data.remote.dto.market.MarketTradeDto
import com.upper.trading.data.remote.dto.market.MarketStatsDto
import com.upper.trading.data.remote.dto.market.MarketCoverageDto
import com.upper.trading.data.remote.dto.market.OrderBookSnapshotDto
import com.upper.trading.data.remote.dto.market.OrderBookLevelDto
import com.upper.trading.data.remote.dto.market.TradingSideDto
import com.upper.trading.data.remote.dto.market.ActivityHighlightDto
import com.upper.trading.data.remote.dto.market.MarketBreadthDto
import com.upper.trading.data.remote.dto.market.ServicesOverviewDto
import com.upper.trading.data.remote.dto.market.TickerCategoryDto
import com.upper.trading.domain.model.TradeTickerAssetCategory
import com.upper.trading.domain.model.TradeTickerCategory
import kotlinx.serialization.json.Json
import java.util.Locale
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt

internal object MockMarketData {
    const val DATASET_VERSION = "market-detail-v4-generated-v2"
    private val mockMarketNow = Instant.parse("2026-12-14T16:15:00Z")
    const val INSTRUMENT_NOT_FOUND_JSON = """{"code":"INSTRUMENT_NOT_FOUND","message":"Instrument not found"}"""

    private val symbolIds = mapOf(
        "CRYPTO:BTC_USDT" to "symbol-crypto-btc-usdt",
        "CRYPTO:ETH_USDT" to "symbol-crypto-eth-usdt",
        "CRYPTO:MATIC_USDT" to "symbol-crypto-matic-usdt",
        "CRYPTO:XMY_USDT" to "symbol-crypto-xmy-usdt",
        "CRYPTO:XRP_USDT" to "symbol-crypto-xrp-usdt",
        "CRYPTO:BCH_USDT" to "symbol-crypto-bch-usdt",
        "CRYPTO:DOGE_USDT" to "symbol-crypto-doge-usdt",
        "CRYPTO:LTC_USDT" to "symbol-crypto-ltc-usdt",
        "CRYPTO:SOL_USDT" to "symbol-crypto-sol-usdt",
        "CRYPTO:ADA_USDT" to "symbol-crypto-ada-usdt",
        "CRYPTO:AVAX_USDT" to "symbol-crypto-avax-usdt",
        "CRYPTO:DOT_USDT" to "symbol-crypto-dot-usdt",
        "CRYPTO:LINK_USDT" to "symbol-crypto-link-usdt",
        "CRYPTO:UNI_USDT" to "symbol-crypto-uni-usdt",
        "CRYPTO:ATOM_USDT" to "symbol-crypto-atom-usdt",
        "CRYPTO:NEAR_USDT" to "symbol-crypto-near-usdt",
        "CRYPTO:XLM_USDT" to "symbol-crypto-xlm-usdt",
        "CRYPTO:TRX_USDT" to "symbol-crypto-trx-usdt",
        "CRYPTO:BNB_USDT" to "symbol-crypto-bnb-usdt",
        "CRYPTO:ICP_USDT" to "symbol-crypto-icp-usdt",
        "CRYPTO:HBAR_USDT" to "symbol-crypto-hbar-usdt",
        "CRYPTO:FIL_USDT" to "symbol-crypto-fil-usdt",
        "CRYPTO:ALGO_USDT" to "symbol-crypto-algo-usdt",
        "CRYPTO:AAVE_USDT" to "symbol-crypto-aave-usdt",
        "STOCKS:AAPL" to "symbol-stock-aapl",
        "STOCKS:MSFT" to "symbol-stock-msft",
        "STOCKS:NVDA" to "symbol-stock-nvda",
        "STOCKS:AMZN" to "symbol-stock-amzn",
        "STOCKS:TSLA" to "symbol-stock-tsla",
        "STOCKS:GOOGL" to "symbol-stock-googl",
        "FOREX:EUR_USD" to "symbol-forex-eur-usd",
        "FOREX:GBP_USD" to "symbol-forex-gbp-usd",
        "FOREX:USD_JPY" to "symbol-forex-usd-jpy",
        "FOREX:AUD_USD" to "symbol-forex-aud-usd",
        "FOREX:USD_CHF" to "symbol-forex-usd-chf",
        "FOREX:USD_CAD" to "symbol-forex-usd-cad",
        "INDICES:SPX" to "symbol-index-spx",
        "INDICES:NDX" to "symbol-index-ndx",
        "INDICES:DJI" to "symbol-index-dji",
        "INDICES:DAX" to "symbol-index-dax",
        "INDICES:FTSE" to "symbol-index-ftse",
        "INDICES:N225" to "symbol-index-n225",
        "COMMODITIES:XAU_USD" to "symbol-commodity-xau-usd",
        "COMMODITIES:XAG_USD" to "symbol-commodity-xag-usd",
        "COMMODITIES:WTI" to "symbol-commodity-wti",
        "COMMODITIES:BRENT" to "symbol-commodity-brent",
        "COMMODITIES:NG" to "symbol-commodity-ng",
        "COMMODITIES:XCU_USD" to "symbol-commodity-xcu-usd",
    )

    val LIST_TRADING_SYMBOL_RULES = """
        [
          {
            "symbol": "BTC_USDT",
            "base_asset": "BTC",
            "quote_asset": "USDT",
            "status": "TRADING",
            "min_order_qty": "0.00001",
            "max_order_qty": "100.00000",
            "min_notional_quote": "5.00",
            "price_tick_size": "0.1",
            "qty_step_size": "0.00001",
            "maker_fee_rate": "0.001",
            "taker_fee_rate": "0.001"
          },
          {
            "symbol": "ETH_USDT",
            "base_asset": "ETH",
            "quote_asset": "USDT",
            "status": "TRADING",
            "min_order_qty": "0.00001",
            "max_order_qty": "100.00000",
            "min_notional_quote": "5.00",
            "price_tick_size": "0.01",
            "qty_step_size": "0.00001",
            "maker_fee_rate": "0.001",
            "taker_fee_rate": "0.001"
          }
        ]
    """.trimIndent()

    private val tickerJson = Json { encodeDefaults = true }
    private data class MockInstrumentProfile(
        val circulatingSupply: String? = null,
        val totalSupply: String? = null,
        val maximumSupply: String? = null,
        val sharesOutstanding: String? = null,
        val volumeSupported: Boolean = false,
        val orderBookSupported: Boolean = false,
        val recentTradesSupported: Boolean = false,
        val canTrade: Boolean = false,
    ) {
        val marketStatsSupported: Boolean
            get() = circulatingSupply != null || sharesOutstanding != null
    }

    private val cryptoSupplyBySymbol = mapOf(
        "BTC_USDT" to ("19800000" to "21000000"),
        "ETH_USDT" to ("120200000" to null),
        "MATIC_USDT" to ("10000000000" to "10000000000"),
        "XMY_USDT" to ("1200000000" to "2000000000"),
        "XRP_USDT" to ("56000000000" to "100000000000"),
        "BCH_USDT" to ("19800000" to "21000000"),
        "DOGE_USDT" to ("147000000000" to null),
        "LTC_USDT" to ("75500000" to "84000000"),
        "SOL_USDT" to ("470000000" to "550000000"),
        "ADA_USDT" to ("35000000000" to "45000000000"),
        "AVAX_USDT" to ("395000000" to "715000000"),
        "DOT_USDT" to ("1500000000" to null),
        "LINK_USDT" to ("587000000" to "1000000000"),
        "UNI_USDT" to ("600000000" to "1000000000"),
        "ATOM_USDT" to ("390000000" to null),
        "NEAR_USDT" to ("1100000000" to "1200000000"),
        "XLM_USDT" to ("30000000000" to "50000000000"),
        "TRX_USDT" to ("87000000000" to "100000000000"),
        "BNB_USDT" to ("145000000" to "200000000"),
        "ICP_USDT" to ("470000000" to "469000000"),
        "HBAR_USDT" to ("37000000000" to "50000000000"),
        "FIL_USDT" to ("600000000" to "2000000000"),
        "ALGO_USDT" to ("8300000000" to "10000000000"),
        "AAVE_USDT" to ("15000000" to "16000000"),
    )
    private val sharesOutstandingBySymbol = mapOf(
        "AAPL" to "15000000000",
        "MSFT" to "7400000000",
        "NVDA" to "2450000000",
        "AMZN" to "10600000000",
        "TSLA" to "3200000000",
        "GOOGL" to "12100000000",
    )

    private fun profileFor(ticker: TradingSymbolTickerDto): MockInstrumentProfile {
        val supply = cryptoSupplyBySymbol[ticker.symbol]
        val shares = sharesOutstandingBySymbol[ticker.symbol]
        val executionSupported = supply != null || shares != null
        return MockInstrumentProfile(
            circulatingSupply = supply?.first,
            totalSupply = supply?.first,
            maximumSupply = supply?.second,
            sharesOutstanding = shares,
            volumeSupported = executionSupported,
            orderBookSupported = executionSupported,
            recentTradesSupported = executionSupported,
            canTrade = supply != null,
        )
    }

    private fun MockInstrumentProfile.toStats(
        price: BigDecimal,
        baseAsset: String,
        quoteAsset: String,
        updatedAt: Instant,
    ): MarketStatsDto? {
        val quantity = circulatingSupply ?: sharesOutstanding ?: return null
        return MarketStatsDto(
            marketCap = price.multiply(quantity.toBigDecimal()).toPlainString(),
            marketCapCurrency = quoteAsset,
            circulatingSupply = circulatingSupply.orEmpty(),
            totalSupply = totalSupply.orEmpty(),
            maximumSupply = maximumSupply.orEmpty(),
            supplyUnit = if (sharesOutstanding == null) baseAsset else "SHARES",
            sharesOutstanding = sharesOutstanding.orEmpty(),
            source = "demo-market-provider",
            updatedAt = updatedAt.toString(),
        )
    }
    private val mockPriceTickSizeBySymbol = mapOf(
        "BTC_USDT" to "0.1",
        "ETH_USDT" to "0.01",
        "MATIC_USDT" to "0.0001",
        "XMY_USDT" to "0.00000001",
        "XRP_USDT" to "0.0001",
        "BCH_USDT" to "0.01",
        "DOGE_USDT" to "0.0001",
        "LTC_USDT" to "0.01",
        "SOL_USDT" to "0.01",
        "ADA_USDT" to "0.0001",
        "AVAX_USDT" to "0.01",
        "DOT_USDT" to "0.01",
        "LINK_USDT" to "0.01",
        "UNI_USDT" to "0.01",
        "ATOM_USDT" to "0.01",
        "NEAR_USDT" to "0.01",
        "XLM_USDT" to "0.0001",
        "TRX_USDT" to "0.0001",
        "BNB_USDT" to "0.01",
        "ICP_USDT" to "0.01",
        "HBAR_USDT" to "0.0001",
        "FIL_USDT" to "0.01",
        "ALGO_USDT" to "0.0001",
        "AAVE_USDT" to "0.01",
        "AAPL" to "0.01",
        "MSFT" to "0.01",
        "NVDA" to "0.01",
        "AMZN" to "0.01",
        "TSLA" to "0.01",
        "GOOGL" to "0.01",
        "EUR_USD" to "0.0001",
        "GBP_USD" to "0.0001",
        "USD_JPY" to "0.01",
        "AUD_USD" to "0.0001",
        "USD_CHF" to "0.0001",
        "USD_CAD" to "0.0001",
        "SPX" to "0.01",
        "NDX" to "0.01",
        "DJI" to "0.01",
        "DAX" to "0.01",
        "FTSE" to "0.01",
        "N225" to "0.01",
        "XAU_USD" to "0.01",
        "XAG_USD" to "0.01",
        "WTI" to "0.01",
        "BRENT" to "0.01",
        "NG" to "0.001",
        "XCU_USD" to "0.01",
    )

    private val cryptoTickers = listOf(
        ticker("BTC", "Bitcoin", "36453.9", "₽ 3 425 524,0", 3.25, "36800.0", "35100.0", "890000000.00",
            isHot = true),
        ticker("ETH", "Ethereum", "2019.00", "₽ 189 584,7", 6.66, "2050.00", "1865.00", "78210900.50",
            isHot = true),
        ticker("MATIC", "Polygon", "0.8093", "₽ 76,0", 1.77, "0.8230", "0.7810", "8209300.00"),
        ticker("XMY", "Myriad", "0.00006874", "₽ 0,006455", -0.01, "0.00006910", "0.00006810", "1841.00"),
        ticker("XRP", "Ripple", "0.6592", "₽ 61,9", -4.31, "0.6930", "0.6500", "24830000.00",
            isHot = true),
        ticker("BCH", "Bitcoin Cash", "247.20", "₽ 23 213,5", 2.15, "252.20", "239.50", "5321000.00"),
        ticker("DOGE", "Dogecoin", "0.0847", "₽ 7,95", -1.24, "0.0869", "0.0834", "16140000.00"),
        ticker("LTC", "Litecoin", "73.30", "₽ 6 882,0", 0.0, "74.10", "72.90", "4417200.00"),
        ticker("SOL", "Solana", "145.20", "₽ 13 648,80", 4.28, "155.36", "136.49", "846290.00",
            isHot = true),
        ticker("ADA", "Cardano", "0.4380", "₽ 41,17", -2.53, "0.4687", "0.4117", "1692580.00"),
        ticker("AVAX", "Avalanche", "35.10", "₽ 3 299,40", 1.04, "37.56", "32.99", "2538870.00"),
        ticker("DOT", "Polkadot", "6.52", "₽ 612,88", -0.74, "6.98", "6.13", "3385160.00"),
        ticker("LINK", "Chainlink", "14.28", "₽ 1 342,32", 2.09, "15.28", "13.42", "4231450.00"),
        ticker("UNI", "Uniswap", "7.80", "₽ 733,20", 0.0, "8.35", "7.33", "5077740.00"),
        ticker("ATOM", "Cosmos", "8.10", "₽ 761,40", -1.60, "8.67", "7.61", "5924030.00"),
        ticker("NEAR", "NEAR Protocol", "5.27", "₽ 495,38", 8.20, "5.64", "4.95", "6770320.00",
            isHot = true),
        ticker("XLM", "Stellar", "0.1092", "₽ 10,26", -0.61, "0.1168", "0.1026", "7616610.00"),
        ticker("TRX", "TRON", "0.1135", "₽ 10,67", 0.63, "0.1214", "0.1067", "8462900.00"),
        ticker("BNB", "BNB", "578.40", "₽ 54 369,60", -0.34, "618.89", "543.70", "9309190.00"),
        ticker("ICP", "Internet Computer", "12.40", "₽ 1 165,60", 3.41, "13.27", "11.66", "10155480.00",
            isHot = true),
        ticker("HBAR", "Hedera", "0.0846", "₽ 7,95", 0.0, "0.0905", "0.0795", "11001770.00"),
        ticker("FIL", "Filecoin", "5.48", "₽ 515,12", -3.16, "5.86", "5.15", "11848060.00"),
        ticker("ALGO", "Algorand", "0.1739", "₽ 16,35", 1.29, "0.1861", "0.1635", "12694350.00"),
        ticker("AAVE", "Aave", "105.18", "₽ 9 886,92", -1.08, "112.54", "98.87", "13540640.00"),
    )

    private val stockTickers = listOf(
        instrument("AAPL", "Apple", TradeTickerAssetCategory.STOCKS, "188.42", 1.18),
        instrument("MSFT", "Microsoft", TradeTickerAssetCategory.STOCKS, "413.70", 0.42),
        instrument("NVDA", "NVIDIA", TradeTickerAssetCategory.STOCKS, "126.54", 3.72, hot = true),
        instrument("AMZN", "Amazon", TradeTickerAssetCategory.STOCKS, "184.25", 0.55),
        instrument("TSLA", "Tesla", TradeTickerAssetCategory.STOCKS, "176.76", -2.25),
        instrument("GOOGL", "Alphabet", TradeTickerAssetCategory.STOCKS, "163.00", 0.0),
    )

    private val forexTickers = listOf(
        instrument("EUR/USD", "Euro / US Dollar", TradeTickerAssetCategory.FOREX, "1.0862", 0.21),
        instrument("GBP/USD", "British Pound / US Dollar", TradeTickerAssetCategory.FOREX, "1.2698", -0.12),
        instrument("USD/JPY", "US Dollar / Japanese Yen", TradeTickerAssetCategory.FOREX, "151.24", 0.32, quote = "JPY", hot = true),
        instrument("AUD/USD", "Australian Dollar / US Dollar", TradeTickerAssetCategory.FOREX, "0.6647", 0.0),
        instrument("USD/CHF", "US Dollar / Swiss Franc", TradeTickerAssetCategory.FOREX, "0.8889", -0.19, quote = "CHF"),
        instrument("USD/CAD", "US Dollar / Canadian Dollar", TradeTickerAssetCategory.FOREX, "1.3588", -0.15, quote = "CAD"),
    )

    private val indexTickers = listOf(
        instrument("SPX", "S&P 500", TradeTickerAssetCategory.INDICES, "5218.19", 0.48, quote = ""),
        instrument("NDX", "Nasdaq 100", TradeTickerAssetCategory.INDICES, "18382.24", 0.86, quote = "", hot = true),
        instrument("DJI", "Dow Jones Industrial Average", TradeTickerAssetCategory.INDICES, "39160.42", -0.21, quote = ""),
        instrument("DAX", "DAX 40", TradeTickerAssetCategory.INDICES, "18491.15", 0.36, quote = ""),
        instrument("FTSE", "FTSE 100", TradeTickerAssetCategory.INDICES, "8027.20", -0.15, quote = ""),
        instrument("N225", "Nikkei 225", TradeTickerAssetCategory.INDICES, "39587.11", 1.04, quote = ""),
    )

    private val commodityTickers = listOf(
        instrument("XAU/USD", "Gold", TradeTickerAssetCategory.COMMODITIES, "2329.10", 0.76),
        instrument("XAG/USD", "Silver", TradeTickerAssetCategory.COMMODITIES, "28.53", -0.34),
        instrument("WTI", "West Texas Intermediate", TradeTickerAssetCategory.COMMODITIES, "81.26", 1.47, hot = true),
        instrument("BRENT", "Brent Crude", TradeTickerAssetCategory.COMMODITIES, "85.53", 1.05),
        instrument("NG", "Natural Gas", TradeTickerAssetCategory.COMMODITIES, "2.31", -1.88),
        instrument("XCU/USD", "Copper", TradeTickerAssetCategory.COMMODITIES, "4.21", 0.0),
    )

    private val categoryTickers = mapOf(
        TradeTickerCategory.CRYPTO to cryptoTickers,
        TradeTickerCategory.STOCKS to stockTickers,
        TradeTickerCategory.FOREX to forexTickers,
        TradeTickerCategory.INDICES to indexTickers,
        TradeTickerCategory.COMMODITIES to commodityTickers,
    )

    private val allTickers = buildList {
        val groups = categoryTickers.values
        for (index in 0 until groups.maxOf { it.size }) {
            groups.forEach { group -> group.getOrNull(index)?.let { add(it) } }
        }
    }

    fun hasInstrument(symbol: String?): Boolean = allTickers.any { it.symbol == symbol }

    fun listMarketTickers(category: String?, search: String?): String {
        val tickers = when (category) {
            null, "", TradeTickerCategory.ALL.name -> allTickers
            TradeTickerCategory.FAVORITES.name -> emptyList()
            else -> categoryTickers.entries.firstOrNull { it.key.name == category }?.value.orEmpty()
        }
        val query = search.orEmpty().trim()
        val results = if (query.isEmpty()) {
            tickers
        } else {
            tickers.filter { ticker ->
                ticker.symbol.contains(query, ignoreCase = true) ||
                    ticker.baseAsset.contains(query, ignoreCase = true) ||
                    ticker.baseName.contains(query, ignoreCase = true)
            }
        }
        return tickerJson.encodeToString(results.map(::withNormalizedDailyRange))
    }

    fun servicesOverview(category: String?): String {
        val categoryValue = category.orEmpty().ifEmpty { TradeTickerCategory.ALL.name }
        val instruments = when (categoryValue) {
            TradeTickerCategory.ALL.name -> allTickers
            else -> categoryTickers.entries.firstOrNull { it.key.name == categoryValue }?.value.orEmpty()
        }
        val advancing = instruments.count { it.change24HPercent > 0.0 }
        val declining = instruments.count { it.change24HPercent < 0.0 }
        val unchanged = instruments.count { it.change24HPercent == 0.0 }
        val denominator = advancing + declining
        val categoryDto = TickerCategoryDto.valueOf(categoryValue)
        val highlights = instruments
            .sortedByDescending { kotlin.math.abs(it.change24HPercent) }
            .take(9)
            .map { ticker ->
                val assetCategory = TickerCategoryDto.valueOf(ticker.assetCategory ?: TradeTickerCategory.CRYPTO.name)
                ActivityHighlightDto(
                    instrumentId = ticker.symbol,
                    symbol = ticker.baseAsset,
                    displayName = ticker.baseName,
                    category = assetCategory,
                    priceChangePercent = ticker.change24HPercent,
                    priceChangeReference = if (assetCategory == TickerCategoryDto.CRYPTO) {
                        "ROLLING_24_HOURS"
                    } else {
                        "PREVIOUS_SESSION_CLOSE"
                    },
                    reason = if (ticker.volume24HQuote.isNotBlank()) {
                        "RELATIVE_VOLUME_SURGE"
                    } else {
                        "SIGNIFICANT_PRICE_MOVEMENT"
                    },
                    relativeVolume = if (ticker.volume24HQuote.isNotBlank()) {
                        when (ticker.baseAsset) {
                            "BTC" -> 2.4
                            "NVDA" -> 3.1
                            else -> 1.6
                        }
                    } else {
                        null
                    },
                    measurementPeriod = "24H",
                    updatedAt = "2026-12-10T09:06:00Z",
                    dataSource = "demo-market-provider",
                )
            }
        return tickerJson.encodeToString(
            ServicesOverviewDto(
                category = categoryDto,
                updatedAt = "2026-12-10T09:06:00Z",
                breadth = MarketBreadthDto(
                    advancingCount = advancing,
                    decliningCount = declining,
                    unchangedCount = unchanged,
                    eligibleInstrumentCount = instruments.size,
                    advancingPercentage = denominator.takeIf { it > 0 }
                        ?.let { ((advancing * 100.0) / it).roundToInt() },
                    decliningPercentage = denominator.takeIf { it > 0 }
                        ?.let { ((declining * 100.0) / it).roundToInt() },
                    referencePolicy = "MIXED_PROVIDER_REFERENCE",
                    dataCoverage = "TRACKED_UNIVERSE",
                ),
                highlights = highlights,
                capabilities = mapOf(
                    "CRYPTO" to listOf("PRICE_QUOTE", "PRICE_CHANGE", "CANDLES", "VOLUME", "ORDER_BOOK", "RECENT_TRADES"),
                    "STOCKS" to listOf("PRICE_QUOTE", "PRICE_CHANGE", "CANDLES"),
                    "FOREX" to listOf("PRICE_QUOTE", "PRICE_CHANGE", "CANDLES"),
                    "INDICES" to listOf("PRICE_QUOTE", "PRICE_CHANGE", "CANDLES"),
                    "COMMODITIES" to listOf("PRICE_QUOTE", "PRICE_CHANGE", "CANDLES"),
                ),
            ),
        )
    }

    fun marketDetail(
        symbol: String?,
        interval: String?,
        limit: String?,
        depth: String?,
        tradesLimit: String?,
        range: String? = null,
    ): String {
        val requestedSymbol = symbol.orEmpty()
        val ticker = allTickers.firstOrNull { it.symbol == requestedSymbol } ?: return INSTRUMENT_NOT_FOUND_JSON
        val snapshotTime = mockMarketNow
        val rangeResolution = resolveRange(ticker, range, interval, limit, snapshotTime)
        val candleLimit = rangeResolution.limit
        val referencePrice = ticker.lastPrice.toBigDecimal()
        val pricePrecision = referencePrice.scale().coerceIn(1, 8)
        val tickSize = priceTickSize(ticker)
        val profile = profileFor(ticker)
        val observations = dailyObservations(ticker)
        val dailyBaseVolume = if (profile.volumeSupported) {
            observations.sumOf { it.quantity }.stripTrailingZeros().toPlainString()
        } else null
        val changePercent = BigDecimal.valueOf(ticker.change24HPercent)
        val changeAmount = if (changePercent.compareTo(BigDecimal("-100")) > 0) {
            referencePrice.multiply(changePercent)
                .divide(BigDecimal("100").add(changePercent), pricePrecision + 4, java.math.RoundingMode.HALF_UP)
                .setScale(pricePrecision, java.math.RoundingMode.HALF_UP)
                .toPlainString()
        } else {
            ""
        }
        val orderBook = if (profile.orderBookSupported) {
            createOrderBookSnapshot(requestedSymbol, referencePrice, tickSize, snapshotTime)
        } else {
            OrderBookSnapshotDto(symbol = requestedSymbol, snapshotAt = snapshotTime.toString())
        }
        val selectedInterval = rangeResolution.interval
        val normalizedDepth = depth?.toIntOrNull()?.coerceIn(1, 100) ?: 20
        val candles = generateCandles(
            ticker, selectedInterval, candleLimit, snapshotTime, pricePrecision, rangeResolution.requestedStart,
        )
        val quote = withNormalizedDailyRange(ticker)
        val trades = if (profile.recentTradesSupported) {
            createRecentTrades(ticker)
        } else {
            emptyList()
        }.take(tradesLimit?.toIntOrNull()?.coerceIn(1, 100) ?: 30)

        return tickerJson.encodeToString(
            TradingSymbolDetailDto(
                id = ticker.id,
                symbol = ticker.symbol,
                baseAsset = ticker.baseAsset,
                baseName = ticker.baseName,
                quoteAsset = ticker.quoteAsset,
                marketType = ticker.assetCategory?.lowercase(Locale.ROOT)
                    ?.replaceFirstChar(Char::uppercaseChar) ?: "Market",
                canTrade = profile.canTrade,
                lastPrice = ticker.lastPrice,
                change24HAmount = if (changePercent > BigDecimal.ZERO) "+$changeAmount" else changeAmount,
                change24HPercent = (if (ticker.change24HPercent >= 0) "+" else "") +
                    "${ticker.change24HPercent}%",
                high24H = quote.high24H,
                low24H = quote.low24H,
                volume24H = dailyBaseVolume?.let { "$it ${ticker.baseAsset}" }.orEmpty(),
                isFavorite = ticker.isFavorite,
                marketStats = profile.toStats(referencePrice, ticker.baseAsset, ticker.quoteAsset, snapshotTime)
                    ?: MarketStatsDto(),
                assetCategory = ticker.assetCategory ?: "UNKNOWN",
                capabilities = buildList {
                    add("PRICE_QUOTE")
                    add("PRICE_CHANGE")
                    add("CANDLES")
                    if (profile.orderBookSupported) {
                        add("ORDER_BOOK")
                    }
                    if (profile.recentTradesSupported) {
                        add("RECENT_TRADES")
                    }
                    if (!dailyBaseVolume.isNullOrBlank() && quote.volume24HQuote.isNotBlank()) add("VOLUME")
                },
                priceTickSize = tickSize,
                pricePrecision = pricePrecision,
                quantityPrecision = if (ticker.assetCategory == TradeTickerAssetCategory.STOCKS.name) 0 else 5,
                dailyBaseVolume = dailyBaseVolume.orEmpty(),
                dailyQuoteVolume = quote.volume24HQuote,
                statisticsWindow = "24H",
                statisticsUpdatedAt = snapshotTime.toString(),
                datasetVersion = DATASET_VERSION,
                asOf = snapshotTime.toString(),
                coverage = rangeResolution.copy(actualStart = Instant.ofEpochSecond(candles.first().timestamp))
                    .toDto(snapshotTime, ticker.assetCategory).copy(
                        volumeSemantics = if (profile.volumeSupported) "EXECUTED_BASE_QUANTITY" else "UNAVAILABLE_FOR_HISTORICAL_CANDLES",
                    ),
                candles = candles,
                orderBook = orderBook.copy(
                    asks = orderBook.asks.take(normalizedDepth),
                    bids = orderBook.bids.take(normalizedDepth),
                ),
                recentTrades = trades,
            ),
        )
    }

    fun candles(symbol: String?, interval: String?, limit: String?, range: String? = null): String {
        val requestedSymbol = symbol.orEmpty()
        val ticker = allTickers.firstOrNull { it.symbol == requestedSymbol } ?: return INSTRUMENT_NOT_FOUND_JSON
        val rangeResolution = resolveRange(ticker, range, interval, limit, mockMarketNow)
        val selectedInterval = rangeResolution.interval
        val candleLimit = rangeResolution.limit
        val precision = ticker.lastPrice.toBigDecimal().scale().coerceIn(0, 8)
        return tickerJson.encodeToString(
            generateCandles(ticker, selectedInterval, candleLimit, mockMarketNow, precision, rangeResolution.requestedStart),
        )
    }

    private data class RangeResolution(
        val range: String,
        val interval: String,
        val limit: Int,
        val requestedStart: Instant,
        val actualStart: Instant,
    ) {
        fun toDto(asOf: Instant, assetCategory: String?): MarketCoverageDto = MarketCoverageDto(
            range = range,
            interval = interval,
            requestedStart = requestedStart.toString(),
            requestedEnd = asOf.toString(),
            actualStart = actualStart.toString(),
            actualEnd = asOf.toString(),
            timezone = "UTC",
            sessionCalendar = when (assetCategory) {
                TradeTickerAssetCategory.CRYPTO.name -> "CRYPTO_24_7"
                TradeTickerAssetCategory.FOREX.name -> "WEEKDAY_24_5"
                else -> "WEEKDAY_EXCHANGE"
            },
            partialFirstBucket = false,
            partialLastBucket = true,
            precedingObservation = actualStart.minusMillis(intervalToMillis(interval)).toString(),
            aggregationPolicy = "OPEN_FIRST_HIGH_MAX_LOW_MIN_CLOSE_LAST_VOLUME_SUM",
            volumeSemantics = "UNAVAILABLE_FOR_HISTORICAL_CANDLES",
        )
    }

    private fun resolveRange(
        ticker: TradingSymbolTickerDto,
        range: String?,
        interval: String?,
        limit: String?,
        asOf: Instant,
    ): RangeResolution {
        val explicitInterval = interval.orEmpty().ifBlank { "15m" }
        val explicitLimit = limit?.toIntOrNull()?.coerceIn(1, 500) ?: 96
        val normalizedRange = range.orEmpty().uppercase(Locale.ROOT).ifBlank {
            when (explicitInterval to explicitLimit) {
                "15m" to 96 -> "1D"
                "1h" to 120 -> "5D"
                "1d" to 30 -> "1M"
                "1d" to 90 -> "3M"
                "1w" to 50 -> "YTD"
                "1w" to 52 -> "1Y"
                "1mo" to 60 -> "5Y"
                "1mo" to 132 -> "ALL"
                else -> "CUSTOM"
            }
        }
        val (resolvedInterval, resolvedLimit, requestedStart) = when (normalizedRange) {
            "1D" -> if (ticker.assetCategory == TradeTickerAssetCategory.STOCKS.name) {
                Triple("1m", 1440, asOf.minus(1, ChronoUnit.DAYS))
            } else {
                Triple("15m", 96, asOf.minus(1, ChronoUnit.DAYS))
            }
            "5D" -> Triple("1h", 120, asOf.minus(5, ChronoUnit.DAYS))
            "1M" -> Triple("1d", 30, asOf.atZone(ZoneOffset.UTC).minusMonths(1).toInstant())
            "3M" -> Triple("1d", 90, asOf.atZone(ZoneOffset.UTC).minusMonths(3).toInstant())
            "YTD" -> Triple("1w", 50, asOf.atZone(ZoneOffset.UTC).toLocalDate().withDayOfYear(1).atStartOfDay(ZoneOffset.UTC).toInstant())
            "1Y" -> Triple("1w", 52, asOf.atZone(ZoneOffset.UTC).minusYears(1).toInstant())
            "5Y" -> Triple("1mo", 60, asOf.atZone(ZoneOffset.UTC).minusYears(5).toInstant())
            "ALL" -> Triple("1mo", 132, asOf.atZone(ZoneOffset.UTC).minusYears(11).toInstant())
            else -> Triple(
                explicitInterval,
                explicitLimit,
                asOf.minus(intervalToMillis(explicitInterval) * explicitLimit, ChronoUnit.MILLIS),
            )
        }
        val actualStart = asOf.minus(
            intervalToMillis(resolvedInterval) * resolvedLimit,
            ChronoUnit.MILLIS,
        )
        return RangeResolution(normalizedRange, resolvedInterval, resolvedLimit, requestedStart, actualStart)
    }

    private data class Observation(val time: Long, val price: BigDecimal, val quantity: BigDecimal)

    private val histories = java.util.concurrent.ConcurrentHashMap<String, List<Observation>>()
    private val exchangeZone = java.time.ZoneId.of("America/New_York")

    private fun history(ticker: TradingSymbolTickerDto): List<Observation> = histories.computeIfAbsent(ticker.symbol) {
        val end = mockMarketNow.toEpochMilli()
        val day = 86_400_000L
        val scale = ticker.lastPrice.toBigDecimal().scale()
        val tick = priceTickSize(ticker).toBigDecimal().max(BigDecimal.ONE.movePointLeft(scale))
        val targetTurnover = ticker.volume24HQuote.toDoubleOrNull() ?: 0.0
        val stock = ticker.assetCategory == TradeTickerAssetCategory.STOCKS.name
        val crypto = ticker.assetCategory == TradeTickerAssetCategory.CRYPTO.name
        fun inSession(time: Long): Boolean {
            if (crypto) return true
            val local = Instant.ofEpochMilli(time).atZone(exchangeZone)
            val minute = local.hour * 60 + local.minute
            return local.dayOfWeek.value <= 5 && (!stock || minute in 570 until 960)
        }
        var referenceTime = end - day
        while (!inSession(referenceTime)) referenceTime -= 300_000L
        val priceAt = pricePath(ticker, end, referenceTime)
        buildList {
            var time = mockMarketNow.atZone(ZoneOffset.UTC).minusYears(11).toInstant().toEpochMilli()
            while (time <= end) {
                val age = end - time
                val step = when {
                    age > 95 * day -> day
                    age > 6 * day -> 3_600_000L
                    age > day -> 300_000L
                    else -> 20_000L
                }
                if (inSession(time)) {
                    val price = priceAt(time).toBigDecimal()
                        .divide(tick, 0, java.math.RoundingMode.HALF_UP).max(BigDecimal.ONE)
                        .multiply(tick).setScale(scale)
                    val weight = 1.2 + seededNoise(time / 1000 + ticker.symbol.hashCode())
                    val quantity = when {
                        stock -> (weight * step / 100).toLong().coerceAtLeast(1).toBigDecimal()
                        crypto -> (weight * step / day * targetTurnover / price.toDouble()).toBigDecimal()
                            .setScale(5, java.math.RoundingMode.HALF_UP).max(BigDecimal("0.00001"))
                        else -> BigDecimal.ZERO
                    }
                    add(Observation(time, price, quantity))
                }
                time += step
            }
        }
    }

    private fun List<Observation>.after(time: Long): Int {
        val index = binarySearchBy(time) { it.time }
        return if (index >= 0) index + 1 else -index - 1
    }

    private fun dailyObservations(ticker: TradingSymbolTickerDto): List<Observation> {
        val records = history(ticker)
        val start = mockMarketNow.minus(1, ChronoUnit.DAYS).toEpochMilli()
        return records.subList(records.after(start), records.size)
    }

    private fun generateCandles(
        ticker: TradingSymbolTickerDto,
        interval: String,
        limit: Int,
        asOf: Instant,
        precision: Int,
        requestedStart: Instant? = null,
    ): List<TradingSymbolCandleDto> {
        val records = history(ticker)
        fun boundary(offset: Int): Long = if (interval == "1mo") {
            asOf.atZone(ZoneOffset.UTC).minusMonths(offset.toLong()).toInstant().toEpochMilli()
        } else asOf.toEpochMilli() - offset * intervalToMillis(interval)
        return (limit downTo 1).mapNotNull { offset ->
            val start = if (offset == limit && requestedStart != null) requestedStart.toEpochMilli() else boundary(offset)
            val end = boundary(offset - 1)
            if (end <= start) return@mapNotNull null
            val observations = records.subList(records.after(start), records.after(end))
            if (observations.isEmpty()) return@mapNotNull null
            TradingSymbolCandleDto(
                timestamp = start / 1000,
                open = observations.first().price.formatMockPrice(precision),
                high = observations.maxOf { it.price }.formatMockPrice(precision),
                low = observations.minOf { it.price }.formatMockPrice(precision),
                close = observations.last().price.formatMockPrice(precision),
                volume = if (profileFor(ticker).volumeSupported) {
                    observations.sumOf { it.quantity }.stripTrailingZeros().toPlainString()
                } else "",
            )
        }
    }

    private fun pricePath(ticker: TradingSymbolTickerDto, end: Long, referenceTime: Long): (Long) -> Double {
        val currentPrice = ticker.lastPrice.toBigDecimal().toDouble()
        val dailyReturn = ticker.change24HPercent / 100.0
        val phase = ((ticker.symbol.hashCode() and Int.MAX_VALUE) % 6283) / 1000.0
        val volatility = when (ticker.assetCategory) {
            TradeTickerAssetCategory.CRYPTO.name -> 0.055
            TradeTickerAssetCategory.FOREX.name -> 0.0005
            else -> 0.012
        }
        // Combine independent time scales and pin the last two daily reference prices.
        fun displacement(days: Double): Double {
            var step = 1.0 / 256
            var amplitude = 0.06
            var sum = if (ticker.assetCategory == TradeTickerAssetCategory.STOCKS.name) {
                0.025 * smoothNoise(days * 1440 + phase)
            } else 0.0
            repeat(11) { octave ->
                sum += amplitude * smoothNoise(days / step + phase + octave * 137.0)
                step *= 4
                amplitude *= 1.65
            }
            return sum
        }
        val referenceDays = (referenceTime - end) / 86_400_000.0
        val referenceNoise = displacement(referenceDays)
        val currentNoise = displacement(0.0)
        val referenceLogPrice = -ln(1.0 + dailyReturn)
        return { time ->
            val days = (time - end) / 86_400_000.0
            val referenceWeight = (days / referenceDays).coerceIn(0.0, 1.0)
            val baseline = referenceNoise * referenceWeight + currentNoise * (1 - referenceWeight)
            currentPrice * exp(referenceLogPrice * referenceWeight + volatility * (displacement(days) - baseline))
        }
    }

    private fun smoothNoise(value: Double): Double {
        val lower = floor(value).toLong()
        val fraction = value - lower
        val blend = fraction * fraction * (3.0 - 2.0 * fraction)
        val left = seededNoise(lower)
        val right = seededNoise(lower + 1)
        return left + (right - left) * blend
    }

    private fun seededNoise(seed: Long): Double {
        var value = seed xor (seed ushr 33)
        value *= -49064778989728563L
        value = value xor (value ushr 33)
        value *= -4265267296055464877L
        value = value xor (value ushr 33)
        return ((value and Long.MAX_VALUE).toDouble() / Long.MAX_VALUE.toDouble()) * 2.0 - 1.0
    }

    private fun withNormalizedDailyRange(ticker: TradingSymbolTickerDto): TradingSymbolTickerDto {
        val observations = dailyObservations(ticker)
        return ticker.copy(
            volume24HQuote = turnover(ticker),
            high24H = observations.maxOf { it.price }.toPlainString(),
            low24H = observations.minOf { it.price }.toPlainString(),
        )
    }

    private fun priceTickSize(ticker: TradingSymbolTickerDto): String {
        return checkNotNull(mockPriceTickSizeBySymbol[ticker.symbol]) {
            "Missing mock price tick size for ${ticker.symbol}"
        }
    }

    private fun turnover(ticker: TradingSymbolTickerDto): String = if (profileFor(ticker).volumeSupported) {
        dailyObservations(ticker).sumOf { it.price * it.quantity }.stripTrailingZeros().toPlainString()
    } else ""

    fun orderBook(symbol: String?, depth: String?): String {
        val requestedSymbol = symbol.orEmpty()
        val ticker = allTickers.firstOrNull { it.symbol == requestedSymbol } ?: return INSTRUMENT_NOT_FOUND_JSON
        val timestamp = mockMarketNow
        val isSupported = profileFor(ticker).orderBookSupported
        val tickSize = priceTickSize(ticker)
        val snapshot = if (isSupported) {
            createOrderBookSnapshot(
                requestedSymbol,
                ticker.lastPrice.toBigDecimal(),
                tickSize,
                timestamp,
            )
        } else {
            OrderBookSnapshotDto(symbol = requestedSymbol, snapshotAt = timestamp.toString())
        }
        val count = depth?.toIntOrNull()?.coerceIn(1, 100) ?: 20
        return tickerJson.encodeToString(
            snapshot.copy(asks = snapshot.asks.take(count), bids = snapshot.bids.take(count)),
        )
    }

    fun recentTrades(symbol: String?, limit: String?): String {
        val requestedSymbol = symbol.orEmpty()
        val ticker = allTickers.firstOrNull { it.symbol == requestedSymbol } ?: return INSTRUMENT_NOT_FOUND_JSON
        val trades = if (profileFor(ticker).recentTradesSupported) {
            createRecentTrades(ticker)
        } else {
            emptyList()
        }
        return tickerJson.encodeToString(trades.take(limit?.toIntOrNull()?.coerceIn(1, 100) ?: 30))
    }

    private fun createOrderBookSnapshot(
        symbol: String,
        lastPrice: BigDecimal,
        tickSize: String,
        snapshotTime: Instant,
    ): OrderBookSnapshotDto {
        val tick = tickSize.toBigDecimal()
        val quantities = if (stockTickers.any { it.symbol == symbol }) {
            listOf("240", "375", "90", "450", "125", "300")
        } else {
            listOf("0.065", "0.075", "0.065", "0.060", "0.090", "0.100")
        }
        return OrderBookSnapshotDto(
            symbol = symbol,
            venue = "UPPER_DEMO",
            snapshotAt = snapshotTime.toString(),
            lastUpdateId = 9481024,
            asks = (1..3).map { distance ->
                OrderBookLevelDto(
                    price = lastPrice.add(tick.multiply(BigDecimal(distance)))
                        .setScale(tick.scale(), java.math.RoundingMode.UNNECESSARY).toPlainString(),
                    quantity = quantities[distance - 1],
                )
            },
            bids = (1..3).map { distance ->
                OrderBookLevelDto(
                    price = lastPrice.subtract(tick.multiply(BigDecimal(distance)))
                        .setScale(tick.scale(), java.math.RoundingMode.UNNECESSARY).toPlainString(),
                    quantity = quantities[distance + 2],
                )
            },
        )
    }

    private fun createRecentTrades(ticker: TradingSymbolTickerDto): List<MarketTradeDto> {
        val symbol = ticker.symbol
        return history(ticker).takeLast(100).asReversed().mapIndexed { index, observation ->
            MarketTradeDto(
                tradeId = "$symbol-${observation.time}",
                instrumentId = symbol,
                venue = "UPPER_DEMO",
                price = observation.price.toPlainString(),
                quantity = observation.quantity.toPlainString(),
                takerSide = if (seededNoise(observation.time + index) > 0) TradingSideDto.BUY else TradingSideDto.SELL,
                executedAt = Instant.ofEpochMilli(observation.time).toString(),
            )
        }
    }

    private fun intervalToMillis(interval: String): Long = when (interval) {
        "1m" -> 60_000L
        "5m" -> 300_000L
        "15m" -> 900_000L
        "1h" -> 3_600_000L
        "4h" -> 14_400_000L
        "1w" -> 604_800_000L
        "1mo" -> 2_629_746_000L
        else -> 86_400_000L
    }

    private fun BigDecimal.formatMockPrice(scale: Int): String =
        setScale(scale, java.math.RoundingMode.HALF_UP).toPlainString()

    private fun ticker(
        baseAsset: String,
        name: String,
        lastPrice: String,
        fiatDisplay: String,
        change24HPercent: Double,
        high24H: String,
        low24H: String,
        volume24HQuote: String,
        isHot: Boolean = false,
    ) = TradingSymbolTickerDto(
        id = symbolIds.getValue("${TradeTickerAssetCategory.CRYPTO.name}:${baseAsset}_USDT"),
        symbol = "${baseAsset}_USDT",
        baseAsset = baseAsset,
        baseName = name,
        quoteAsset = "USDT",
        lastPrice = lastPrice,
        localFiatDisplay = fiatDisplay,
        change24HPercent = change24HPercent,
        high24H = high24H,
        low24H = low24H,
        volume24HQuote = volume24HQuote,
        isHot = isHot,
        assetCategory = TradeTickerAssetCategory.CRYPTO.name,
    )

    private fun instrument(
        code: String,
        name: String,
        assetCategory: TradeTickerAssetCategory,
        price: String,
        change: Double,
        quote: String = "USD",
        hot: Boolean = false,
    ) = TradingSymbolTickerDto(
        id = symbolIds.getValue("${assetCategory.name}:${code.replace('/', '_')}"),
        symbol = code.replace('/', '_'),
        baseAsset = code,
        baseName = name,
        quoteAsset = quote,
        lastPrice = price,
        high24H = price.toBigDecimal().multiply(BigDecimal("1.003"))
            .formatMockPrice(price.toBigDecimal().scale().coerceIn(1, 8)),
        low24H = price.toBigDecimal().multiply(BigDecimal("0.997"))
            .formatMockPrice(price.toBigDecimal().scale().coerceIn(1, 8)),
        change24HPercent = change,
        isHot = hot,
        assetCategory = assetCategory.name,
    )

}
