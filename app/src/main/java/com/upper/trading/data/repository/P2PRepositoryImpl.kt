package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.remote.datasource.P2PRemoteDataSource
import com.upper.trading.data.remote.dto.p2p.toDomain
import com.upper.trading.data.remote.dto.p2p.toDto
import com.upper.trading.domain.model.CreateP2PAdParams
import com.upper.trading.domain.model.CreateP2POrderParams
import com.upper.trading.domain.model.DisputeP2POrderParams
import com.upper.trading.domain.model.MarkP2POrderPaidParams
import com.upper.trading.domain.model.P2PAdItem
import com.upper.trading.domain.model.P2POrderDetail
import com.upper.trading.domain.model.ReleaseP2PEscrowParams
import com.upper.trading.domain.model.TradingSide
import com.upper.trading.domain.repository.P2PRepository
import javax.inject.Inject

class P2PRepositoryImpl @Inject constructor(
    private val remote: P2PRemoteDataSource
) : P2PRepository {

    override suspend fun listP2PAds(
        side: TradingSide,
        asset: String,
        fiat: String
    ): Result<List<P2PAdItem>> = tradingResult {
        remote.listP2PAds(side, asset, fiat).map { it.toDomain() }
    }

    override suspend fun createP2PAd(
        idempotencyKey: String,
        params: CreateP2PAdParams
    ): Result<Unit> = tradingResult {
        remote.createP2PAd(idempotencyKey, params.toDto())
    }

    override suspend fun createP2POrder(
        idempotencyKey: String,
        params: CreateP2POrderParams
    ): Result<P2POrderDetail> = tradingResult {
        remote.createP2POrder(idempotencyKey, params.toDto()).toDomain()
    }

    override suspend fun markP2POrderPaid(
        orderId: String,
        params: MarkP2POrderPaidParams?
    ): Result<Unit> = tradingResult {
        remote.markP2POrderPaid(orderId, params?.toDto())
    }

    override suspend fun releaseP2PEscrow(
        idempotencyKey: String,
        orderId: String,
        params: ReleaseP2PEscrowParams
    ): Result<Unit> = tradingResult {
        remote.releaseP2PEscrow(idempotencyKey, orderId, params.toDto())
    }

    override suspend fun disputeP2POrder(
        orderId: String,
        params: DisputeP2POrderParams
    ): Result<Unit> = tradingResult {
        remote.disputeP2POrder(orderId, params.toDto())
    }
}
