package com.upper.trading.presentation.features.main

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.usecase.onboarding.GetDarkModeUseCase
import com.upper.trading.domain.usecase.onboarding.IsOnboardingCompleteUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    getDarkModeUseCase: GetDarkModeUseCase,
    private val isOnboardingCompleteUseCase: IsOnboardingCompleteUseCase
) : BaseViewModel<MainActivityState, Nothing, Nothing>(MainActivityState()) {

    init {
        loadStartupDestination()

        getDarkModeUseCase()
            .onEach { isDarkMode -> setState { copy(isDarkMode = isDarkMode) } }
            .launchIn(viewModelScope)
    }

    private fun loadStartupDestination() {
        viewModelScope.launch {
            val isOnboardingComplete = isOnboardingCompleteUseCase().first()
            setState { copy(isOnboardingComplete = isOnboardingComplete) }
        }
    }

    override fun onIntent(intent: Nothing) = Unit
}
