package com.upper.trading.domain.model

data class P2PMerchant(
    val userId: String = "",
    val username: String = "",
    val completedOrders30D: Int = 0,
    val completionRatePercent: Double = 0.0,
)

data class P2PAdItem(
    val adId: String = "",
    val merchant: P2PMerchant,
    val side: TradingSide,
    val cryptoAsset: String = "",
    val fiatCurrency: String = "",
    val unitPrice: String = "",
    val availableCrypto: String = "",
    val minOrderFiat: String = "",
    val maxOrderFiat: String = "",
    val paymentMethods: List<String> = emptyList(),
)

data class CreateP2PAdParams(
    val side: TradingSide,
    val cryptoAsset: String,
    val fiatCurrency: String,
    val unitPrice: String,
    val totalCrypto: String,
    val minFiat: String,
    val maxFiat: String,
)

data class CreateP2POrderParams(
    val adId: String,
    val cryptoAmount: String,
)

data class P2PBankInfo(
    val bankName: String = "",
    val accountNumber: String = "",
    val accountHolder: String = "",
    val transferMemo: String = "",
)

data class P2POrderDetail(
    val p2pOrderId: String = "",
    val adId: String = "",
    val status: P2POrderStatus,
    val cryptoAsset: String = "",
    val cryptoAmount: String = "",
    val fiatCurrency: String = "",
    val fiatAmount: String = "",
    val sellerBankInfo: P2PBankInfo,
    val paymentDeadline: String = "",
)

data class MarkP2POrderPaidParams(
    val receiptS3Key: String? = null,
)

data class ReleaseP2PEscrowParams(
    val passcode: String,
)

data class DisputeP2POrderParams(
    val reason: String,
    val evidenceS3Keys: List<String>,
)

enum class P2POrderStatus {
    ESCROW_LOCKED,
    FIAT_TRANSFERRED,
    COMPLETED,
    CANCELED,
    DISPUTED,
    EXPIRED,
}
