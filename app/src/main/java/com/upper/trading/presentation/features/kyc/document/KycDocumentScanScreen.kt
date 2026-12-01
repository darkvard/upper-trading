package com.upper.trading.presentation.features.kyc.document

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.button.IconLabelButton
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.kyc.selfie.KycFaceDetectorEffect
import com.upper.trading.presentation.features.kyc.selfie.KycFaceDetectorState
import com.upper.trading.presentation.features.kyc.selfie.KycFaceDetectorViewModel
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep

@Composable
fun KycDocumentScanRoute(
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: KycDocumentScanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppState.current.snackbar

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is KycDocumentScanEffect.ShowToast -> {
                if (effect.isSuccess) {
                    snackbar.showSuccess(effect.message)
                } else {
                    snackbar.showError(effect.message)
                }
            }

            is KycDocumentScanEffect.NavigateComplete -> {
                onNextClick()
            }
        }
    }

    KycDocumentScanScreen(
        state = state,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onNextClick = viewModel::completeKycProcessing
    )
}

@Composable
fun KycDocumentScanScreen(
    state: KycDocumentScanState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProgressBarActionLayout(
        progressBarState = StandaloneKycFlowStep.DOCUMENT.toProgressBarState(),
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier.navigationBarsPadding()
    ) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.img_account_verification_scan_document),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.scan_id_document_to_verify_your_identity),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.scan_id_document_to_verify_your_identity_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.weight(1f))

            IconLabelButton(
                painter = painterResource(R.drawable.ic_id_card),
                title = stringResource(R.string.scan),
                onClick = onNextClick
            )
            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    if (state.isOpenCamera) {

    }
}

@ThemePreviews
@Composable
fun PreviewDocumentScanScreen() {
    TradingPreview {
        KycDocumentScanScreen(
            state = KycDocumentScanState(),
            onBackClick = {},
            onCloseClick = {},
            onNextClick = {}
        )
    }
}
