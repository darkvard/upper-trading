package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.remote.datasource.WalletRemoteDataSource
import com.upper.trading.data.remote.dto.wallet.toDomain
import com.upper.trading.data.remote.dto.wallet.toDto
import com.upper.trading.domain.model.CryptoDepositAddress
import com.upper.trading.domain.model.CryptoWithdrawalParams
import com.upper.trading.domain.model.DepositNetwork
import com.upper.trading.domain.model.FiatDepositParams
import com.upper.trading.domain.model.InternalTransferParams
import com.upper.trading.domain.model.LedgerPage
import com.upper.trading.domain.model.PortfolioOverview
import com.upper.trading.domain.model.PortfolioTimeframe
import com.upper.trading.domain.model.WalletBalance
import com.upper.trading.domain.repository.WalletRepository
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val remote: WalletRemoteDataSource,
) : WalletRepository {

    override suspend fun getPortfolioOverview(
        timeframe: PortfolioTimeframe
    ): Result<PortfolioOverview> = tradingResult {
        remote.getPortfolioOverview(timeframe).toDomain()
    }

    override suspend fun listWalletBalances(): Result<List<WalletBalance>> = tradingResult {
        remote.listWalletBalances().map { it.toDomain() }
    }

    override suspend fun getSingleAssetBalance(
        asset: String
    ): Result<WalletBalance> = tradingResult {
        remote.getSingleAssetBalance(asset).toDomain()
    }

    override suspend fun depositViaFiatCard(
        idempotencyKey: String,
        params: FiatDepositParams
    ): Result<Unit> = tradingResult {
        remote.depositViaFiatCard(idempotencyKey, params.toDto())
    }

    override suspend fun getCryptoDepositAddress(
        asset: String,
        network: DepositNetwork
    ): Result<CryptoDepositAddress> = tradingResult {
        remote.getCryptoDepositAddress(asset, network).toDomain()
    }

    override suspend fun withdrawCryptoOnChain(
        idempotencyKey: String,
        params: CryptoWithdrawalParams
    ): Result<Unit> = tradingResult {
        remote.withdrawCryptoOnChain(idempotencyKey, params.toDto())
    }

    override suspend fun transferInternalP2P(
        idempotencyKey: String,
        params: InternalTransferParams
    ): Result<Unit> = tradingResult {
        remote.transferInternalP2P(idempotencyKey, params.toDto())
    }

    override suspend fun listLedgerEntries(
        asset: String?,
        cursor: String?
    ): Result<LedgerPage> = tradingResult {
        remote.listLedgerEntries(asset, cursor).toDomain()
    }

}
