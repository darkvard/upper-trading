package com.upper.trading.core.network.engine

import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.core.network.mock.MockMarketData
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.remote.api.AnalyticsApi
import com.upper.trading.data.remote.api.MarketApi
import com.upper.trading.data.remote.api.NotificationApi
import com.upper.trading.data.remote.api.P2PApi
import com.upper.trading.data.remote.api.SpotApi
import com.upper.trading.data.remote.api.StrategyApi
import com.upper.trading.data.remote.api.WalletApi
import com.upper.trading.data.remote.dto.market.TradingSymbolDetailDto
import com.upper.trading.data.remote.dto.market.TradingSideDto
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.domain.model.TradeTickerAssetCategory
import kotlinx.serialization.json.Json
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import com.upper.trading.data.remote.dto.p2p.CreateP2PAdParamsDto
import com.upper.trading.data.remote.dto.p2p.CreateP2POrderParamsDto
import com.upper.trading.data.remote.dto.p2p.DisputeP2POrderParamsDto
import com.upper.trading.data.remote.dto.p2p.MarkP2POrderPaidParamsDto
import com.upper.trading.data.remote.dto.p2p.ReleaseP2PEscrowParamsDto
import com.upper.trading.data.remote.dto.spot.PlaceSpotOrderParamsDto
import com.upper.trading.data.remote.dto.spot.PreviewSpotOrderParamsDto
import com.upper.trading.data.remote.dto.spot.SpotOrderTypeDto
import com.upper.trading.data.remote.dto.spot.SpotPreviewTypeDto
import com.upper.trading.data.remote.dto.strategy.SubscribeStrategyParamsDto
import com.upper.trading.data.remote.dto.wallet.CryptoWithdrawalParamsDto
import com.upper.trading.data.remote.dto.wallet.FiatDepositParamsDto
import com.upper.trading.data.remote.dto.wallet.InternalTransferParamsDto
import com.upper.trading.data.remote.dto.wallet.WithdrawalNetworkDto
import com.upper.trading.di.NetworkModule
import com.upper.trading.domain.validator.CardValidator
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import java.lang.reflect.Proxy
import java.util.UUID

class TradingContractSimulationTest {
    private val json = NetworkModule.provideNetworkJson()
    private val originalDelay = NetworkConfig.simulationDelayMs
    private val originalMode = NetworkConfig.isMockEnabled
    private val statuses = mutableListOf<Int>()
    private var fallbackCalls = 0
    private lateinit var retrofit: Retrofit

