package com.upper.trading.presentation.features.main

import com.upper.trading.presentation.base.UiState

data class MainActivityState(
    val isDarkMode: Boolean? = null,
    val isOnboardingComplete: Boolean? = null
) : UiState
