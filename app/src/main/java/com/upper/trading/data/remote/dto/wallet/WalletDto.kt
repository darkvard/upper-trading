@file:OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)

package com.upper.trading.data.remote.dto.wallet

import com.upper.trading.domain.model.BlockchainAllocation
import com.upper.trading.domain.model.BlockchainShare
import com.upper.trading.domain.model.CryptoAllocation
import com.upper.trading.domain.model.CryptoDepositAddress
import com.upper.trading.domain.model.CryptoWithdrawalParams
import com.upper.trading.domain.model.DepositNetwork
import com.upper.trading.domain.model.FiatDepositParams
import com.upper.trading.domain.model.InternalTransferParams
import com.upper.trading.domain.model.LedgerEntryItem
import com.upper.trading.domain.model.LedgerEntryType
import com.upper.trading.domain.model.LedgerPage
import com.upper.trading.domain.model.NftAllocation
import com.upper.trading.domain.model.PortfolioOverview
import com.upper.trading.domain.model.PortfolioPoint
import com.upper.trading.domain.model.PortfolioTimeframe
import com.upper.trading.domain.model.WalletBalance
import com.upper.trading.domain.model.WithdrawalNetwork
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PortfolioPointDto(
    val timestamp: Long = 0L,
    @SerialName("date_label")
    val dateLabel: String = "",
    @SerialName("value_usd")
    val valueUsd: String = "",
)

@Serializable
data class CryptoAllocationDto(
    @SerialName("total_usd")
    val totalUsd: String = "",
    @SerialName("portfolio_share_percent")
    val portfolioSharePercent: Double = 0.0,
    @SerialName("top_assets")
    val topAssets: List<String> = emptyList(),
)

@Serializable
data class NftAllocationDto(
    @SerialName("total_usd")
    val totalUsd: String = "",
    @SerialName("portfolio_share_percent")
    val portfolioSharePercent: Double = 0.0,
)

@Serializable
data class BlockchainShareDto(
    @SerialName("network_name")
    val networkName: String = "",
    @SerialName("share_percent")
    val sharePercent: Double = 0.0,
    @SerialName("color_hex")
    val colorHex: String = "",
)

@Serializable
data class BlockchainAllocationDto(
    @SerialName("total_networks_count")
    val totalNetworksCount: Int = 0,
    val items: List<BlockchainShareDto> = emptyList(),
)

@Serializable
data class PortfolioOverviewDto(
    @SerialName("total_balance_usd")
    val totalBalanceUsd: String = "",
    @SerialName("change_24h_usd")
    val change24HUsd: String = "",
    @SerialName("change_24h_percent")
    val change24HPercent: Double = 0.0,
    @SerialName("statistics_chart")
    val statisticsChart: List<PortfolioPointDto> = emptyList(),
    @SerialName("crypto_allocation")
    val cryptoAllocation: CryptoAllocationDto,
    @SerialName("nft_allocation")
    val nftAllocation: NftAllocationDto,
    @SerialName("blockchain_networks")
    val blockchainNetworks: BlockchainAllocationDto,
)

@Serializable
data class WalletBalanceDto(
    val asset: String = "",
    val name: String = "",
    @SerialName("available_balance")
    val availableBalance: String = "",
    @SerialName("locked_balance")
    val lockedBalance: String = "",
    @SerialName("total_balance")
    val totalBalance: String = "",
    @SerialName("usd_valuation")
    val usdValuation: String = "",
    @SerialName("avg_buy_price_usdt")
    val avgBuyPriceUsdt: String = "",
    @SerialName("unrealized_pnl_usd")
    val unrealizedPnlUsd: String = "",
)

@Serializable
data class FiatDepositParamsDto(
    @SerialName("card_id")
    val cardId: String,
    @SerialName("amount_usd")
    val amountUsd: String,
    @SerialName("target_asset")
    val targetAsset: String,
    val passcode: String,
)

@Serializable
data class CryptoDepositAddressDto(
    val asset: String = "",
    val network: String = "",
    val address: String = "",
    val memo: String? = null,
)

@Serializable
data class CryptoWithdrawalParamsDto(
    val asset: String,
    val network: WithdrawalNetworkDto,
    @SerialName("destination_address")
    val destinationAddress: String,
    val amount: String,
    val passcode: String,
    @SerialName("otp_code")
    val otpCode: String,
)

@Serializable
data class InternalTransferParamsDto(
    @SerialName("recipient_username")
    val recipientUsername: String,
    val asset: String,
    val amount: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val note: String? = null,
    val passcode: String,
)

@Serializable
data class LedgerEntryItemDto(
    val id: String = "",
    @SerialName("transaction_id")
    val transactionId: String = "",
    val asset: String = "",
    @SerialName("entry_type")
    val entryType: LedgerEntryTypeDto,
    val amount: String = "",
    @SerialName("balance_after")
    val balanceAfter: String = "",
    @SerialName("reference_id")
    val referenceId: String = "",
    @SerialName("created_at")
    val createdAt: String = "",
)

