package com.upper.trading.domain.repository

import com.upper.trading.domain.model.CryptoDepositAddress
import com.upper.trading.domain.model.CryptoWithdrawalParams
import com.upper.trading.domain.model.DepositNetwork
import com.upper.trading.domain.model.FiatDepositParams
import com.upper.trading.domain.model.InternalTransferParams
import com.upper.trading.domain.model.LedgerPage
import com.upper.trading.domain.model.PortfolioOverview
import com.upper.trading.domain.model.PortfolioTimeframe
import com.upper.trading.domain.model.WalletBalance
import kotlinx.coroutines.flow.Flow

interface WalletRepository {

    suspend fun getPortfolioOverview(
        timeframe: PortfolioTimeframe = PortfolioTimeframe.WEEK_1
    ): Result<PortfolioOverview>

    suspend fun listWalletBalances(): Result<List<WalletBalance>>

    suspend fun getSingleAssetBalance(
        asset: String
    ): Result<WalletBalance>

    suspend fun depositViaFiatCard(
        idempotencyKey: String,
        params: FiatDepositParams
    ): Result<Unit>

    suspend fun getCryptoDepositAddress(
        asset: String,
        network: DepositNetwork
    ): Result<CryptoDepositAddress>

    suspend fun withdrawCryptoOnChain(
        idempotencyKey: String,
        params: CryptoWithdrawalParams
    ): Result<Unit>

    suspend fun transferInternalP2P(
        idempotencyKey: String,
        params: InternalTransferParams
    ): Result<Unit>

    suspend fun listLedgerEntries(
        asset: String? = null,
        cursor: String? = null
    ): Result<LedgerPage>

    fun observeWalletBalances(): Flow<List<WalletBalance>>

    suspend fun refreshWalletBalances(): Result<List<WalletBalance>>
}
