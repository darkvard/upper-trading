package com.upper.trading.presentation.features.account.hub

import androidx.compose.runtime.Immutable
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

enum class SetupStepType {
    PERSONAL_AND_ADDRESS,
    PASSCODE,
    KYC_VERIFICATION,
    PAYMENT_CARD
}

enum class SetupStepStatus {
    COMPLETED,
    CURRENT,
    LOCKED
}

@Immutable
data class SetupHubStepItem(
    val stepNumber: Int,
    val type: SetupStepType,
    val status: SetupStepStatus
)

@Immutable
data class AccountSetupHubState(
    val steps: ImmutableList<SetupHubStepItem> = persistentListOf(),
    val completedCount: Int = 0,
    val totalCount: Int = 4
) : UiState {
    val allCompleted: Boolean get() = completedCount == totalCount
}

sealed interface AccountSetupHubIntent : UiIntent {
    data class OnStepClick(val type: SetupStepType) : AccountSetupHubIntent
    data object OnContinueClick : AccountSetupHubIntent
}

sealed interface AccountSetupHubEffect : UiEffect {
    data class NavigateToStep(
        val type: SetupStepType,
        val isCompleted: Boolean = false,
        val hasSavedSelfie: Boolean = false
    ) : AccountSetupHubEffect
    data object NavigateToWelcome : AccountSetupHubEffect
    data class ShowLockedToast(val stepNumberRequired: Int) : AccountSetupHubEffect
}
