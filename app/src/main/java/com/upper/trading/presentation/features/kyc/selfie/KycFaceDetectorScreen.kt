package com.upper.trading.presentation.features.kyc.selfie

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
import com.upper.trading.presentation.features.kyc.selfie.components.rememberSelfieCameraPermissionHandler
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep

@Composable
fun KycFaceDetectorRoute(
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: KycFaceDetectorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val requestCameraPermission = rememberSelfieCameraPermissionHandler(
        appDialog = appState.dialog,
        snackbar = appState.snackbar,
        onPermissionGranted = {
            viewModel.onIntent(KycFaceDetectorIntent.CameraPermissionGranted)
        }
    )

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is KycFaceDetectorEffect.ShowToast -> {
                if (effect.isSuccess) {
                    appState.snackbar.showSuccess(effect.message)
                } else {
                    appState.snackbar.showError(effect.message)
                }
            }

            KycFaceDetectorEffect.RequestCameraPermission -> {
                requestCameraPermission()
            }

            KycFaceDetectorEffect.NavigateToSelfieCamera -> {
                onNextClick()
            }
        }
    }

    KycFaceDetectorScreen(
        state = state,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onTakeSelfieClick = { viewModel.onIntent(KycFaceDetectorIntent.TakeSelfieClick) }
    )
}

@Composable
fun KycFaceDetectorScreen(
    state: KycFaceDetectorState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onTakeSelfieClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProgressBarActionLayout(
        progressBarState = StandaloneKycFlowStep.FACE_DETECTOR.toProgressBarState(),
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier.navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.img_account_verification_take_avatar),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.take_selfie_to_verify_your_identity),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.take_selfie_to_verify_your_identity_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.weight(1f))

            IconLabelButton(
                painter = painterResource(R.drawable.ic_camera),
                title = stringResource(R.string.take_a_selfie),
                onClick = onTakeSelfieClick
            )
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@ThemePreviews
@Composable
fun PreviewKycSelfieScreen() {
    TradingPreview {
        KycFaceDetectorScreen(
            state = KycFaceDetectorState(),
            onBackClick = {},
            onCloseClick = {},
            onTakeSelfieClick = {}
        )
    }
}
