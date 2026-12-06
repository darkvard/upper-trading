package com.upper.trading.core.network.mock

internal object MockSpotData {

    val PREVIEW_SPOT_ORDER = """
        {
          "estimated_quote_total": "1823.905",
          "approximate_local_fiat_cost": "2 561 930.0 ₽",
          "estimated_fee": "1.823905",
          "fee_asset": "USDT",
          "max_buy_or_sell_qty": "0.27413"
        }
    """.trimIndent()

    val LIST_USER_SPOT_ORDERS = """
        [
          {
            "order_id": "00000000-0000-0000-0000-00000000012d",
            "symbol": "BTC_USDT",
            "side": "BUY",
            "type": "LIMIT",
            "price": "36478.1",
            "quantity": "0.05000",
            "filled_quantity": "0",
            "quote_spent": "0",
            "status": "OPEN",
            "created_at": "2025-01-15T12:00:00Z"
          }
        ]
    """.trimIndent()

    val PLACE_SPOT_ORDER = """
        {
          "order_id": "00000000-0000-0000-0000-00000000012d",
          "symbol": "BTC_USDT",
          "side": "BUY",
          "type": "LIMIT",
          "price": "36478.1",
          "quantity": "0.05000",
          "filled_quantity": "0",
          "quote_spent": "0",
          "status": "OPEN",
          "created_at": "2025-01-15T12:00:00Z"
        }
    """.trimIndent()

    val LIST_USER_SPOT_TRADES = """
        [
          {
            "trade_id": "00000000-0000-0000-0000-000000000130",
            "order_id": "00000000-0000-0000-0000-00000000012e",
            "symbol": "BTC_USDT",
            "side": "BUY",
            "price": "36461.5",
            "quantity": "0.05000",
            "fee": "0.00005",
            "fee_asset": "BTC",
            "executed_at": "2025-01-15T12:00:00Z"
          }
        ]
    """.trimIndent()

    val LIST_SPOT_ORDER_HISTORY = """
        [
          {
            "order_id": "00000000-0000-0000-0000-00000000012e",
            "symbol": "BTC_USDT",
            "side": "BUY",
            "type": "LIMIT",
            "price": "36478.1",
            "quantity": "0.05000",
            "filled_quantity": "0.05000",
            "quote_spent": "1823.75",
            "status": "FILLED",
            "created_at": "2025-01-15T12:00:00Z",
            "avg_execution_price": "36475.0"
          }
        ]
    """.trimIndent()
}
