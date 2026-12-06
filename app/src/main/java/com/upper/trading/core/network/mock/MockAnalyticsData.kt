package com.upper.trading.core.network.mock

internal object MockAnalyticsData {

    val GET_ANALYTICS_MARKET_INDEX = """
        {
          "article_name": "Crypto Composite Index",
          "current_value_display": "₽92,2925",
          "change_percent": 0.28,
          "points": [
            {
              "month_label": "Aug",
              "value": 88.5
            },
            {
              "month_label": "Sep",
              "value": 87.2
            },
            {
              "month_label": "Oct",
              "value": 90.1
            },
            {
              "month_label": "Nov",
              "value": 90.9
            },
            {
              "month_label": "Dec",
              "value": 92.29
            }
          ]
        }
    """.trimIndent()

    val LIST_ANALYTICS_ARTICLES = """
        {
          "items": [
            {
              "id": "00000000-0000-0000-0000-0000000002bd",
              "category": "ARTICLES",
              "title": "A smart end to the week and deals are here today",
              "summary": "Many traders, wanting to enter the market at the best price, use different methods.",
              "cover_icon": "DOLLAR_SIGN",
              "is_highlighted": true,
              "author": {
                "name": "John Johnson",
                "avatar_url": "https://example.com/demo-author.png"
              },
              "published_at": "2023-10-20T09:22:00Z"
            },
            {
              "id": "00000000-0000-0000-0000-0000000002be",
              "category": "ARTICLES",
              "title": "What moves the crypto market?",
              "summary": "Many traders, wanting to enter the market at the best price, use different methods.",
              "cover_icon": "DOLLAR_SIGN",
              "is_highlighted": false,
              "author": {
                "name": "John Johnson",
                "avatar_url": "https://example.com/demo-author.png"
              },
              "published_at": "2023-10-20T09:22:00Z"
            }
          ],
          "next_cursor": "mock-articles-page-2"
        }
    """.trimIndent()

    val LIST_ANALYTICS_NEWS = """
        {
          "items": [
            {
              "id": "00000000-0000-0000-0000-0000000002bf",
              "category": "NEWS",
              "title": "Bitcoin weekly update",
              "summary": "Many traders, wanting to enter the market at the best price, use different methods.",
              "cover_icon": "NEWS",
              "is_highlighted": true,
              "author": {
                "name": "John Johnson",
                "avatar_url": "https://example.com/demo-author.png"
              },
              "published_at": "2023-10-20T09:22:00Z"
            }
          ]
        }
    """.trimIndent()

    val LIST_ANALYTICS_ARTICLE_PAGE_TWO = """
        {
          "items": [
            {
              "id": "00000000-0000-0000-0000-0000000002c0",
              "category": "ARTICLES",
              "title": "Understanding market liquidity",
              "summary": "Many traders, wanting to enter the market at the best price, use different methods.",
              "cover_icon": "DOLLAR_SIGN",
              "is_highlighted": false,
              "author": {
                "name": "John Johnson",
                "avatar_url": "https://example.com/demo-author.png"
              },
              "published_at": "2023-10-20T09:22:00Z"
            }
          ]
        }
    """.trimIndent()
}
