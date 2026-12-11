package com.upper.trading.presentation.model

/** Display state of a screen's primary content region. */
internal enum class ContentStatus {
    InitialLoading,
    Updating,
    Ready,
    Failed;

    fun isLoading(): Boolean = this == InitialLoading || this == Updating
}
