package com.upper.trading.core.network.mock

import com.upper.trading.data.remote.dto.market.TickerItemDto
import com.upper.trading.domain.model.TickerAssetClass
import com.upper.trading.domain.model.TickerCategory
import kotlinx.serialization.json.Json

internal object MockMarketData {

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

    private val cryptoTickers = listOf(
        ticker("BTC", "Bitcoin", "36478.10", "₽ 3 425 524,0", 3.25, "36800.00", "35100.00", "145210900.50",
            isHot = true, isFavorite = true),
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
            isHot = true, isFavorite = true),
        ticker("ADA", "Cardano", "0.4380", "₽ 41,17", -2.53, "0.4687", "0.4117", "1692580.00",
            isFavorite = true),
        ticker("AVAX", "Avalanche", "35.10", "₽ 3 299,40", 1.04, "37.56", "32.99", "2538870.00",
            isFavorite = true),
        ticker("DOT", "Polkadot", "6.52", "₽ 612,88", -0.74, "6.98", "6.13", "3385160.00",
            isFavorite = true),
        ticker("LINK", "Chainlink", "14.28", "₽ 1 342,32", 2.09, "15.28", "13.42", "4231450.00",
            isFavorite = true),
        ticker("UNI", "Uniswap", "7.80", "₽ 733,20", 0.0, "8.35", "7.33", "5077740.00",
            isFavorite = true),
        ticker("ATOM", "Cosmos", "8.10", "₽ 761,40", -1.60, "8.67", "7.61", "5924030.00",
            isFavorite = true),
        ticker("NEAR", "NEAR Protocol", "5.27", "₽ 495,38", 8.20, "5.64", "4.95", "6770320.00",
            isHot = true, isFavorite = true),
        ticker("XLM", "Stellar", "0.1092", "₽ 10,26", -0.61, "0.1168", "0.1026", "7616610.00",
            isFavorite = true),
        ticker("TRX", "TRON", "0.1135", "₽ 10,67", 0.63, "0.1214", "0.1067", "8462900.00",
            isFavorite = true),
        ticker("BNB", "BNB", "578.40", "₽ 54 369,60", -0.34, "618.89", "543.70", "9309190.00",
            isFavorite = true),
        ticker("ICP", "Internet Computer", "12.40", "₽ 1 165,60", 3.41, "13.27", "11.66", "10155480.00",
            isHot = true),
        ticker("HBAR", "Hedera", "0.0846", "₽ 7,95", 0.0, "0.0905", "0.0795", "11001770.00"),
        ticker("FIL", "Filecoin", "5.48", "₽ 515,12", -3.16, "5.86", "5.15", "11848060.00"),
        ticker("ALGO", "Algorand", "0.1739", "₽ 16,35", 1.29, "0.1861", "0.1635", "12694350.00"),
        ticker("AAVE", "Aave", "105.18", "₽ 9 886,92", -1.08, "112.54", "98.87", "13540640.00"),
    )

    private val stockTickers = listOf(
        instrument("AAPL", "Apple", TickerAssetClass.STOCKS, "188.42", 1.18, favorite = true),
        instrument("MSFT", "Microsoft", TickerAssetClass.STOCKS, "413.70", -0.42),
        instrument("NVDA", "NVIDIA", TickerAssetClass.STOCKS, "126.54", 3.72, hot = true),
        instrument("AMZN", "Amazon", TickerAssetClass.STOCKS, "184.25", 0.55),
        instrument("TSLA", "Tesla", TickerAssetClass.STOCKS, "176.76", -2.25),
        instrument("GOOGL", "Alphabet", TickerAssetClass.STOCKS, "163.00", 0.0),
    )

    private val forexTickers = listOf(
        instrument("EUR/USD", "Euro / US Dollar", TickerAssetClass.FOREX, "1.0862", 0.21, favorite = true),
        instrument("GBP/USD", "British Pound / US Dollar", TickerAssetClass.FOREX, "1.2698", -0.12),
        instrument("USD/JPY", "US Dollar / Japanese Yen", TickerAssetClass.FOREX, "151.24", 0.32, quote = "JPY", hot = true),
        instrument("AUD/USD", "Australian Dollar / US Dollar", TickerAssetClass.FOREX, "0.6647", 0.0),
        instrument("USD/CHF", "US Dollar / Swiss Franc", TickerAssetClass.FOREX, "0.8889", -0.19, quote = "CHF"),
        instrument("USD/CAD", "US Dollar / Canadian Dollar", TickerAssetClass.FOREX, "1.3588", 0.15, quote = "CAD"),
    )

    private val indexTickers = listOf(
        instrument("SPX", "S&P 500", TickerAssetClass.INDICES, "5218.19", 0.48, quote = "", favorite = true),
        instrument("NDX", "Nasdaq 100", TickerAssetClass.INDICES, "18382.24", 0.86, quote = "", hot = true),
        instrument("DJI", "Dow Jones Industrial Average", TickerAssetClass.INDICES, "39160.42", -0.21, quote = ""),
        instrument("DAX", "DAX 40", TickerAssetClass.INDICES, "18491.15", 0.0, quote = ""),
        instrument("FTSE", "FTSE 100", TickerAssetClass.INDICES, "8027.20", -0.15, quote = ""),
        instrument("N225", "Nikkei 225", TickerAssetClass.INDICES, "39587.11", 1.04, quote = ""),
    )

    private val commodityTickers = listOf(
        instrument("XAU/USD", "Gold", TickerAssetClass.COMMODITIES, "2329.10", 0.76, favorite = true),
        instrument("XAG/USD", "Silver", TickerAssetClass.COMMODITIES, "28.53", -0.34),
        instrument("WTI", "West Texas Intermediate", TickerAssetClass.COMMODITIES, "81.26", 1.47, hot = true),
        instrument("BRENT", "Brent Crude", TickerAssetClass.COMMODITIES, "85.53", 1.05),
        instrument("NG", "Natural Gas", TickerAssetClass.COMMODITIES, "2.31", -1.88),
        instrument("XCU/USD", "Copper", TickerAssetClass.COMMODITIES, "4.21", 0.0),
    )

    private val categoryTickers = mapOf(
        TickerCategory.CRYPTO to cryptoTickers,
        TickerCategory.STOCKS to stockTickers,
        TickerCategory.FOREX to forexTickers,
        TickerCategory.INDICES to indexTickers,
        TickerCategory.COMMODITIES to commodityTickers,
    )

    private val allTickers = buildList {
        val groups = categoryTickers.values
        for (index in 0 until groups.maxOf { it.size }) {
            groups.forEach { group -> group.getOrNull(index)?.let { add(it) } }
        }
    }

    fun listMarketTickers(category: String?, search: String?): String {
        val tickers = when (category) {
            null, "", TickerCategory.ALL.name -> allTickers
            TickerCategory.FAVORITES.name -> allTickers.filter { it.isFavorite }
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
        return tickerJson.encodeToString(results)
    }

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
        isFavorite: Boolean = false,
    ) = TickerItemDto(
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
        isFavorite = isFavorite,
        assetClass = TickerAssetClass.CRYPTO.name,
    )

    private fun instrument(
        code: String,
        name: String,
        assetClass: TickerAssetClass,
        price: String,
        change: Double,
        quote: String = "USD",
        favorite: Boolean = false,
        hot: Boolean = false,
    ) = TickerItemDto(
        symbol = code.replace('/', '_'),
        baseAsset = code,
        baseName = name,
        quoteAsset = quote,
        lastPrice = price,
        change24HPercent = change,
        isHot = hot,
        isFavorite = favorite,
        assetClass = assetClass.name,
    )

    val GET_SYMBOL_CANDLES = """
        [
          {
            "timestamp": 1736938800,
            "open": "36155",
            "high": "36205",
            "low": "36125",
            "close": "36175",
            "volume": "124.52"
          },
          {
            "timestamp": 1736939700,
            "open": "36220",
            "high": "36270",
            "low": "36190",
            "close": "36240",
            "volume": "124.52"
          },
          {
            "timestamp": 1736940600,
            "open": "36130",
            "high": "36180",
            "low": "36100",
            "close": "36150",
            "volume": "124.52"
          },
          {
            "timestamp": 1736941500,
            "open": "36290",
            "high": "36340",
            "low": "36260",
            "close": "36310",
            "volume": "124.52"
          },
          {
            "timestamp": 1736942400,
            "open": "36450",
            "high": "36500",
            "low": "36420",
            "close": "36470",
            "volume": "124.52"
          }
        ]
    """.trimIndent()

    val GET_SYMBOL_ORDER_BOOK = """
        {
          "symbol": "BTC_USDT",
          "last_update_id": 9481024,
          "last_price": "36453.9",
          "price_direction": "UP",
          "local_fiat_display": "₽ 3 425 524,0",
          "asks": [
            {
              "price": "36454.0",
              "quantity": "0.065",
              "total": "2369.51",
              "depth_ratio": 0.3
            },
            {
              "price": "36454.1",
              "quantity": "0.075",
              "total": "2734.0575",
              "depth_ratio": 0.65
            },
            {
              "price": "36454.2",
              "quantity": "0.065",
              "total": "2369.523",
              "depth_ratio": 1.0
            }
          ],
          "bids": [
            {
              "price": "36453.8",
              "quantity": "0.06",
              "total": "2187.228",
              "depth_ratio": 0.25
            },
            {
              "price": "36453.7",
              "quantity": "0.09",
              "total": "3280.833",
              "depth_ratio": 0.65
            },
            {
              "price": "36453.6",
              "quantity": "0.1",
              "total": "3645.36",
              "depth_ratio": 1.0
            }
          ]
        }
    """.trimIndent()

    val GET_SYMBOL_RECENT_TRADES = """
        [
          {
            "trade_id": "DEMO-TRADE-100",
            "price": "36461.5",
            "quantity": "0.067",
            "total": "2442.9205",
            "taker_side": "BUY",
            "executed_at": "2025-01-15T12:00:00Z"
          },
          {
            "trade_id": "DEMO-TRADE-101",
            "price": "36461.5",
            "quantity": "0.067",
            "total": "2442.9205",
            "taker_side": "SELL",
            "executed_at": "2025-01-15T12:00:00Z"
          }
        ]
    """.trimIndent()
}