@Serializable
data class LedgerPageDto(
    @SerialName("next_cursor")
    val nextCursor: String? = null,
    val items: List<LedgerEntryItemDto> = emptyList(),
)

@Serializable
enum class PortfolioTimeframeDto {
    @SerialName("1D")
    DAY_1,
    @SerialName("1W")
    WEEK_1,
    @SerialName("1M")
    MONTH_1,
    @SerialName("1Y")
    YEAR_1,
    ALL,
}

@Serializable
enum class DepositNetworkDto {
    ERC20,
    TRC20,
    BEP20,
}

@Serializable
enum class WithdrawalNetworkDto {
    ERC20,
    TRC20,
    BEP20,
    SOL,
}

@Serializable
enum class LedgerEntryTypeDto {
    DEPOSIT,
    WITHDRAWAL,
    INTERNAL_TRANSFER,
    ORDER_RESERVE,
    ORDER_RELEASE,
    TRADE_SETTLE,
    FEE,
    P2P_ESCROW,
}

internal fun PortfolioPointDto.toDomain(): PortfolioPoint = PortfolioPoint(
    timestamp = timestamp,
    dateLabel = dateLabel,
    valueUsd = valueUsd
)

internal fun CryptoAllocationDto.toDomain(): CryptoAllocation = CryptoAllocation(
    totalUsd = totalUsd,
    portfolioSharePercent = portfolioSharePercent,
    topAssets = topAssets
)

internal fun NftAllocationDto.toDomain(): NftAllocation = NftAllocation(
    totalUsd = totalUsd,
    portfolioSharePercent = portfolioSharePercent
)

internal fun BlockchainShareDto.toDomain(): BlockchainShare = BlockchainShare(
    networkName = networkName,
    sharePercent = sharePercent,
    colorHex = colorHex
)

internal fun BlockchainAllocationDto.toDomain(): BlockchainAllocation = BlockchainAllocation(
    totalNetworksCount = totalNetworksCount,
    items = items.map { it.toDomain() }
)

internal fun PortfolioOverviewDto.toDomain(): PortfolioOverview = PortfolioOverview(
    totalBalanceUsd = totalBalanceUsd,
    change24HUsd = change24HUsd,
    change24HPercent = change24HPercent,
    statisticsChart = statisticsChart.map { it.toDomain() },
    cryptoAllocation = cryptoAllocation.toDomain(),
    nftAllocation = nftAllocation.toDomain(),
    blockchainNetworks = blockchainNetworks.toDomain()
)

internal fun WalletBalanceDto.toDomain(): WalletBalance = WalletBalance(
    asset = asset,
    name = name,
    availableBalance = availableBalance,
    lockedBalance = lockedBalance,
    totalBalance = totalBalance,
    usdValuation = usdValuation,
    avgBuyPriceUsdt = avgBuyPriceUsdt,
    unrealizedPnlUsd = unrealizedPnlUsd
)

internal fun FiatDepositParams.toDto(): FiatDepositParamsDto = FiatDepositParamsDto(
    cardId = cardId,
    amountUsd = amountUsd,
    targetAsset = targetAsset,
    passcode = passcode
)

internal fun CryptoDepositAddressDto.toDomain(): CryptoDepositAddress = CryptoDepositAddress(
    asset = asset,
    network = network,
    address = address,
    memo = memo
)

internal fun CryptoWithdrawalParams.toDto(): CryptoWithdrawalParamsDto = CryptoWithdrawalParamsDto(
    asset = asset,
    network = network.toDto(),
    destinationAddress = destinationAddress,
    amount = amount,
    passcode = passcode,
    otpCode = otpCode
)

internal fun InternalTransferParams.toDto(): InternalTransferParamsDto = InternalTransferParamsDto(
    recipientUsername = recipientUsername,
    asset = asset,
    amount = amount,
    note = note,
    passcode = passcode
)

internal fun LedgerEntryItemDto.toDomain(): LedgerEntryItem = LedgerEntryItem(
    id = id,
    transactionId = transactionId,
    asset = asset,
    entryType = entryType.toDomain(),
    amount = amount,
    balanceAfter = balanceAfter,
    referenceId = referenceId,
    createdAt = createdAt
)

internal fun LedgerPageDto.toDomain(): LedgerPage = LedgerPage(
    nextCursor = nextCursor,
    items = items.map { it.toDomain() }
)

internal fun WithdrawalNetwork.toDto(): WithdrawalNetworkDto = WithdrawalNetworkDto.valueOf(name)

internal fun LedgerEntryTypeDto.toDomain(): LedgerEntryType = LedgerEntryType.valueOf(name)
