package com.upper.trading.core.network.util

import kotlinx.coroutines.CancellationException

internal inline fun <T> tradingResult(action: () -> T): Result<T> =
    try {
        Result.success(action())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }
