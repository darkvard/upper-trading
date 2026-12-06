@file:OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)

package com.upper.trading.data.remote.dto.p2p

import com.upper.trading.data.remote.dto.market.TradingSideDto
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.data.remote.dto.market.toDto
import com.upper.trading.domain.model.CreateP2PAdParams
import com.upper.trading.domain.model.CreateP2POrderParams
import com.upper.trading.domain.model.DisputeP2POrderParams
import com.upper.trading.domain.model.MarkP2POrderPaidParams
import com.upper.trading.domain.model.P2PAdItem
import com.upper.trading.domain.model.P2PBankInfo
import com.upper.trading.domain.model.P2PMerchant
import com.upper.trading.domain.model.P2POrderDetail
import com.upper.trading.domain.model.P2POrderStatus
import com.upper.trading.domain.model.ReleaseP2PEscrowParams
import com.upper.trading.domain.model.TradingSide
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class P2PMerchantDto(
    @SerialName("user_id")
    val userId: String = "",
    val username: String = "",
    @SerialName("completed_orders_30d")
    val completedOrders30D: Int = 0,
    @SerialName("completion_rate_percent")
    val completionRatePercent: Double = 0.0,
)

@Serializable
data class P2PAdItemDto(
    @SerialName("ad_id")
    val adId: String = "",
    val merchant: P2PMerchantDto,
    val side: TradingSideDto,
    @SerialName("crypto_asset")
    val cryptoAsset: String = "",
    @SerialName("fiat_currency")
    val fiatCurrency: String = "",
    @SerialName("unit_price")
    val unitPrice: String = "",
    @SerialName("available_crypto")
    val availableCrypto: String = "",
    @SerialName("min_order_fiat")
    val minOrderFiat: String = "",
    @SerialName("max_order_fiat")
    val maxOrderFiat: String = "",
    @SerialName("payment_methods")
    val paymentMethods: List<String> = emptyList(),
)

@Serializable
data class CreateP2PAdParamsDto(
    val side: TradingSideDto,
    @SerialName("crypto_asset")
    val cryptoAsset: String,
    @SerialName("fiat_currency")
    val fiatCurrency: String,
    @SerialName("unit_price")
    val unitPrice: String,
    @SerialName("total_crypto")
    val totalCrypto: String,
    @SerialName("min_fiat")
    val minFiat: String,
    @SerialName("max_fiat")
    val maxFiat: String,
)

@Serializable
data class CreateP2POrderParamsDto(
    @SerialName("ad_id")
    val adId: String,
    @SerialName("crypto_amount")
    val cryptoAmount: String,
)

@Serializable
data class P2PBankInfoDto(
    @SerialName("bank_name")
    val bankName: String = "",
    @SerialName("account_number")
    val accountNumber: String = "",
    @SerialName("account_holder")
    val accountHolder: String = "",
    @SerialName("transfer_memo")
    val transferMemo: String = "",
)

@Serializable
data class P2POrderDetailDto(
    @SerialName("p2p_order_id")
    val p2pOrderId: String = "",
    @SerialName("ad_id")
    val adId: String = "",
    val status: P2POrderStatusDto,
    @SerialName("crypto_asset")
    val cryptoAsset: String = "",
    @SerialName("crypto_amount")
    val cryptoAmount: String = "",
    @SerialName("fiat_currency")
    val fiatCurrency: String = "",
    @SerialName("fiat_amount")
    val fiatAmount: String = "",
    @SerialName("seller_bank_info")
    val sellerBankInfo: P2PBankInfoDto,
    @SerialName("payment_deadline")
    val paymentDeadline: String = "",
)

@Serializable
data class MarkP2POrderPaidParamsDto(
    @SerialName("receipt_s3_key")
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val receiptS3Key: String? = null,
)

@Serializable
data class ReleaseP2PEscrowParamsDto(
    val passcode: String,
)

@Serializable
data class DisputeP2POrderParamsDto(
    val reason: String,
    @SerialName("evidence_s3_keys")
    val evidenceS3Keys: List<String>,
)

@Serializable
enum class P2POrderStatusDto {
    ESCROW_LOCKED,
    FIAT_TRANSFERRED,
    COMPLETED,
    CANCELED,
    DISPUTED,
    EXPIRED,
}

internal fun P2PMerchantDto.toDomain(): P2PMerchant = P2PMerchant(
    userId = userId,
    username = username,
    completedOrders30D = completedOrders30D,
    completionRatePercent = completionRatePercent
)

internal fun P2PAdItemDto.toDomain(): P2PAdItem = P2PAdItem(
    adId = adId,
    merchant = merchant.toDomain(),
    side = side.toDomain(),
    cryptoAsset = cryptoAsset,
    fiatCurrency = fiatCurrency,
    unitPrice = unitPrice,
    availableCrypto = availableCrypto,
    minOrderFiat = minOrderFiat,
    maxOrderFiat = maxOrderFiat,
    paymentMethods = paymentMethods
)

internal fun CreateP2PAdParams.toDto(): CreateP2PAdParamsDto = CreateP2PAdParamsDto(
    side = side.toDto(),
    cryptoAsset = cryptoAsset,
    fiatCurrency = fiatCurrency,
    unitPrice = unitPrice,
    totalCrypto = totalCrypto,
    minFiat = minFiat,
    maxFiat = maxFiat
)

internal fun CreateP2POrderParams.toDto(): CreateP2POrderParamsDto = CreateP2POrderParamsDto(
    adId = adId,
    cryptoAmount = cryptoAmount
)

internal fun P2PBankInfoDto.toDomain(): P2PBankInfo = P2PBankInfo(
    bankName = bankName,
    accountNumber = accountNumber,
    accountHolder = accountHolder,
    transferMemo = transferMemo
)

internal fun P2POrderDetailDto.toDomain(): P2POrderDetail = P2POrderDetail(
    p2pOrderId = p2pOrderId,
    adId = adId,
    status = status.toDomain(),
    cryptoAsset = cryptoAsset,
    cryptoAmount = cryptoAmount,
    fiatCurrency = fiatCurrency,
    fiatAmount = fiatAmount,
    sellerBankInfo = sellerBankInfo.toDomain(),
    paymentDeadline = paymentDeadline
)

internal fun MarkP2POrderPaidParams.toDto(): MarkP2POrderPaidParamsDto = MarkP2POrderPaidParamsDto(
    receiptS3Key = receiptS3Key
)

internal fun ReleaseP2PEscrowParams.toDto(): ReleaseP2PEscrowParamsDto = ReleaseP2PEscrowParamsDto(
    passcode = passcode
)

internal fun DisputeP2POrderParams.toDto(): DisputeP2POrderParamsDto = DisputeP2POrderParamsDto(
    reason = reason,
    evidenceS3Keys = evidenceS3Keys
)

internal fun P2POrderStatusDto.toDomain(): P2POrderStatus = P2POrderStatus.valueOf(name)
