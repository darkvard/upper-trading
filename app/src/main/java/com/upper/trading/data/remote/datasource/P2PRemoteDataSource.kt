package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.P2PApi
import com.upper.trading.data.remote.dto.p2p.CreateP2PAdParamsDto
import com.upper.trading.data.remote.dto.p2p.CreateP2POrderParamsDto
import com.upper.trading.data.remote.dto.p2p.DisputeP2POrderParamsDto
import com.upper.trading.data.remote.dto.p2p.MarkP2POrderPaidParamsDto
import com.upper.trading.data.remote.dto.p2p.P2PAdItemDto
import com.upper.trading.data.remote.dto.p2p.P2POrderDetailDto
import com.upper.trading.data.remote.dto.p2p.ReleaseP2PEscrowParamsDto
import com.upper.trading.domain.model.TradingSide
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class P2PRemoteDataSource @Inject constructor(
    private val api: P2PApi,
    private val json: Json
) {

    suspend fun listP2PAds(
        side: TradingSide,
        asset: String,
        fiat: String
    ): List<P2PAdItemDto> = safeApiCall(json) {
        api.listP2PAds(
            side.name,
            asset,
            fiat
        )
    }

    suspend fun createP2PAd(
        idempotencyKey: String,
        params: CreateP2PAdParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.createP2PAd(idempotencyKey, params)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun createP2POrder(
        idempotencyKey: String,
        params: CreateP2POrderParamsDto
    ): P2POrderDetailDto = safeApiCall(json) {
        api.createP2POrder(idempotencyKey, params)
    }

    suspend fun markP2POrderPaid(
        orderId: String,
        params: MarkP2POrderPaidParamsDto?
    ): Unit = safeApiCall(json) {
        val response = api.markP2POrderPaid(orderId, params ?: MarkP2POrderPaidParamsDto())
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun releaseP2PEscrow(
        idempotencyKey: String,
        orderId: String,
        params: ReleaseP2PEscrowParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.releaseP2PEscrow(
            idempotencyKey,
            orderId,
            params
        )
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun disputeP2POrder(
        orderId: String,
        params: DisputeP2POrderParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.disputeP2POrder(orderId, params)
        if (!response.isSuccessful) throw HttpException(response)
    }
}
