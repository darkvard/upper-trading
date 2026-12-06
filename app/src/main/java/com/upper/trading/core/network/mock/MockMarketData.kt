package com.upper.trading.core.network.mock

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

    val LIST_MARKET_TICKERS = """
        [
          {
            "symbol": "BTC_USDT",
            "base_asset": "BTC",
            "base_name": "Bitcoin",
            "quote_asset": "USDT",
            "last_price": "36478.10",
            "local_fiat_display": "₽ 3 425 524,0",
            "change_24h_percent": 3.25,
            "high_24h": "36800.00",
            "low_24h": "35100.00",
            "volume_24h_quote": "145210900.50",
            "is_hot": true,
            "is_favorite": true
          },
          {
            "symbol": "ETH_USDT",
            "base_asset": "ETH",
            "base_name": "Ethereum",
            "quote_asset": "USDT",
            "last_price": "2124.30",
            "local_fiat_display": "₽ 3 425 524,0",
            "change_24h_percent": -0.85,
            "high_24h": "2150.00",
            "low_24h": "2080.00",
            "volume_24h_quote": "145210900.50",
            "is_hot": false,
            "is_favorite": false
          }
        ]
    """.trimIndent()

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

    val LIST_FAVORITE_TICKERS = """
        [
          {
            "symbol": "BTC_USDT",
            "base_asset": "BTC",
            "base_name": "Bitcoin",
            "quote_asset": "USDT",
            "last_price": "36478.10",
            "local_fiat_display": "₽ 3 425 524,0",
            "change_24h_percent": 3.25,
            "high_24h": "36800.00",
            "low_24h": "35100.00",
            "volume_24h_quote": "145210900.50",
            "is_hot": true,
            "is_favorite": true
          }
        ]
    """.trimIndent()
}
