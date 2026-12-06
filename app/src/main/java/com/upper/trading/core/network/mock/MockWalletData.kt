package com.upper.trading.core.network.mock

internal object MockWalletData {

    val GET_PORTFOLIO_OVERVIEW = """
        {
          "total_balance_usd": "2412423.80",
          "change_24h_usd": "+15420.50",
          "change_24h_percent": 0.64,
          "statistics_chart": [
            {
              "timestamp": 1736640000,
              "date_label": "12 Jan",
              "value_usd": "2384010.60"
            },
            {
              "timestamp": 1736726400,
              "date_label": "13 Jan",
              "value_usd": "2387831.20"
            },
            {
              "timestamp": 1736812800,
              "date_label": "14 Jan",
              "value_usd": "2390200.80"
            },
            {
              "timestamp": 1736899200,
              "date_label": "15 Jan",
              "value_usd": "2412423.80"
            }
          ],
          "crypto_allocation": {
            "total_usd": "2400000.00",
            "portfolio_share_percent": 99.4,
            "top_assets": [
              "USDT",
              "BTC",
              "ETH",
              "BNB"
            ]
          },
          "nft_allocation": {
            "total_usd": "1440.20",
            "portfolio_share_percent": 0.6
          },
          "blockchain_networks": {
            "total_networks_count": 3,
            "items": [
              {
                "network_name": "Ethereum",
                "share_percent": 42.5,
                "color_hex": "#10B981"
              },
              {
                "network_name": "Bitcoin",
                "share_percent": 32.5,
                "color_hex": "#F59E0B"
              },
              {
                "network_name": "Solana",
                "share_percent": 25.0,
                "color_hex": "#6366F1"
              }
            ]
          }
        }
    """.trimIndent()

    val LIST_WALLET_BALANCES = """
        [
          {
            "asset": "USDT",
            "name": "Tether",
            "available_balance": "12000.00",
            "locked_balance": "0.00",
            "total_balance": "12000.00",
            "usd_valuation": "12000.00",
            "avg_buy_price_usdt": "1.00",
            "unrealized_pnl_usd": "0.00"
          },
          {
            "asset": "BTC",
            "name": "Bitcoin",
            "available_balance": "12.50000000",
            "locked_balance": "0.50000000",
            "total_balance": "13.00000000",
            "usd_valuation": "474215.30",
            "avg_buy_price_usdt": "31200.00",
            "unrealized_pnl_usd": "+68615.30"
          },
          {
            "asset": "ETH",
            "name": "Ethereum",
            "available_balance": "8.00",
            "locked_balance": "0.00",
            "total_balance": "8.00",
            "usd_valuation": "16994.40",
            "avg_buy_price_usdt": "1650.00",
            "unrealized_pnl_usd": "3794.40"
          }
        ]
    """.trimIndent()

    val GET_SINGLE_ASSET_BALANCE = """
        {
          "asset": "USDT",
          "name": "Tether",
          "available_balance": "12000.00",
          "locked_balance": "0.00",
          "total_balance": "12000.00",
          "usd_valuation": "12000.00",
          "avg_buy_price_usdt": "1.00",
          "unrealized_pnl_usd": "0.00"
        }
    """.trimIndent()

    val GET_CRYPTO_DEPOSIT_ADDRESS = """
        {
          "asset": "USDT",
          "network": "TRC20",
          "address": "MOCK-DEPOSIT-TRC20-USDT",
          "memo": null
        }
    """.trimIndent()

    val LIST_LEDGER_ENTRIES = """
        {
          "items": [
            {
              "id": "00000000-0000-0000-0000-000000000065",
              "transaction_id": "00000000-0000-0000-0000-0000000000c9",
              "asset": "USDT",
              "entry_type": "DEPOSIT",
              "amount": "500.00",
              "balance_after": "12000.00",
              "reference_id": "DEMO-DEPOSIT",
              "created_at": "2025-01-15T12:00:00Z"
            },
            {
              "id": "00000000-0000-0000-0000-000000000066",
              "transaction_id": "00000000-0000-0000-0000-0000000000ca",
              "asset": "USDT",
              "entry_type": "INTERNAL_TRANSFER",
              "amount": "-250.00",
              "balance_after": "11500.00",
              "reference_id": "DEMO-TRANSFER",
              "created_at": "2025-01-14T12:00:00Z"
            }
          ]
        }
    """.trimIndent()

    val GET_BTC_BALANCE = """
        {
          "asset": "BTC",
          "name": "Bitcoin",
          "available_balance": "12.50000000",
          "locked_balance": "0.50000000",
          "total_balance": "13.00000000",
          "usd_valuation": "474215.30",
          "avg_buy_price_usdt": "31200.00",
          "unrealized_pnl_usd": "+68615.30"
        }
    """.trimIndent()

    val GET_ETH_BALANCE = """
        {
          "asset": "ETH",
          "name": "Ethereum",
          "available_balance": "8.00",
          "locked_balance": "0.00",
          "total_balance": "8.00",
          "usd_valuation": "16994.40",
          "avg_buy_price_usdt": "1650.00",
          "unrealized_pnl_usd": "3794.40"
        }
    """.trimIndent()
}
