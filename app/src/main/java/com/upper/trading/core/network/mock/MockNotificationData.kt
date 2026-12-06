package com.upper.trading.core.network.mock

internal object MockNotificationData {

    val LIST_NOTIFICATIONS = """
        {
          "unread_count": 3,
          "items": [
            {
              "id": "00000000-0000-0000-0000-000000000321",
              "title": "Order Filled: Buy 0.05 BTC",
              "body": "Your limit order was filled at 36,478.1 USDT.",
              "type": "ORDER_FILLED",
              "is_read": false,
              "created_at": "2025-01-15T12:00:00Z"
            },
            {
              "id": "00000000-0000-0000-0000-000000000322",
              "title": "P2P update",
              "body": "Your sample order is waiting for payment",
              "type": "P2P_UPDATE",
              "is_read": false,
              "created_at": "2025-01-15T12:00:00Z"
            },
            {
              "id": "00000000-0000-0000-0000-000000000323",
              "title": "Price alert",
              "body": "BTC reached the sample price target",
              "type": "PRICE_ALERT",
              "is_read": false,
              "created_at": "2025-01-15T12:00:00Z"
            },
            {
              "id": "00000000-0000-0000-0000-000000000324",
              "title": "Identity verification",
              "body": "Your sample identity check is complete",
              "type": "KYC_STATUS",
              "is_read": true,
              "created_at": "2025-01-15T12:00:00Z"
            }
          ]
        }
    """.trimIndent()
}
