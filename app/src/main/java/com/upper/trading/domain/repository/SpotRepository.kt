package com.upper.trading.domain.repository

import com.upper.trading.domain.model.PlaceSpotOrderParams
import com.upper.trading.domain.model.PreviewSpotOrderParams
import com.upper.trading.domain.model.SpotOrderFilter
import com.upper.trading.domain.model.SpotOrderItem
import com.upper.trading.domain.model.SpotOrderPreview
import com.upper.trading.domain.model.SpotTrade
import kotlinx.coroutines.flow.Flow

interface SpotRepository {

    suspend fun previewSpotOrder(
        params: PreviewSpotOrderParams
    ): Result<SpotOrderPreview>

    suspend fun listUserSpotOrders(
        symbol: String? = null,
        status: SpotOrderFilter = SpotOrderFilter.OPEN
    ): Result<List<SpotOrderItem>>

    suspend fun placeSpotOrder(
        idempotencyKey: String,
        params: PlaceSpotOrderParams
    ): Result<SpotOrderItem>

    suspend fun cancelAllSpotOrders(
        symbol: String
    ): Result<Unit>

    suspend fun cancelSpotOrderById(
        orderId: String
    ): Result<Unit>

    suspend fun listUserSpotTrades(
        symbol: String? = null
    ): Result<List<SpotTrade>>

    fun observeSpotOrders(): Flow<List<SpotOrderItem>>

    suspend fun refreshSpotOrders(): Result<List<SpotOrderItem>>
}
