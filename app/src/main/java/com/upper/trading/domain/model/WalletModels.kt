package com.upper.trading.domain.model

data class PortfolioPoint(
    val timestamp: Long = 0L,
    val dateLabel: String = "",
    val valueUsd: String = "",
)

data class CryptoAllocation(
    val totalUsd: String = "",
    val portfolioSharePercent: Double = 0.0,
    val topAssets: List<String> = emptyList(),
)

data class NftAllocation(
    val totalUsd: String = "",
    val portfolioSharePercent: Double = 0.0,
)

data class BlockchainShare(
    val networkName: String = "",
    val sharePercent: Double = 0.0,
    val colorHex: String = "",
)

data class BlockchainAllocation(
    val totalNetworksCount: Int = 0,
    val items: List<BlockchainShare> = emptyList(),
)

data class PortfolioOverview(
    val totalBalanceUsd: String = "",
    val change24HUsd: String = "",
    val change24HPercent: Double = 0.0,
    val statisticsChart: List<PortfolioPoint> = emptyList(),
    val cryptoAllocation: CryptoAllocation,
    val nftAllocation: NftAllocation,
    val blockchainNetworks: BlockchainAllocation,
)

data class WalletBalance(
    val asset: String = "",
    val name: String = "",
    val availableBalance: String = "",
    val lockedBalance: String = "",
    val totalBalance: String = "",
    val usdValuation: String = "",
    val avgBuyPriceUsdt: String = "",
    val unrealizedPnlUsd: String = "",
)

data class FiatDepositParams(
    val cardId: String,
    val amountUsd: String,
    val targetAsset: String,
    val passcode: String,
)

data class CryptoDepositAddress(
    val asset: String = "",
    val network: String = "",
    val address: String = "",
    val memo: String? = null,
)

data class CryptoWithdrawalParams(
    val asset: String,
    val network: WithdrawalNetwork,
    val destinationAddress: String,
    val amount: String,
    val passcode: String,
    val otpCode: String,
)

data class InternalTransferParams(
    val recipientUsername: String,
    val asset: String,
    val amount: String,
    val note: String? = null,
    val passcode: String,
)

data class LedgerEntryItem(
    val id: String = "",
    val transactionId: String = "",
    val asset: String = "",
    val entryType: LedgerEntryType,
    val amount: String = "",
    val balanceAfter: String = "",
    val referenceId: String = "",
    val createdAt: String = "",
)

data class LedgerPage(
    val nextCursor: String? = null,
    val items: List<LedgerEntryItem> = emptyList(),
)

enum class PortfolioTimeframe {
    DAY_1,
    WEEK_1,
    MONTH_1,
    YEAR_1,
    ALL,
}

enum class DepositNetwork {
    ERC20,
    TRC20,
    BEP20,
}

enum class WithdrawalNetwork {
    ERC20,
    TRC20,
    BEP20,
    SOL,
}

enum class LedgerEntryType {
    DEPOSIT,
    WITHDRAWAL,
    INTERNAL_TRANSFER,
    ORDER_RESERVE,
    ORDER_RELEASE,
    TRADE_SETTLE,
    FEE,
    P2P_ESCROW,
}