    @Before
    fun setUp() {
        NetworkConfig.isMockEnabled = true
        NetworkConfig.simulationDelayMs = 0
        val cards = Proxy.newProxyInstance(CardDao::class.java.classLoader, arrayOf(CardDao::class.java)) { _, _, _ ->
            error("Trading fixtures should not access the card database")
        } as CardDao
        val profileSimulationDispatcher = ProfileSimulationDispatcher(json)
        val simulation = NetworkSimulationInterceptor(
            AuthSimulationDispatcher(json, profileSimulationDispatcher),
            profileSimulationDispatcher,
            SecuritySimulationDispatcher(json),
            KycSimulationDispatcher(json),
            CardSimulationDispatcher(json, CardValidator(), cards),
            WalletSimulationDispatcher(),
            MarketSimulationDispatcher(),
            SpotSimulationDispatcher(),
            P2PSimulationDispatcher(),
            StrategySimulationDispatcher(),
            AnalyticsSimulationDispatcher(),
            NotificationSimulationDispatcher()
        )
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(chain.request()).also { statuses += it.code }
            }
            .addInterceptor(simulation)
            .addInterceptor { chain ->
                fallbackCalls++
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""{"unread_count":0,"items":[]}""".toResponseBody())
                    .build()
            }
            .build()
        retrofit = NetworkModule.provideRetrofit(client, json)
    }

    @After
    fun restoreConfig() {
        NetworkConfig.isMockEnabled = originalMode
        NetworkConfig.simulationDelayMs = originalDelay
    }

    @Test
    fun `all 33 Swagger operations resolve through Retrofit and middleware`() = runBlocking {
        val key = UUID.randomUUID().toString()
        val cardId = UUID.randomUUID().toString()
        val wallet = retrofit.create(WalletApi::class.java)
        assertTrue(wallet.getPortfolioOverview("1W").statisticsChart.isNotEmpty())
        assertTrue(wallet.listWalletBalances().isNotEmpty())
        assertEquals("BTC", wallet.getSingleAssetBalance("BTC").asset)
        assertBodyless(wallet.depositViaFiatCard(key, FiatDepositParamsDto(cardId, "1000.00", "USDT", "5871")))
        assertEquals("TRC20", wallet.getCryptoDepositAddress("USDT", "TRC20").network)
        assertBodyless(wallet.withdrawCryptoOnChain(key,
            CryptoWithdrawalParamsDto("USDT", WithdrawalNetworkDto.TRC20, "MOCK-ADDRESS", "500", "5871", "452189")))
        assertBodyless(wallet.transferInternalP2P(key, InternalTransferParamsDto("@alice", "USDT", "250", passcode = "5871")))
        assertTrue(wallet.listLedgerEntries(null, null).items.isNotEmpty())

        val market = retrofit.create(MarketApi::class.java)
        assertTrue(market.listTradingSymbolRules().isNotEmpty())
        assertTrue(market.listMarketTickers("FAVORITES", null).isEmpty())
        val addFavoriteResponse = market.addWatchlistSymbol(WatchlistSymbolParamsDto("BTC_USDT"))
        assertBodyless(addFavoriteResponse)
        assertEquals(200, addFavoriteResponse.code())
        val removeFavoriteResponse = market.removeWatchlistSymbol("BTC_USDT")
        assertBodyless(removeFavoriteResponse)
        assertEquals(200, removeFavoriteResponse.code())
        assertTrue(market.getSymbolCandles("BTC_USDT", "15m", 100).isNotEmpty())
        assertTrue(market.getMarketDetail("BTC_USDT", "15m", 96, 20, 30).candles.isNotEmpty())
        assertTrue(market.getSymbolOrderBook("BTC_USDT", 20).bids.isNotEmpty())
        assertTrue(market.getSymbolRecentTrades("BTC_USDT", 30).isNotEmpty())

        val spot = retrofit.create(SpotApi::class.java)
        val preview = spot.previewSpotOrder(
            PreviewSpotOrderParamsDto("BTC_USDT", TradingSideDto.BUY, SpotPreviewTypeDto.MARKET, quantity = "0.05000")
        )
        assertEquals("USDT", preview.feeAsset)
        assertTrue(spot.listUserSpotOrders(null, "OPEN").isNotEmpty())
        val order = spot.placeSpotOrder(
            key, PlaceSpotOrderParamsDto("BTC_USDT", TradingSideDto.BUY, SpotOrderTypeDto.LIMIT, price = "36478.1", quantity = "0.05000")
        )
        assertBodyless(spot.cancelAllSpotOrders("BTC_USDT"))
        assertBodyless(spot.cancelSpotOrderById(order.orderId))
        assertTrue(spot.listUserSpotTrades(null).isNotEmpty())

        val p2p = retrofit.create(P2PApi::class.java)
        val ads = p2p.listP2PAds("SELL", "USDT", "VND")
        assertTrue(ads.isNotEmpty())
        assertBodyless(p2p.createP2PAd(
            key, CreateP2PAdParamsDto(TradingSideDto.SELL, "USDT", "VND", "25450", "5000", "150000", "50000000")
        ))
        val escrow = p2p.createP2POrder(key, CreateP2POrderParamsDto(ads.first().adId, "100.00"))
        assertBodyless(p2p.markP2POrderPaid(escrow.p2pOrderId, MarkP2POrderPaidParamsDto()))
        assertBodyless(p2p.releaseP2PEscrow(key, escrow.p2pOrderId, ReleaseP2PEscrowParamsDto("5871")))
        assertBodyless(p2p.disputeP2POrder(escrow.p2pOrderId, DisputeP2POrderParamsDto("Sample dispute", emptyList())))

        val strategy = retrofit.create(StrategyApi::class.java)
        val strategies = strategy.listInvestmentStrategies(null)
        assertTrue(strategies.isNotEmpty())
        assertBodyless(strategy.subscribeInvestmentStrategy(key, strategies.first().id, SubscribeStrategyParamsDto("500.00", "5871")))

        val analytics = retrofit.create(AnalyticsApi::class.java)
        assertTrue(analytics.getAnalyticsMarketIndex("1Y").points.isNotEmpty())
        assertTrue(analytics.listAnalyticsArticles("ARTICLES", null, null).items.isNotEmpty())

        val notifications = retrofit.create(NotificationApi::class.java)
        val notificationList = notifications.listNotifications()
        assertEquals(notificationList.items.count { !it.isRead }, notificationList.unreadCount)
        assertBodyless(notifications.markNotificationRead(notificationList.items.first().id))

        assertEquals(
            listOf(
                200, 200, 200, 201, 200, 202, 201, 200,
                200, 200, 200, 200, 200, 200, 200, 200,
                200, 200, 201, 200, 200, 200,
                200, 201, 201, 200, 200, 200,
                200, 201, 200, 200, 200, 204
            ),
            statuses
        )
        assertEquals(0, fallbackCalls)
    }

    @Test
    fun `aggregate detail mock contains a consistent bounded crypto snapshot`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        val detail = market.getMarketDetail("BTC_USDT", "15m", 96, 20, 30)

        assertEquals("BTC_USDT", detail.symbol)
        assertEquals("36453.9", detail.lastPrice)
        assertEquals("0.1", detail.priceTickSize)
        assertEquals("19800000", detail.marketStats.circulatingSupply)
        assertEquals("21000000", detail.marketStats.maximumSupply)
        assertEquals(0, detail.candles.sumOf { it.volume.toBigDecimal() }.compareTo(detail.dailyBaseVolume.toBigDecimal()))
        assertTrue(detail.dailyQuoteVolume.toBigDecimal().signum() > 0)
        assertTrue("ORDER_BOOK" in detail.capabilities)
        assertTrue("RECENT_TRADES" in detail.capabilities)
        assertTrue(detail.canTrade)
        assertEquals(detail.lastPrice, detail.recentTrades.first().price)
        assertTrue(detail.recentTrades.all { it.executedAt <= detail.orderBook.snapshotAt })
        assertTrue(detail.orderBook.bids.isNotEmpty())
        assertTrue(detail.orderBook.asks.isNotEmpty())
        assertTrue(detail.recentTrades.size >= 7)
        assertEquals(detail.lastPrice, detail.candles.last().close)
    }

    @Test
    fun `instrument metadata follows the symbol profile`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        val btc = market.getMarketDetail("BTC_USDT", "15m", 96, 20, 30)
        val eth = market.getMarketDetail("ETH_USDT", "15m", 96, 20, 30)
        val apple = market.getMarketDetail("AAPL", "15m", 96, 20, 30)
        val forex = market.getMarketDetail("AUD_USD", "15m", 96, 20, 30)

        assertEquals("19800000", btc.marketStats.circulatingSupply)
        assertEquals("21000000", btc.marketStats.maximumSupply)
        assertTrue("VOLUME" in btc.capabilities)
        assertEquals("120200000", eth.marketStats.circulatingSupply)
        assertTrue(eth.marketStats.marketCap.isNotBlank())
        assertEquals("15000000000", apple.marketStats.sharesOutstanding)
        assertEquals("SHARES", apple.marketStats.supplyUnit)
        assertTrue("ORDER_BOOK" in apple.capabilities && "RECENT_TRADES" in apple.capabilities)
        assertTrue(forex.marketStats.marketCap.isBlank())
        assertTrue(forex.dailyBaseVolume.isBlank() && forex.dailyQuoteVolume.isBlank())
        assertTrue("ORDER_BOOK" !in forex.capabilities && "RECENT_TRADES" !in forex.capabilities)
    }

    @Test
    fun `range contract resolves calendar range and preserves aggregate history parity`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        val expected = mapOf(
            "1D" to ("15m" to 96),
            "5D" to ("1h" to 120),
            "1M" to ("1d" to 30),
            "3M" to ("1d" to 90),
            "YTD" to ("1w" to 50),
            "1Y" to ("1w" to 52),
            "5Y" to ("1mo" to 60),
            "ALL" to ("1mo" to 132),
        )

        expected.forEach { (range, intervalAndCount) ->
            val (interval, count) = intervalAndCount
            val detail = market.getMarketDetail("BTC_USDT", "15m", 1, 20, 30, range)
            val history = market.getSymbolCandles("BTC_USDT", "15m", 1, range)

            assertEquals(range, detail.coverage.range)
            assertEquals(interval, detail.coverage.interval)
            assertEquals(count, detail.candles.size)
            assertEquals(detail.candles, history)
            assertEquals(detail.asOf, detail.coverage.actualEnd)
            assertEquals(
                detail.candles.first().timestamp * 1000,
                java.time.Instant.parse(detail.coverage.actualStart).toEpochMilli(),
            )
            assertEquals("UTC", detail.coverage.timezone)
            assertEquals("OPEN_FIRST_HIGH_MAX_LOW_MIN_CLOSE_LAST_VOLUME_SUM", detail.coverage.aggregationPolicy)
            assertEquals("EXECUTED_BASE_QUANTITY", detail.coverage.volumeSemantics)
            assertTrue(detail.coverage.precedingObservation < detail.coverage.actualStart)
        }
    }

    @Test
    fun `btc chart generates repeatable candles for each range`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        for (range in listOf("1D", "5D", "1M", "3M", "YTD", "1Y", "5Y", "ALL")) {
            val detail = market.getMarketDetail("BTC_USDT", "15m", 1, 20, 30, range)
            assertEquals(detail.candles, market.getMarketDetail("BTC_USDT", "15m", 1, 20, 30, range).candles)
            assertEquals("Generated history last close for $range", detail.lastPrice, detail.candles.last().close)
            assertTrue("Generated history $range must contain both directions", detail.candles.hasBothDirections())
        }
    }

    @Test
    fun `hourly candles aggregate the same observations as quarter hours`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        for (symbol in listOf("BTC_USDT", "AAPL")) {
            val day = market.getMarketDetail(symbol, "15m", 96, 20, 30, "1D")
            val hourly = market.getSymbolCandles(symbol, "1h", 120, "5D")
            val byHour = hourly.filter { it.timestamp >= java.time.Instant.parse(day.asOf).epochSecond - 86400 }
            for (hour in byHour) {
                val parts = day.candles.filter { it.timestamp in hour.timestamp until hour.timestamp + 3600 }
                assertEquals(parts.first().open, hour.open)
                assertEquals(parts.last().close, hour.close)
                assertEquals(parts.maxOf { it.high.toBigDecimal() }, hour.high.toBigDecimal())
                assertEquals(parts.minOf { it.low.toBigDecimal() }, hour.low.toBigDecimal())
                assertEquals(0, parts.sumOf { it.volume.toBigDecimal() }.compareTo(hour.volume.toBigDecimal()))
            }
        }
    }

    @Test
    fun `aggregate detail mock omits unsupported centralized book for indices`() = runBlocking {
        val detail = retrofit.create(MarketApi::class.java)
            .getMarketDetail("SPX", "15m", 96, 20, 30)

        assertEquals("SPX", detail.symbol)
        assertTrue(!detail.canTrade)
        assertTrue("ORDER_BOOK" !in detail.capabilities)
        assertTrue("RECENT_TRADES" !in detail.capabilities)
        assertTrue(detail.orderBook.bids.isEmpty() && detail.orderBook.asks.isEmpty())
        assertTrue(detail.recentTrades.isEmpty())
        assertEquals("WEEKDAY_EXCHANGE", detail.coverage.sessionCalendar)
    }

    @Test
    fun `forex candle fixture stays on positive price scale and follows negative quote change`() = runBlocking {
        val detail = retrofit.create(MarketApi::class.java)
            .getMarketDetail("GBP_USD", "15m", 96, 20, 30)

        assertEquals("GBP_USD", detail.symbol)
        assertEquals("1.2698", detail.lastPrice)
        assertEquals("-0.0015", detail.change24HAmount)
        assertTrue(detail.candles.all { it.open.toBigDecimal() > java.math.BigDecimal.ZERO })
        assertTrue(detail.candles.all { it.low.toBigDecimal() > java.math.BigDecimal.ZERO })
        assertEquals(detail.lastPrice, detail.candles.last().close)
        assertTrue(detail.candles.hasBothDirections())
        val forexCloseRange = detail.candles.map { it.close.toBigDecimal() }
            .let { values -> values.maxOrNull()!! - values.minOrNull()!! }
        assertTrue(forexCloseRange < detail.lastPrice.toBigDecimal().multiply(java.math.BigDecimal("0.01")))
        assertTrue(detail.high24H.isNotBlank() && detail.low24H.isNotBlank())
        assertTrue(detail.dailyBaseVolume.isBlank() && detail.dailyQuoteVolume.isBlank())
        assertTrue("ORDER_BOOK" !in detail.capabilities && "RECENT_TRADES" !in detail.capabilities)
        assertEquals("WEEKDAY_24_5", detail.coverage.sessionCalendar)
    }

    @Test
    fun `filecoin detail uses its own turnover volume and token supply`() = runBlocking {
        val detail = retrofit.create(MarketApi::class.java)
            .getMarketDetail("FIL_USDT", "15m", 96, 20, 30)

        assertEquals("FIL_USDT", detail.symbol)
        assertEquals("5.48", detail.lastPrice)
        assertEquals(0, detail.candles.sumOf { it.volume.toBigDecimal() }.compareTo(detail.dailyBaseVolume.toBigDecimal()))
        assertTrue(detail.dailyQuoteVolume.toBigDecimal().signum() > 0)
        assertTrue(detail.marketStats.marketCap.isNotBlank())
        assertEquals("600000000", detail.marketStats.circulatingSupply)
        assertEquals("2000000000", detail.marketStats.maximumSupply)
        assertTrue(detail.orderBook.bids.isNotEmpty() && detail.orderBook.asks.isNotEmpty())
        assertEquals(detail.lastPrice, detail.candles.last().close)
        assertTrue(detail.candles.hasBothDirections())
        assertTrue(detail.recentTrades.all { it.instrumentId == detail.symbol })
    }

    @Test
    fun `positive index fixture keeps chart prices near its quote and unsupported tabs empty`() = runBlocking {
        val detail = retrofit.create(MarketApi::class.java)
            .getMarketDetail("SPX", "15m", 96, 20, 30)

        assertTrue(detail.candles.all { it.close.toBigDecimal() > java.math.BigDecimal.ZERO })
        assertEquals(detail.lastPrice, detail.candles.last().close)
        assertTrue(detail.candles.hasBothDirections())
        assertEquals("", detail.dailyBaseVolume)
        assertTrue(detail.orderBook.bids.isEmpty() && detail.orderBook.asks.isEmpty())
        assertTrue(detail.recentTrades.isEmpty())
    }

    private fun List<com.upper.trading.data.remote.dto.market.TradingSymbolCandleDto>.hasBothDirections(): Boolean {
        val changes = zipWithNext().map { (first, second) -> second.close.toBigDecimal() - first.close.toBigDecimal() }
        return changes.any { it > java.math.BigDecimal.ZERO } && changes.any { it < java.math.BigDecimal.ZERO }
    }

    @Test
    fun `normalized market responses are deterministic and coherent across catalog intervals`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        val catalog = market.listMarketTickers("ALL", null)
        assertTrue("Expected a non-empty instrument catalog", catalog.isNotEmpty())
        assertEquals("Instrument identifiers must be unique", catalog.size, catalog.map { it.symbol }.toSet().size)

        val ranges = listOf(
            "1m" to 120,
            "5m" to 120,
            "15m" to 96,
            "1h" to 120,
            "4h" to 120,
            "1d" to 30,
            "1d" to 90,
            "1w" to 50,
            "1w" to 52,
            "1mo" to 60,
            "1mo" to 132,
        )
        catalog.forEach { ticker ->
            ranges.forEach { (interval, count) ->
                val detail = market.getMarketDetail(ticker.symbol, interval, count, 20, 30)
                val history = market.getSymbolCandles(ticker.symbol, interval, count)

                assertEquals("${ticker.symbol} response identity", ticker.symbol, detail.symbol)
                assertEquals("${ticker.symbol} quote source", ticker.lastPrice, detail.lastPrice)
                assertEquals("Dataset version", MockMarketData.DATASET_VERSION, detail.datasetVersion)
                assertEquals("As-of equals book snapshot", detail.asOf, detail.orderBook.snapshotAt)
                assertEquals("${ticker.symbol} $interval aggregate/standalone candles", detail.candles, history)
                if (detail.coverage.range == "1D" && ticker.assetCategory == "STOCKS") {
                    assertEquals("1m", detail.coverage.interval)
                    assertTrue(detail.candles.size in 100..110)
                    assertEquals(ticker.high24H, detail.high24H)
                    assertEquals(ticker.low24H, detail.low24H)
                    assertEquals(ticker.volume24HQuote, detail.dailyQuoteVolume)
                } else {
                    assertTrue("${ticker.symbol} $interval candle count", detail.candles.size in 1..count)
                }
                assertEquals("${ticker.symbol} latest close", detail.lastPrice, detail.candles.last().close)
                assertTrue(
                    "${ticker.symbol} tick size must be positive",
                    detail.priceTickSize.toBigDecimal() > java.math.BigDecimal.ZERO,
                )
                assertTrue(
                    "${ticker.symbol} timestamps must be chronological",
                    detail.candles.zipWithNext().all { (a, b) -> a.timestamp < b.timestamp },
                )

                detail.candles.forEachIndexed { index, candle ->
                    val open = candle.open.toBigDecimal()
                    val high = candle.high.toBigDecimal()
                    val low = candle.low.toBigDecimal()
                    val close = candle.close.toBigDecimal()
                    assertTrue(
                        "${ticker.symbol} $interval candle $index: high must bound open/close",
                        high >= maxOf(open, close),
                    )
                    assertTrue(
                        "${ticker.symbol} $interval candle $index: low=$low must bound open=$open/close=$close",
                        low <= minOf(open, close),
                    )
                    assertTrue("${ticker.symbol} $interval candle $index: low must not exceed high", low <= high)
                    if ("VOLUME" in detail.capabilities) {
                        assertTrue(candle.volume.toBigDecimal().signum() > 0)
                    } else {
                        assertTrue(candle.volume.isBlank())
                    }
                }

                val baseVolume = detail.dailyBaseVolume.toBigDecimalOrNull()
                val quoteTurnover = detail.dailyQuoteVolume.toBigDecimalOrNull()
                if (baseVolume != null && quoteTurnover != null && baseVolume > java.math.BigDecimal.ZERO) {
                    val low = detail.low24H.toBigDecimal()
                    val high = detail.high24H.toBigDecimal()
                    assertTrue("${ticker.symbol} turnover lower bound", quoteTurnover >= low.multiply(baseVolume))
                    assertTrue("${ticker.symbol} turnover upper bound", quoteTurnover <= high.multiply(baseVolume))
                }
                assertTrue(
                    "${ticker.symbol} high/low must include last price",
                    detail.lastPrice.toBigDecimal() in detail.low24H.toBigDecimal()..detail.high24H.toBigDecimal(),
                )
                val changePercent = java.math.BigDecimal.valueOf(ticker.change24HPercent)
                val expectedChange = detail.lastPrice.toBigDecimal()
                    .multiply(changePercent)
                    .divide(
                        java.math.BigDecimal("100").add(changePercent),
                        detail.pricePrecision + 4,
                        java.math.RoundingMode.HALF_UP,
                    )
                    .setScale(detail.pricePrecision, java.math.RoundingMode.HALF_UP)
                assertEquals(
                    "${ticker.symbol} 24h absolute change",
                    expectedChange,
                    detail.change24HAmount.removePrefix("+").toBigDecimal(),
                )
                if (ticker.symbol == "BTC_USDT") {
                    val expectedMarketCap = detail.lastPrice.toBigDecimal()
                        .multiply(detail.marketStats.circulatingSupply.toBigDecimal())
                    assertEquals(
                        "BTC market cap uses compatible quote currency",
                        0,
                        expectedMarketCap.compareTo(detail.marketStats.marketCap.toBigDecimal()),
                    )
                    assertEquals("BTC market cap currency", "USDT", detail.marketStats.marketCapCurrency)
                }

                if ("ORDER_BOOK" in detail.capabilities) {
                    val tickSize = detail.priceTickSize.toBigDecimal()
                    assertTrue(
                        "${ticker.symbol} bids must be descending",
                        detail.orderBook.bids.zipWithNext().all { (a, b) -> a.price.toBigDecimal() > b.price.toBigDecimal() },
                    )
                    assertTrue(
                        "${ticker.symbol} asks must be ascending",
                        detail.orderBook.asks.zipWithNext().all { (a, b) -> a.price.toBigDecimal() < b.price.toBigDecimal() },
                    )
                    assertTrue(
                        "${ticker.symbol} normal snapshot must not cross",
                        detail.orderBook.bids.maxOf { it.price.toBigDecimal() } < detail.orderBook.asks.minOf { it.price.toBigDecimal() },
                    )
                    assertTrue(
                        "${ticker.symbol} order book prices must follow instrument tick metadata",
                        (detail.orderBook.bids + detail.orderBook.asks).all {
                            it.price.toBigDecimal().remainder(tickSize).compareTo(java.math.BigDecimal.ZERO) == 0
                        },
                    )
                    assertTrue(
                        "${ticker.symbol} active quantities must be positive",
                        (detail.orderBook.bids + detail.orderBook.asks).all {
                            it.quantity.toBigDecimal() > java.math.BigDecimal.ZERO
                        },
                    )
                    assertEquals("${ticker.symbol} bid prices must be unique", detail.orderBook.bids.size, detail.orderBook.bids.map { it.price }.toSet().size)
                    assertEquals("${ticker.symbol} ask prices must be unique", detail.orderBook.asks.size, detail.orderBook.asks.map { it.price }.toSet().size)
                } else {
                    assertTrue("${ticker.symbol} unsupported book must stay absent", detail.orderBook.bids.isEmpty() && detail.orderBook.asks.isEmpty())
                }
                if ("RECENT_TRADES" in detail.capabilities) {
                    assertTrue("${ticker.symbol} trades belong to instrument", detail.recentTrades.all { it.instrumentId == ticker.symbol })
                    assertEquals("${ticker.symbol} trade IDs must be stable/unique", detail.recentTrades.size, detail.recentTrades.map { it.tradeId }.toSet().size)
                    assertTrue("${ticker.symbol} trade times do not exceed snapshot", detail.recentTrades.all { it.executedAt <= detail.orderBook.snapshotAt })
                    assertTrue(
                        "${ticker.symbol} trades stay inside daily range",
                        detail.recentTrades.all {
                            it.price.toBigDecimal() in detail.low24H.toBigDecimal()..detail.high24H.toBigDecimal()
                        },
                    )
                } else {
                    assertTrue("${ticker.symbol} unsupported trades must stay absent", detail.recentTrades.isEmpty())
                }
            }
        }

        val instrumentA = catalog[0].symbol
        val instrumentB = catalog[1].symbol
        val instrumentC = catalog[2].symbol
        val firstA = market.getMarketDetail(instrumentA, "15m", 96, 20, 30)
        market.getMarketDetail(instrumentB, "15m", 96, 20, 30)
        market.getMarketDetail(instrumentC, "15m", 96, 20, 30)
        val secondA = market.getMarketDetail(instrumentA, "15m", 96, 20, 30)
        assertEquals("Interleaved requests must not contaminate instrument datasets", firstA, secondA)
    }

    @Test
    fun `unknown market instruments never fall back to BTC`() {
        val dispatcher = MarketSimulationDispatcher()
        listOf("detail", "candles", "orderbook", "trades").forEach { endpoint ->
            val request = Request.Builder()
                .url("https://mock.upper/api/v1/markets/symbols/UNKNOWN_SYMBOL/$endpoint")
                .get()
                .build()
            val result = dispatcher.dispatch(request)
            assertEquals("$endpoint must reject unknown instrument", 404, result?.statusCode)
            assertTrue(result?.jsonBody.orEmpty().contains("INSTRUMENT_NOT_FOUND"))
        }
    }

    @Test
    fun `aggregate detail defaults to the approved one day fifteen minute history`() {
        assertEquals(MockMarketData.INSTRUMENT_NOT_FOUND_JSON, MockMarketData.marketDetail(null, null, null, null, null))
        val response = MockMarketData.marketDetail("BTC_USDT", null, null, null, null)
        val detail = json.decodeFromString<TradingSymbolDetailDto>(response)

        assertEquals("BTC_USDT", detail.symbol)
        assertEquals(MockMarketData.DATASET_VERSION, detail.datasetVersion)
        assertEquals(detail.asOf, detail.toDomain().asOf)
        assertEquals(96, detail.candles.size)
        assertEquals(900L, detail.candles[1].timestamp - detail.candles[0].timestamp)
        assertEquals(detail.lastPrice, detail.candles.last().close)
    }

    @Test
    fun `market ticker mock supports categories and search through Retrofit`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        val crypto = market.listMarketTickers("CRYPTO", null)
        assertEquals(listOf("BTC", "ETH", "MATIC", "XMY", "XRP", "BCH", "DOGE", "LTC"), crypto.take(8).map { it.baseAsset })
        assertEquals(24, crypto.size)
        assertEquals(crypto.size, crypto.map { it.symbol }.distinct().size)
        assertTrue(crypto.all { it.id.isNotBlank() })
        assertEquals(crypto.size, crypto.map { it.id }.distinct().size)
        val all = market.listMarketTickers("ALL", " ")
        assertEquals(48, all.size)
        assertEquals(all.size, all.map { it.symbol }.distinct().size)
        assertTrue(all.all { it.id.isNotBlank() })
        assertEquals(all.size, all.map { it.id }.distinct().size)
        val assetCategoryes = listOf("CRYPTO", "STOCKS", "FOREX", "INDICES", "COMMODITIES")
        assertEquals(assetCategoryes, all.take(5).map { it.assetCategory })
        assertTrue(all.none { it.isFavorite })
        assetCategoryes.drop(1).forEach { category ->
            val tickers = market.listMarketTickers(category, null)
            assertEquals(6, tickers.size)
            assertTrue(tickers.all { it.assetCategory == category })
        }
        val favorites = market.listMarketTickers("FAVORITES", null)
        assertTrue(favorites.isEmpty())
        assertEquals(listOf("AAPL"), market.listMarketTickers("ALL", "apple").map { it.symbol })
        assertEquals(listOf("EUR_USD"), market.listMarketTickers("FOREX", "EUR/USD").map { it.symbol })
        assertEquals(listOf("ETH"), market.listMarketTickers("CRYPTO", "  eth_USDT ").map { it.baseAsset })
        assertEquals(listOf("BTC", "BCH"), market.listMarketTickers("ALL", "BITCOIN").map { it.baseAsset })
        assertTrue(market.listMarketTickers("FAVORITES", "bitcoin").isEmpty())
        assertTrue(market.listMarketTickers("FAVORITES", "Dogecoin").isEmpty())
        assertTrue(market.listMarketTickers("ALL", "no matching coin").isEmpty())
        assertTrue(statuses.all { it == 200 })
        assertEquals(0, fallbackCalls)
    }

    @Test
    fun `ticker mapping accepts legacy and future asset classes`() {
        val legacy = Json.decodeFromString<TradingSymbolTickerDto>("""{"id":"symbol-crypto-btc-usdt","symbol":"BTC_USDT"}""")
        val future = Json.decodeFromString<TradingSymbolTickerDto>("""{"id":"symbol-bonds-bond","symbol":"BOND","asset_category":"BONDS"}""")
        assertEquals(TradeTickerAssetCategory.CRYPTO, legacy.toDomain().assetCategory)
        assertEquals(TradeTickerAssetCategory.UNKNOWN, future.toDomain().assetCategory)
    }

    @Test
    fun `marking an item read returns status without changing its fixture`() = runBlocking {
        val notifications = retrofit.create(NotificationApi::class.java)
        val before = notifications.listNotifications()
        notifications.markNotificationRead(before.items.first().id)
        assertEquals(before, notifications.listNotifications())
    }

    @Test
    fun `turning off simulation passes the request to the next interceptor`() = runBlocking {
        NetworkConfig.isMockEnabled = false
        retrofit = NetworkModule.provideRetrofit(retrofit.callFactory() as OkHttpClient, json)
        assertEquals(0, retrofit.create(NotificationApi::class.java).listNotifications().unreadCount)
        assertEquals(1, fallbackCalls)
    }

    private fun assertBodyless(response: retrofit2.Response<Unit>) {
        assertTrue(response.isSuccessful)
        assertEquals(0L, response.raw().body?.contentLength() ?: 0L)
    }
}
