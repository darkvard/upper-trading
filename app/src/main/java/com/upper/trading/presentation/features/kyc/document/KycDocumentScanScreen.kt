package com.upper.trading.presentation.features.kyc.document

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.kyc.document.components.DocumentTypeOptionCard
import com.upper.trading.presentation.features.kyc.selfie.components.rememberSelfieCameraPermissionHandler
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep

@Composable
fun KycDocumentScanRoute(
    bypassCacheRedirect: Boolean,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onRedirectToCachedPreview: (KycIdDocumentType) -> Unit,
    onNextClick: (KycIdDocumentType) -> Unit,
    viewModel: KycDocumentScanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val requestCameraPermission = rememberSelfieCameraPermissionHandler(
        appDialog = appState.dialog,
        snackbar = appState.snackbar,
        onPermissionGranted = {
            viewModel.onIntent(KycDocumentScanIntent.CameraPermissionGranted)
        }
    )

    LaunchedEffect(bypassCacheRedirect) {
        viewModel.onIntent(KycDocumentScanIntent.Initialize(bypassCacheRedirect))
    }

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            KycDocumentScanEffect.RequestCameraPermission -> {
                requestCameraPermission()
            }

            is KycDocumentScanEffect.NavigateToDocumentCamera -> {
                onNextClick(effect.documentType)
            }

            is KycDocumentScanEffect.RedirectToCachedPreview -> {
                onRedirectToCachedPreview(effect.documentType)
            }
        }
    }

    KycDocumentScanScreen(
        state = state,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onSelectDocumentType = { documentType ->
            viewModel.onIntent(KycDocumentScanIntent.SelectDocumentType(documentType))
        },
        onStartScanClick = {
            viewModel.onIntent(KycDocumentScanIntent.StartScanClick)
        }
    )
}

@Composable
fun KycDocumentScanScreen(
    state: KycDocumentScanState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onSelectDocumentType: (KycIdDocumentType) -> Unit,
    onStartScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isCheckingCache) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val documentOptions = remember {
        listOf(
            KycIdDocumentType.NATIONAL_ID,
            KycIdDocumentType.DRIVER_LICENSE,
            KycIdDocumentType.PASSPORT
        )
    }

    ProgressBarActionLayout(
        progressBarState = StandaloneKycFlowStep.DOCUMENT.toProgressBarState(),
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier.navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "document_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Image(
                            painter = painterResource(R.drawable.img_acccount_verification_scan_id_card),
                            contentDescription = stringResource(R.string.kyc_document_title),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f/9f)
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = stringResource(R.string.kyc_document_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.kyc_document_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                items(
                    items = documentOptions,
                    key = { it.name }
                ) { option ->
                    DocumentTypeOptionCard(
                        title = stringResource(
                            when (option) {
                                KycIdDocumentType.NATIONAL_ID -> R.string.kyc_document_type_national_id
                                KycIdDocumentType.DRIVER_LICENSE -> R.string.kyc_document_type_driver_license
                                KycIdDocumentType.PASSPORT -> R.string.kyc_document_type_passport
                            }
                        ),
                        subtitle = stringResource(
                            if (option == KycIdDocumentType.PASSPORT) {
                                R.string.kyc_document_sides_photo_page
                            } else {
                                R.string.kyc_document_sides_front_back
                            }
                        ),
                        isSelected = state.selectedDocumentType == option,
                        onClick = { onSelectDocumentType(option) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppPrimaryButton(
                    text = stringResource(R.string.kyc_document_start_scan),
                    onClick = onStartScanClick,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.kyc_document_encrypted_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewKycDocumentScanScreen() {
    TradingPreview {
        KycDocumentScanScreen(
            state = KycDocumentScanState(
                selectedDocumentType = KycIdDocumentType.NATIONAL_ID,
                isCheckingCache = false
            ),
            onBackClick = {},
            onCloseClick = {},
            onSelectDocumentType = {},
            onStartScanClick = {}
        )
    }
}
