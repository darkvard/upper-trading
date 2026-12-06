package com.upper.trading.domain.model

data class StrategyAllocation(
    val asset: String = "",
    val weightPercent: Double = 0.0,
)

data class StrategyItem(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val author: String = "",
    val historicalApyPercent: Double = 0.0,
    val riskScore: Int = 0,
    val allocationBreakdown: List<StrategyAllocation> = emptyList(),
)

data class SubscribeStrategyParams(
    val investmentAmountUsdt: String,
    val passcode: String,
)
