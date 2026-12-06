package com.upper.trading.core.network.mock

internal object MockP2PData {

    val LIST_P2_PADS = """
        [
          {
            "ad_id": "00000000-0000-0000-0000-0000000001f5",
            "merchant": {
              "user_id": "00000000-0000-0000-0000-000000000064",
              "username": "CryptoKing_VN",
              "completed_orders_30d": 412,
              "completion_rate_percent": 99.4
            },
            "side": "SELL",
            "crypto_asset": "USDT",
            "fiat_currency": "VND",
            "unit_price": "25450",
            "available_crypto": "5000.00",
            "min_order_fiat": "150000",
            "max_order_fiat": "50000000",
            "payment_methods": [
              "BANK_TRANSFER",
              "TECHCOMBANK"
            ]
          },
          {
            "ad_id": "00000000-0000-0000-0000-0000000001f6",
            "merchant": {
              "user_id": "00000000-0000-0000-0000-0000000001f7",
              "username": "DemoMerchantVN",
              "completed_orders_30d": 412,
              "completion_rate_percent": 99.4
            },
            "side": "SELL",
            "crypto_asset": "USDT",
            "fiat_currency": "VND",
            "unit_price": "25450",
            "available_crypto": "5000.00",
            "min_order_fiat": "150000",
            "max_order_fiat": "50000000",
            "payment_methods": [
              "BANK_TRANSFER",
              "TECHCOMBANK"
            ]
          }
        ]
    """.trimIndent()

    val CREATE_P2_PORDER = """
        {
          "p2p_order_id": "00000000-0000-0000-0000-0000000001f8",
          "ad_id": "00000000-0000-0000-0000-0000000001f5",
          "status": "ESCROW_LOCKED",
          "crypto_asset": "USDT",
          "crypto_amount": "100.00",
          "fiat_currency": "VND",
          "fiat_amount": "2545000",
          "seller_bank_info": {
            "bank_name": "Techcombank",
            "account_number": "1903456789012",
            "account_holder": "NGUYEN VAN A",
            "transfer_memo": "P2P948102"
          },
          "payment_deadline": "2025-01-15T12:15:00Z"
        }
    """.trimIndent()

    val LIST_BUY_P2_PADS = """
        [
          {
            "ad_id": "00000000-0000-0000-0000-0000000001f9",
            "merchant": {
              "user_id": "00000000-0000-0000-0000-000000000064",
              "username": "CryptoKing_VN",
              "completed_orders_30d": 412,
              "completion_rate_percent": 99.4
            },
            "side": "BUY",
            "crypto_asset": "USDT",
            "fiat_currency": "VND",
            "unit_price": "25300",
            "available_crypto": "5000.00",
            "min_order_fiat": "150000",
            "max_order_fiat": "50000000",
            "payment_methods": [
              "BANK_TRANSFER",
              "TECHCOMBANK"
            ]
          }
        ]
    """.trimIndent()
}
