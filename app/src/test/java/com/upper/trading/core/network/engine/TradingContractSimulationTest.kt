package com.upper.trading.core.network.engine

import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.remote.api.AnalyticsApi
import com.upper.trading.data.remote.api.MarketApi
import com.upper.trading.data.remote.api.NotificationApi
import com.upper.trading.data.remote.api.P2PApi
import com.upper.trading.data.remote.api.SpotApi
import com.upper.trading.data.remote.api.StrategyApi
import com.upper.trading.data.remote.api.WalletApi
import com.upper.trading.data.remote.dto.market.TradingSideDto
import com.upper.trading.data.remote.dto.market.TickerItemDto
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.domain.model.TradeTickerAssetClass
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
        assertTrue(market.listMarketTickers("FAVORITES", null).all { it.isFavorite })
        assertBodyless(market.addWatchlistSymbol(WatchlistSymbolParamsDto("BTC_USDT")))
        assertBodyless(market.removeWatchlistSymbol("BTC_USDT"))
        assertTrue(market.getSymbolCandles("BTC_USDT", "15m", 100).isNotEmpty())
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
                200, 200, 201, 204, 200, 200, 200,
                200, 200, 201, 200, 200, 200,
                200, 201, 201, 200, 200, 200,
                200, 201, 200, 200, 200, 204
            ),
            statuses
        )
        assertEquals(0, fallbackCalls)
    }

    @Test
    fun `market ticker mock supports categories and search through Retrofit`() = runBlocking {
        val market = retrofit.create(MarketApi::class.java)
        val crypto = market.listMarketTickers("CRYPTO", null)
        assertEquals(listOf("BTC", "ETH", "MATIC", "XMY", "XRP", "BCH", "DOGE", "LTC"), crypto.take(8).map { it.baseAsset })
        assertEquals(24, crypto.size)
        assertEquals(crypto.size, crypto.map { it.symbol }.distinct().size)
        val all = market.listMarketTickers("ALL", " ")
        assertEquals(48, all.size)
        assertEquals(all.size, all.map { it.symbol }.distinct().size)
        val assetClasses = listOf("CRYPTO", "STOCKS", "FOREX", "INDICES", "COMMODITIES")
        assertEquals(assetClasses, all.take(5).map { it.assetClass })
        assetClasses.drop(1).forEach { category ->
            val tickers = market.listMarketTickers(category, null)
            assertEquals(6, tickers.size)
            assertTrue(tickers.all { it.assetClass == category })
        }
        val favorites = market.listMarketTickers("FAVORITES", null)
        assertEquals(16, favorites.size)
        assertEquals(all.filter { it.isFavorite }, favorites)
        assertEquals(assetClasses.toSet(), favorites.map { it.assetClass }.toSet())
        assertEquals(listOf("AAPL"), market.listMarketTickers("ALL", "apple").map { it.symbol })
        assertEquals(listOf("EUR_USD"), market.listMarketTickers("FOREX", "EUR/USD").map { it.symbol })
        assertEquals(listOf("ETH"), market.listMarketTickers("CRYPTO", "  eth_USDT ").map { it.baseAsset })
        assertEquals(listOf("BTC", "BCH"), market.listMarketTickers("ALL", "BITCOIN").map { it.baseAsset })
        assertEquals(listOf("BTC"), market.listMarketTickers("FAVORITES", "bitcoin").map { it.baseAsset })
        assertTrue(market.listMarketTickers("FAVORITES", "Dogecoin").isEmpty())
        assertTrue(market.listMarketTickers("ALL", "no matching coin").isEmpty())
        assertTrue(statuses.all { it == 200 })
        assertEquals(0, fallbackCalls)
    }

    @Test
    fun `ticker mapping accepts legacy and future asset classes`() {
        val legacy = Json.decodeFromString<TickerItemDto>("""{"symbol":"BTC_USDT"}""")
        val future = Json.decodeFromString<TickerItemDto>("""{"symbol":"BOND","asset_class":"BONDS"}""")
        assertEquals(TradeTickerAssetClass.CRYPTO, legacy.toDomain().assetClass)
        assertEquals(TradeTickerAssetClass.UNKNOWN, future.toDomain().assetClass)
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
