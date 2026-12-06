package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.WalletApi
import com.upper.trading.data.remote.dto.wallet.CryptoDepositAddressDto
import com.upper.trading.data.remote.dto.wallet.CryptoWithdrawalParamsDto
import com.upper.trading.data.remote.dto.wallet.FiatDepositParamsDto
import com.upper.trading.data.remote.dto.wallet.InternalTransferParamsDto
import com.upper.trading.data.remote.dto.wallet.LedgerPageDto
import com.upper.trading.data.remote.dto.wallet.PortfolioOverviewDto
import com.upper.trading.data.remote.dto.wallet.WalletBalanceDto
import com.upper.trading.domain.model.DepositNetwork
import com.upper.trading.domain.model.PortfolioTimeframe
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class WalletRemoteDataSource @Inject constructor(
    private val api: WalletApi,
    private val json: Json
) {

    suspend fun getPortfolioOverview(
        timeframe: PortfolioTimeframe
    ): PortfolioOverviewDto = safeApiCall(json) {
        api.getPortfolioOverview(
            when (timeframe) {
                PortfolioTimeframe.DAY_1 -> "1D"
                PortfolioTimeframe.WEEK_1 -> "1W"
                PortfolioTimeframe.MONTH_1 -> "1M"
                PortfolioTimeframe.YEAR_1 -> "1Y"
                PortfolioTimeframe.ALL -> "ALL"
            }
        )
    }

    suspend fun listWalletBalances(): List<WalletBalanceDto> = safeApiCall(json) {
        api.listWalletBalances()
    }

    suspend fun getSingleAssetBalance(
        asset: String
    ): WalletBalanceDto = safeApiCall(json) {
        api.getSingleAssetBalance(asset)
    }

    suspend fun depositViaFiatCard(
        idempotencyKey: String,
        params: FiatDepositParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.depositViaFiatCard(idempotencyKey, params)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun getCryptoDepositAddress(
        asset: String,
        network: DepositNetwork
    ): CryptoDepositAddressDto = safeApiCall(json) {
        api.getCryptoDepositAddress(asset, network.name)
    }

    suspend fun withdrawCryptoOnChain(
        idempotencyKey: String,
        params: CryptoWithdrawalParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.withdrawCryptoOnChain(idempotencyKey, params)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun transferInternalP2P(
        idempotencyKey: String,
        params: InternalTransferParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.transferInternalP2P(idempotencyKey, params)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun listLedgerEntries(
        asset: String?,
        cursor: String?
    ): LedgerPageDto = safeApiCall(json) {
        api.listLedgerEntries(asset, cursor)
    }
}
