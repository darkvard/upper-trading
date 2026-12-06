package com.upper.trading.domain.repository

import com.upper.trading.domain.model.CreateP2PAdParams
import com.upper.trading.domain.model.CreateP2POrderParams
import com.upper.trading.domain.model.DisputeP2POrderParams
import com.upper.trading.domain.model.MarkP2POrderPaidParams
import com.upper.trading.domain.model.P2PAdItem
import com.upper.trading.domain.model.P2POrderDetail
import com.upper.trading.domain.model.ReleaseP2PEscrowParams
import com.upper.trading.domain.model.TradingSide

interface P2PRepository {

    suspend fun listP2PAds(
        side: TradingSide,
        asset: String,
        fiat: String
    ): Result<List<P2PAdItem>>

    suspend fun createP2PAd(
        idempotencyKey: String,
        params: CreateP2PAdParams
    ): Result<Unit>

    suspend fun createP2POrder(
        idempotencyKey: String,
        params: CreateP2POrderParams
    ): Result<P2POrderDetail>

    suspend fun markP2POrderPaid(
        orderId: String,
        params: MarkP2POrderPaidParams? = null
    ): Result<Unit>

    suspend fun releaseP2PEscrow(
        idempotencyKey: String,
        orderId: String,
        params: ReleaseP2PEscrowParams
    ): Result<Unit>

    suspend fun disputeP2POrder(
        orderId: String,
        params: DisputeP2POrderParams
    ): Result<Unit>
}
