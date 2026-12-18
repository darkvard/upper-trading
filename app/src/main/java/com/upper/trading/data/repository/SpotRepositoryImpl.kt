package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.remote.datasource.SpotRemoteDataSource
import com.upper.trading.data.remote.dto.spot.toDomain
import com.upper.trading.data.remote.dto.spot.toDto
import com.upper.trading.domain.model.PlaceSpotOrderParams
import com.upper.trading.domain.model.PreviewSpotOrderParams
import com.upper.trading.domain.model.SpotOrderFilter
import com.upper.trading.domain.model.SpotOrderItem
import com.upper.trading.domain.model.SpotOrderPreview
import com.upper.trading.domain.model.SpotTrade
import com.upper.trading.domain.repository.SpotRepository
import javax.inject.Inject

class SpotRepositoryImpl @Inject constructor(
    private val remote: SpotRemoteDataSource,
) : SpotRepository {

    override suspend fun previewSpotOrder(
        params: PreviewSpotOrderParams
    ): Result<SpotOrderPreview> = tradingResult {
        remote.previewSpotOrder(params.toDto()).toDomain()
    }

    override suspend fun listUserSpotOrders(
        symbol: String?,
        status: SpotOrderFilter
    ): Result<List<SpotOrderItem>> = tradingResult {
        remote.listUserSpotOrders(symbol, status).map { it.toDomain() }
    }

    override suspend fun placeSpotOrder(
        idempotencyKey: String,
        params: PlaceSpotOrderParams
    ): Result<SpotOrderItem> = tradingResult {
        remote.placeSpotOrder(idempotencyKey, params.toDto()).toDomain()
    }

    override suspend fun cancelAllSpotOrders(
        symbol: String
    ): Result<Unit> = tradingResult {
        remote.cancelAllSpotOrders(symbol)
    }

    override suspend fun cancelSpotOrderById(
        orderId: String
    ): Result<Unit> = tradingResult {
        remote.cancelSpotOrderById(orderId)
    }

    override suspend fun listUserSpotTrades(
        symbol: String?
    ): Result<List<SpotTrade>> = tradingResult {
        remote.listUserSpotTrades(symbol).map { it.toDomain() }
    }

}
