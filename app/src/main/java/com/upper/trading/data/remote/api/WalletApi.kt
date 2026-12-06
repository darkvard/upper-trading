package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.wallet.CryptoDepositAddressDto
import com.upper.trading.data.remote.dto.wallet.CryptoWithdrawalParamsDto
import com.upper.trading.data.remote.dto.wallet.FiatDepositParamsDto
import com.upper.trading.data.remote.dto.wallet.InternalTransferParamsDto
import com.upper.trading.data.remote.dto.wallet.LedgerPageDto
import com.upper.trading.data.remote.dto.wallet.PortfolioOverviewDto
import com.upper.trading.data.remote.dto.wallet.WalletBalanceDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface WalletApi {

    @GET("wallets/portfolio-overview")
    suspend fun getPortfolioOverview(
        @Query("timeframe") timeframe: String
    ): PortfolioOverviewDto

    @GET("wallets/balances")
    suspend fun listWalletBalances(): List<WalletBalanceDto>

    @GET("wallets/balances/{asset}")
    suspend fun getSingleAssetBalance(
        @Path("asset") asset: String
    ): WalletBalanceDto

    @POST("wallets/deposits/fiat-card")
    suspend fun depositViaFiatCard(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body params: FiatDepositParamsDto
    ): Response<Unit>

    @GET("wallets/deposits/crypto-address")
    suspend fun getCryptoDepositAddress(
        @Query("asset") asset: String,
        @Query("network") network: String
    ): CryptoDepositAddressDto

    @POST("wallets/withdrawals/crypto")
    suspend fun withdrawCryptoOnChain(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body params: CryptoWithdrawalParamsDto
    ): Response<Unit>

    @POST("wallets/transfers/internal")
    suspend fun transferInternalP2P(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body params: InternalTransferParamsDto
    ): Response<Unit>

    @GET("wallets/ledger-entries")
    suspend fun listLedgerEntries(
        @Query("asset") asset: String?,
        @Query("cursor") cursor: String?
    ): LedgerPageDto
}
