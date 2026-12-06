package com.upper.trading.core.network.mock

internal object MockStrategyData {

    val LIST_INVESTMENT_STRATEGIES = """
        [
          {
            "id": "00000000-0000-0000-0000-000000000259",
            "title": "Stable portfolio (60/40)",
            "subtitle": "This is a classic strategy that is designed to insure a portfolio...",
            "author": "Ray Dalio / All-Weather",
            "historical_apy_percent": 14.8,
            "risk_score": 3,
            "allocation_breakdown": [
              {
                "asset": "BTC",
                "weight_percent": 60.0
              },
              {
                "asset": "USDT",
                "weight_percent": 40.0
              }
            ]
          },
          {
            "id": "00000000-0000-0000-0000-00000000025a",
            "title": "Buy & Hold",
            "subtitle": "Long-term exposure to BTC and ETH",
            "author": "Ray Dalio / All-Weather",
            "historical_apy_percent": 14.8,
            "risk_score": 6,
            "allocation_breakdown": [
              {
                "asset": "BTC",
                "weight_percent": 70.0
              },
              {
                "asset": "ETH",
                "weight_percent": 30.0
              }
            ]
          }
        ]
    """.trimIndent()
}
