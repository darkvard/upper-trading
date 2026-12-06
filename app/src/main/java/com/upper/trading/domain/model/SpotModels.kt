package com.upper.trading.domain.model

data class PreviewSpotOrderParams(
    val symbol: String,
    val side: TradingSide,
    val type: SpotPreviewType,
    val price: String? = null,
    val quantity: String,
)

data class SpotOrderPreview(
    val estimatedQuoteTotal: String = "",
    val approximateLocalFiatCost: String = "",
    val estimatedFee: String = "",
    val feeAsset: String = "",
    val maxBuyOrSellQty: String = "",
)

data class SpotOrderItem(
    val orderId: String = "",
    val symbol: String = "",
    val side: TradingSide,
    val type: SpotOrderType,
    val price: String = "",
    val avgExecutionPrice: String? = null,
    val quantity: String = "",
    val filledQuantity: String = "",
    val quoteSpent: String = "",
    val status: SpotOrderStatus,
    val createdAt: String = "",
)

data class PlaceSpotOrderParams(
    val symbol: String,
    val side: TradingSide,
    val type: SpotOrderType,
    val timeInForce: SpotTimeInForce = SpotTimeInForce.GTC,
    val price: String? = null,
    val stopPrice: String? = null,
    val quantity: String,
)

data class SpotTrade(
    val tradeId: String = "",
    val orderId: String = "",
    val symbol: String = "",
    val side: TradingSide,
    val price: String = "",
    val quantity: String = "",
    val fee: String = "",
    val feeAsset: String = "",
    val executedAt: String = "",
)

enum class SpotPreviewType {
    LIMIT,
    MARKET,
}

enum class SpotOrderFilter {
    OPEN,
    HISTORY,
}

enum class SpotOrderType {
    LIMIT,
    MARKET,
    STOP_LIMIT,
}

enum class SpotOrderStatus {
    OPEN,
    PARTIALLY_FILLED,
    FILLED,
    CANCELED,
    REJECTED,
}

enum class SpotTimeInForce {
    GTC,
    IOC,
    FOK,
}
