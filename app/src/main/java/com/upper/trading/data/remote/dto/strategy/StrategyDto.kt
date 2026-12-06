package com.upper.trading.data.remote.dto.strategy

import com.upper.trading.domain.model.StrategyAllocation
import com.upper.trading.domain.model.StrategyItem
import com.upper.trading.domain.model.SubscribeStrategyParams
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StrategyAllocationDto(
    val asset: String = "",
    @SerialName("weight_percent")
    val weightPercent: Double = 0.0,
)

@Serializable
data class StrategyItemDto(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val author: String = "",
    @SerialName("historical_apy_percent")
    val historicalApyPercent: Double = 0.0,
    @SerialName("risk_score")
    val riskScore: Int = 0,
    @SerialName("allocation_breakdown")
    val allocationBreakdown: List<StrategyAllocationDto> = emptyList(),
)

@Serializable
data class SubscribeStrategyParamsDto(
    @SerialName("investment_amount_usdt")
    val investmentAmountUsdt: String,
    val passcode: String,
)

internal fun StrategyAllocationDto.toDomain(): StrategyAllocation = StrategyAllocation(
    asset = asset,
    weightPercent = weightPercent
)

internal fun StrategyItemDto.toDomain(): StrategyItem = StrategyItem(
    id = id,
    title = title,
    subtitle = subtitle,
    author = author,
    historicalApyPercent = historicalApyPercent,
    riskScore = riskScore,
    allocationBreakdown = allocationBreakdown.map { it.toDomain() }
)

internal fun SubscribeStrategyParams.toDto(): SubscribeStrategyParamsDto = SubscribeStrategyParamsDto(
    investmentAmountUsdt = investmentAmountUsdt,
    passcode = passcode
)
