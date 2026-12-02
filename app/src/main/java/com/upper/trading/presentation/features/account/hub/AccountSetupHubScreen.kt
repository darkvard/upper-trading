package com.upper.trading.presentation.features.account.hub

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.UiText
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.layout.ProgressBarState
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.account.hub.component.SetupHubStepRow
import com.upper.trading.presentation.navigation.RegistrationFlowStep
import kotlinx.collections.immutable.persistentListOf

@Composable
fun AccountSetupHubRoute(
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToPasscode: () -> Unit,
    onNavigateToKyc: (hasSavedSelfie: Boolean) -> Unit,
    onNavigateToCard: (hasLinkedCard: Boolean) -> Unit,
    onContinueToWelcome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountSetupHubViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppState.current.snackbar

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is AccountSetupHubEffect.NavigateToStep -> when (effect.type) {
                SetupStepType.PERSONAL_AND_ADDRESS -> onNavigateToProfile()
                SetupStepType.PASSCODE -> onNavigateToPasscode()
                SetupStepType.KYC_VERIFICATION -> onNavigateToKyc(effect.hasSavedSelfie)
                SetupStepType.PAYMENT_CARD -> onNavigateToCard(effect.isCompleted)
            }

            AccountSetupHubEffect.NavigateToWelcome -> onContinueToWelcome()

            is AccountSetupHubEffect.ShowLockedToast -> {
                snackbar.showInfo(
                    title = UiText.StringResource(
                        R.string.setup_hub_locked_message,
                        effect.stepNumberRequired
                    )
                )
            }
        }
    }

    AccountSetupHubScreen(
        state = uiState,
        progressBarState = RegistrationFlowStep.SETUP_HUB.toProgressBarState(),
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun AccountSetupHubScreen(
    state: AccountSetupHubState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AccountSetupHubIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    ProgressBarActionLayout(
        progressBarState = progressBarState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "setup_hub_header") {
                Image(
                    painter = painterResource(R.drawable.img_account_verification_setting),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .height(200.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = stringResource(R.string.setup_hub_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                )

                Text(
                    text = stringResource(R.string.setup_hub_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            items(
                items = state.steps,
                key = { it.type }
            ) { item ->
                SetupHubStepRow(
                    item = item,
                    onClick = { onIntent(AccountSetupHubIntent.OnStepClick(item.type)) }
                )
            }
        }

        AppPrimaryButton(
            text = stringResource(R.string.continue_action),
            enabled = state.allCompleted,
            onClick = { onIntent(AccountSetupHubIntent.OnContinueClick) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 24.dp)
                .navigationBarsPadding()
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewAccountSetupHubScreen() {
    TradingPreview {
        AccountSetupHubScreen(
            state = AccountSetupHubState(
                steps = persistentListOf(
                    SetupHubStepItem(1, SetupStepType.PERSONAL_AND_ADDRESS, SetupStepStatus.COMPLETED),
                    SetupHubStepItem(2, SetupStepType.PASSCODE, SetupStepStatus.CURRENT),
                    SetupHubStepItem(3, SetupStepType.KYC_VERIFICATION, SetupStepStatus.LOCKED),
                    SetupHubStepItem(4, SetupStepType.PAYMENT_CARD, SetupStepStatus.LOCKED)
                ),
                completedCount = 1
            ),
            progressBarState = RegistrationFlowStep.SETUP_HUB.toProgressBarState(),
            onBackClick = {},
            onCloseClick = {},
            onIntent = {}
        )
    }
}
