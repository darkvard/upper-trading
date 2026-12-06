package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.spot.PlaceSpotOrderParamsDto
import com.upper.trading.data.remote.dto.spot.PreviewSpotOrderParamsDto
import com.upper.trading.data.remote.dto.spot.SpotOrderItemDto
import com.upper.trading.data.remote.dto.spot.SpotOrderPreviewDto
import com.upper.trading.data.remote.dto.spot.SpotTradeDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SpotApi {

    @POST("spot/orders/preview")
    suspend fun previewSpotOrder(
        @Body params: PreviewSpotOrderParamsDto
    ): SpotOrderPreviewDto

    @GET("spot/orders")
    suspend fun listUserSpotOrders(
        @Query("symbol") symbol: String?,
        @Query("status") status: String
    ): List<SpotOrderItemDto>

    @POST("spot/orders")
    suspend fun placeSpotOrder(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body params: PlaceSpotOrderParamsDto
    ): SpotOrderItemDto

    @DELETE("spot/orders")
    suspend fun cancelAllSpotOrders(
        @Query("symbol") symbol: String
    ): Response<Unit>

    @DELETE("spot/orders/{orderId}")
    suspend fun cancelSpotOrderById(
        @Path("orderId") orderId: String
    ): Response<Unit>

    @GET("spot/trades")
    suspend fun listUserSpotTrades(
        @Query("symbol") symbol: String?
    ): List<SpotTradeDto>
}
