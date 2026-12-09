package com.upper.trading.presentation.base

/** Display state of a screen's primary content region. */
internal enum class ContentStatus {
    InitialLoading,
    Updating,
    Ready,
    Failed,
}
