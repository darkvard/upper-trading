package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.p2p.CreateP2PAdParamsDto
import com.upper.trading.data.remote.dto.p2p.CreateP2POrderParamsDto
import com.upper.trading.data.remote.dto.p2p.DisputeP2POrderParamsDto
import com.upper.trading.data.remote.dto.p2p.MarkP2POrderPaidParamsDto
import com.upper.trading.data.remote.dto.p2p.P2PAdItemDto
import com.upper.trading.data.remote.dto.p2p.P2POrderDetailDto
import com.upper.trading.data.remote.dto.p2p.ReleaseP2PEscrowParamsDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface P2PApi {

    @GET("p2p/ads")
    suspend fun listP2PAds(
        @Query("side") side: String,
        @Query("asset") asset: String,
        @Query("fiat") fiat: String
    ): List<P2PAdItemDto>

    @POST("p2p/ads")
    suspend fun createP2PAd(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body params: CreateP2PAdParamsDto
    ): Response<Unit>

    @POST("p2p/orders")
    suspend fun createP2POrder(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body params: CreateP2POrderParamsDto
    ): P2POrderDetailDto

    @POST("p2p/orders/{orderId}/mark-paid")
    suspend fun markP2POrderPaid(
        @Path("orderId") orderId: String,
        @Body params: MarkP2POrderPaidParamsDto
    ): Response<Unit>

    @POST("p2p/orders/{orderId}/release")
    suspend fun releaseP2PEscrow(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Path("orderId") orderId: String,
        @Body params: ReleaseP2PEscrowParamsDto
    ): Response<Unit>

    @POST("p2p/orders/{orderId}/dispute")
    suspend fun disputeP2POrder(
        @Path("orderId") orderId: String,
        @Body params: DisputeP2POrderParamsDto
    ): Response<Unit>
}
