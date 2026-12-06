package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockWalletData
import okhttp3.Request
import javax.inject.Inject

class WalletSimulationDispatcher @Inject constructor() {

    fun dispatch(request: Request): SimulationResult? = when {
        request.matchesSimulationRoute("GET", "wallets", "portfolio-overview") ->
            SimulationResult(200, MockWalletData.GET_PORTFOLIO_OVERVIEW)

        request.matchesSimulationRoute("GET", "wallets", "balances") ->
            SimulationResult(200, MockWalletData.LIST_WALLET_BALANCES)

        request.matchesSimulationRoute("GET", "wallets", "balances", "*") ->
            SimulationResult(200, when (request.url.pathSegments.last()) {
                "BTC" -> MockWalletData.GET_BTC_BALANCE
                "ETH" -> MockWalletData.GET_ETH_BALANCE
                else -> MockWalletData.GET_SINGLE_ASSET_BALANCE
            })

        request.matchesSimulationRoute("POST", "wallets", "deposits", "fiat-card") ->
            SimulationResult(201, "")

        request.matchesSimulationRoute("GET", "wallets", "deposits", "crypto-address") ->
            SimulationResult(200, MockWalletData.GET_CRYPTO_DEPOSIT_ADDRESS)

        request.matchesSimulationRoute("POST", "wallets", "withdrawals", "crypto") ->
            SimulationResult(202, "")

        request.matchesSimulationRoute("POST", "wallets", "transfers", "internal") ->
            SimulationResult(201, "")

        request.matchesSimulationRoute("GET", "wallets", "ledger-entries") ->
            SimulationResult(200, MockWalletData.LIST_LEDGER_ENTRIES)

        else -> null
    }
}
