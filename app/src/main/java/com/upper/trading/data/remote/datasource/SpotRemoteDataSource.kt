package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.SpotApi
import com.upper.trading.data.remote.dto.spot.PlaceSpotOrderParamsDto
import com.upper.trading.data.remote.dto.spot.PreviewSpotOrderParamsDto
import com.upper.trading.data.remote.dto.spot.SpotOrderItemDto
import com.upper.trading.data.remote.dto.spot.SpotOrderPreviewDto
import com.upper.trading.data.remote.dto.spot.SpotTradeDto
import com.upper.trading.domain.model.SpotOrderFilter
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class SpotRemoteDataSource @Inject constructor(
    private val api: SpotApi,
    private val json: Json
) {

    suspend fun previewSpotOrder(
        params: PreviewSpotOrderParamsDto
    ): SpotOrderPreviewDto = safeApiCall(json) {
        api.previewSpotOrder(params)
    }

    suspend fun listUserSpotOrders(
        symbol: String?,
        status: SpotOrderFilter
    ): List<SpotOrderItemDto> = safeApiCall(json) {
        api.listUserSpotOrders(symbol, status.name)
    }

    suspend fun placeSpotOrder(
        idempotencyKey: String,
        params: PlaceSpotOrderParamsDto
    ): SpotOrderItemDto = safeApiCall(json) {
        api.placeSpotOrder(idempotencyKey, params)
    }

    suspend fun cancelAllSpotOrders(
        symbol: String
    ): Unit = safeApiCall(json) {
        val response = api.cancelAllSpotOrders(symbol)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun cancelSpotOrderById(
        orderId: String
    ): Unit = safeApiCall(json) {
        val response = api.cancelSpotOrderById(orderId)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun listUserSpotTrades(
        symbol: String?
    ): List<SpotTradeDto> = safeApiCall(json) {
        api.listUserSpotTrades(symbol)
    }
}
