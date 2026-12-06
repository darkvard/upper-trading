@file:OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)

package com.upper.trading.data.remote.dto.spot

import com.upper.trading.data.remote.dto.market.TradingSideDto
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.data.remote.dto.market.toDto
import com.upper.trading.domain.model.PlaceSpotOrderParams
import com.upper.trading.domain.model.PreviewSpotOrderParams
import com.upper.trading.domain.model.SpotOrderFilter
import com.upper.trading.domain.model.SpotOrderItem
import com.upper.trading.domain.model.SpotOrderPreview
import com.upper.trading.domain.model.SpotOrderStatus
import com.upper.trading.domain.model.SpotOrderType
import com.upper.trading.domain.model.SpotPreviewType
import com.upper.trading.domain.model.SpotTimeInForce
import com.upper.trading.domain.model.SpotTrade
import com.upper.trading.domain.model.TradingSide
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PreviewSpotOrderParamsDto(
    val symbol: String,
    val side: TradingSideDto,
    val type: SpotPreviewTypeDto,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val price: String? = null,
    val quantity: String,
)

@Serializable
data class SpotOrderPreviewDto(
    @SerialName("estimated_quote_total")
    val estimatedQuoteTotal: String = "",
    @SerialName("approximate_local_fiat_cost")
    val approximateLocalFiatCost: String = "",
    @SerialName("estimated_fee")
    val estimatedFee: String = "",
    @SerialName("fee_asset")
    val feeAsset: String = "",
    @SerialName("max_buy_or_sell_qty")
    val maxBuyOrSellQty: String = "",
)

@Serializable
data class SpotOrderItemDto(
    @SerialName("order_id")
    val orderId: String = "",
    val symbol: String = "",
    val side: TradingSideDto,
    val type: SpotOrderTypeDto,
    val price: String = "",
    @SerialName("avg_execution_price")
    val avgExecutionPrice: String? = null,
    val quantity: String = "",
    @SerialName("filled_quantity")
    val filledQuantity: String = "",
    @SerialName("quote_spent")
    val quoteSpent: String = "",
    val status: SpotOrderStatusDto,
    @SerialName("created_at")
    val createdAt: String = "",
)

@Serializable
data class PlaceSpotOrderParamsDto(
    val symbol: String,
    val side: TradingSideDto,
    val type: SpotOrderTypeDto,
    @SerialName("time_in_force")
    val timeInForce: SpotTimeInForceDto = SpotTimeInForceDto.GTC,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val price: String? = null,
    @SerialName("stop_price")
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val stopPrice: String? = null,
    val quantity: String,
)

@Serializable
data class SpotTradeDto(
    @SerialName("trade_id")
    val tradeId: String = "",
    @SerialName("order_id")
    val orderId: String = "",
    val symbol: String = "",
    val side: TradingSideDto,
    val price: String = "",
    val quantity: String = "",
    val fee: String = "",
    @SerialName("fee_asset")
    val feeAsset: String = "",
    @SerialName("executed_at")
    val executedAt: String = "",
)

@Serializable
enum class SpotPreviewTypeDto {
    LIMIT,
    MARKET,
}

@Serializable
enum class SpotOrderFilterDto {
    OPEN,
    HISTORY,
}

@Serializable
enum class SpotOrderTypeDto {
    LIMIT,
    MARKET,
    STOP_LIMIT,
}

@Serializable
enum class SpotOrderStatusDto {
    OPEN,
    PARTIALLY_FILLED,
    FILLED,
    CANCELED,
    REJECTED,
}

@Serializable
enum class SpotTimeInForceDto {
    GTC,
    IOC,
    FOK,
}

internal fun PreviewSpotOrderParams.toDto(): PreviewSpotOrderParamsDto = PreviewSpotOrderParamsDto(
    symbol = symbol,
    side = side.toDto(),
    type = type.toDto(),
    price = price,
    quantity = quantity
)

internal fun SpotOrderPreviewDto.toDomain(): SpotOrderPreview = SpotOrderPreview(
    estimatedQuoteTotal = estimatedQuoteTotal,
    approximateLocalFiatCost = approximateLocalFiatCost,
    estimatedFee = estimatedFee,
    feeAsset = feeAsset,
    maxBuyOrSellQty = maxBuyOrSellQty
)

internal fun SpotOrderItemDto.toDomain(): SpotOrderItem = SpotOrderItem(
    orderId = orderId,
    symbol = symbol,
    side = side.toDomain(),
    type = type.toDomain(),
    price = price,
    avgExecutionPrice = avgExecutionPrice,
    quantity = quantity,
    filledQuantity = filledQuantity,
    quoteSpent = quoteSpent,
    status = status.toDomain(),
    createdAt = createdAt
)

internal fun PlaceSpotOrderParams.toDto(): PlaceSpotOrderParamsDto = PlaceSpotOrderParamsDto(
    symbol = symbol,
    side = side.toDto(),
    type = type.toDto(),
    timeInForce = timeInForce.toDto(),
    price = price,
    stopPrice = stopPrice,
    quantity = quantity
)

internal fun SpotTradeDto.toDomain(): SpotTrade = SpotTrade(
    tradeId = tradeId,
    orderId = orderId,
    symbol = symbol,
    side = side.toDomain(),
    price = price,
    quantity = quantity,
    fee = fee,
    feeAsset = feeAsset,
    executedAt = executedAt
)

internal fun SpotPreviewType.toDto(): SpotPreviewTypeDto = SpotPreviewTypeDto.valueOf(name)

internal fun SpotOrderTypeDto.toDomain(): SpotOrderType = SpotOrderType.valueOf(name)

internal fun SpotOrderType.toDto(): SpotOrderTypeDto = SpotOrderTypeDto.valueOf(name)

internal fun SpotOrderStatusDto.toDomain(): SpotOrderStatus = SpotOrderStatus.valueOf(name)

internal fun SpotTimeInForce.toDto(): SpotTimeInForceDto = SpotTimeInForceDto.valueOf(name)
