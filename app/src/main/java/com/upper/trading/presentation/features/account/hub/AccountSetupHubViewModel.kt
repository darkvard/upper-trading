package com.upper.trading.presentation.features.account.hub

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.repository.KycRepository
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.repository.SecurityRepository
import com.upper.trading.domain.storage.UserSessionDataStorage
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountSetupHubViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val securityRepository: SecurityRepository,
    private val kycRepository: KycRepository,
    private val userSessionDataStorage: UserSessionDataStorage
) : BaseViewModel<AccountSetupHubState, AccountSetupHubIntent, AccountSetupHubEffect>(
    initialState = AccountSetupHubState()
) {
    private var hasSavedSelfie: Boolean = false

    init {
        observeSetupProgress()
    }

    private fun observeSetupProgress() {
        viewModelScope.launch {
            val baseProgressFlow = combine(
                profileRepository.observeCachedProfile(),
                securityRepository.observeHasPasscode(),
                kycRepository.observeKycTier(),
                userSessionDataStorage.hasLinkedCard,
                userSessionDataStorage.hasCompletedContactStep
            ) { profile, hasPasscode, kycTier, hasLinkedCard, hasCompletedContact ->
                val isProfileDone = profile?.isPersonalAndAddressCompleted == true && hasCompletedContact
                val isKycDone = kycTier != KycTier.TIER_0_UNVERIFIED

                buildSteps(
                    isProfileDone = isProfileDone,
                    isPasscodeDone = hasPasscode,
                    isKycDone = isKycDone,
                    isCardDone = hasLinkedCard
                )
            }

            combine(baseProgressFlow, kycRepository.observeSavedSelfiePath()) { items, selfiePath ->
                hasSavedSelfie = selfiePath.isNotBlank()
                items
            }.collect { items ->
                setState {
                    copy(
                        steps = items.toImmutableList(),
                        completedCount = items.count { it.status == SetupStepStatus.COMPLETED }
                    )
                }
            }
        }
    }

    override fun onIntent(intent: AccountSetupHubIntent) {
        when (intent) {
            is AccountSetupHubIntent.OnStepClick -> {
                val clicked = currentState.steps.firstOrNull { it.type == intent.type } ?: return
                when (clicked.status) {
                    SetupStepStatus.CURRENT, SetupStepStatus.COMPLETED -> {
                        sendEffect(
                            AccountSetupHubEffect.NavigateToStep(
                                type = intent.type,
                                isCompleted = clicked.status == SetupStepStatus.COMPLETED,
                                hasSavedSelfie = hasSavedSelfie
                            )
                        )
                    }
                    SetupStepStatus.LOCKED -> {
                        sendEffect(AccountSetupHubEffect.ShowLockedToast(clicked.stepNumber - 1))
                    }
                }
            }

            AccountSetupHubIntent.OnContinueClick -> {
                if (currentState.allCompleted) {
                    sendEffect(AccountSetupHubEffect.NavigateToWelcome)
                }
            }
        }
    }

    private fun buildSteps(
        isProfileDone: Boolean,
        isPasscodeDone: Boolean,
        isKycDone: Boolean,
        isCardDone: Boolean
    ): List<SetupHubStepItem> {
        val stepConfigs = listOf(
            SetupStepType.PERSONAL_AND_ADDRESS to isProfileDone,
            SetupStepType.PASSCODE to isPasscodeDone,
            SetupStepType.KYC_VERIFICATION to isKycDone,
            SetupStepType.PAYMENT_CARD to isCardDone
        )
        var foundFirstIncomplete = false
        return stepConfigs.mapIndexed { index, (type, isDone) ->
            val status = when {
                isDone -> SetupStepStatus.COMPLETED
                !foundFirstIncomplete -> {
                    foundFirstIncomplete = true
                    SetupStepStatus.CURRENT
                }
                else -> SetupStepStatus.LOCKED
            }
            SetupHubStepItem(stepNumber = index + 1, type = type, status = status)
        }
    }
}
