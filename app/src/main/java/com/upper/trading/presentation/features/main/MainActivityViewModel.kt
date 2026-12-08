package com.upper.trading.presentation.features.main

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.usecase.onboarding.GetDarkModeUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    getDarkModeUseCase: GetDarkModeUseCase
) : BaseViewModel<MainActivityState, Nothing, Nothing>(MainActivityState()) {

    init {
        getDarkModeUseCase()
            .onEach { isDarkMode -> setState { copy(isDarkMode = isDarkMode) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: Nothing) = Unit
}
