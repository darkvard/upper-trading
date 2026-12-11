package com.upper.trading.presentation.features.kyc.document.camera.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.components.tab.AppSegmentedControl
import com.upper.trading.presentation.features.kyc.document.camera.DocumentScanSide
import com.upper.trading.presentation.features.kyc.document.camera.KycDocumentCameraState
import com.upper.trading.presentation.theme.AppColor
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.blueShades5
import com.upper.trading.presentation.theme.blueShades6
import com.upper.trading.presentation.theme.darkBlueShades2
import kotlinx.collections.immutable.persistentListOf

/**
 * Displays captured front/back ID images for visual confirmation alongside OCR quality checks
 * and Retake / Submit KYC actions (without corner check badges on the card image itself).
 */
@Composable
fun DocumentPreviewSection(
    state: KycDocumentCameraState,
    onSelectPreviewSide: (DocumentScanSide) -> Unit,
    onRetakeClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val activeBytes = if (state.previewSelectedSide == DocumentScanSide.FRONT || !state.requiresBackSide) {
        state.frontBytes
    } else {
        state.backBytes
    }
    val decodedBitmap = remember(activeBytes) {
        activeBytes?.takeIf { it.size > 16 }?.let { bytes ->
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.kyc_document_preview_label),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.5.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.kyc_document_preview_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.kyc_document_preview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))

            if (state.requiresBackSide) {
                AppSegmentedControl(
                    items = remember {
                        persistentListOf(DocumentScanSide.FRONT, DocumentScanSide.BACK)
                    },
                    selectedItem = state.previewSelectedSide,
                    onItemSelected = onSelectPreviewSide,
                    itemLabel = { side ->
                        stringResource(
                            if (side == DocumentScanSide.FRONT) {
                                R.string.kyc_document_preview_tab_front
                            } else {
                                R.string.kyc_document_preview_tab_back
                            }
                        )
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Document Image Container (clean preview without corner badges).
            LoadingContent(enabled = state.isCheckingCache) { loadingModifier ->
                Shimmer(
                    isLoading = state.isCheckingCache,
                    shape = RoundedCornerShape(16.dp),
                    placeholderModifier = Modifier.fillMaxSize(),
                    alignment = Alignment.Center,
                    modifier = loadingModifier
                        .fillMaxWidth()
                        .aspectRatio(state.frameAspectRatio)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = if (isDark) {
                                    listOf(Color(0xFF282D3B), Color(0xFF1A1E28))
                                } else {
                                    listOf(Color(0xFFE7E9EF), Color(0xFFD5DAE5))
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    if (decodedBitmap != null) {
                        Image(
                            bitmap = decodedBitmap,
                            contentDescription = stringResource(R.string.kyc_document_preview_title),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .size(64.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Two Quality Check Cards side-by-side.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QualityStatusCard(
                    title = stringResource(R.string.kyc_document_quality_edges_title),
                    subtitle = stringResource(R.string.kyc_document_quality_edges_desc),
                    modifier = Modifier.weight(1f)
                )
                QualityStatusCard(
                    title = stringResource(R.string.kyc_document_quality_text_title),
                    subtitle = stringResource(R.string.kyc_document_quality_text_desc),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Full-width Secure Review Card.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.kyc_document_quality_secure_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.kyc_document_quality_secure_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Fixed Bottom Action Footer matching SelfiePreviewSection.
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.42f)
                                .height(48.dp)
                                .bounceClick(
                                    enabled = !state.isSubmitting && !state.isCheckingCache,
                                    onCLick = onRetakeClick
                                )
                                .background(
                                    color = if (isDark) darkBlueShades2 else blueShades5,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isDark) AppColor.borderBlueGray else blueShades6,
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.kyc_document_retake),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        AppPrimaryButton(
                            text = stringResource(R.string.kyc_document_submit),
                            onClick = onSubmitClick,
                            enabled = !state.isSubmitting && !state.isCheckingCache,
                            isLoading = state.isSubmitting,
                            height = 48.dp,
                            shape = RoundedCornerShape(8.dp),
                            textStyle = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(0.58f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.kyc_document_encryption_footer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QualityStatusCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(color = AppColor.success, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentPreviewSection() {
    TradingPreview {
        DocumentPreviewSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                frontBytes = byteArrayOf(1),
                backBytes = byteArrayOf(1),
                previewSelectedSide = DocumentScanSide.FRONT,
                isCheckingCache = false
            ),
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentPreviewSection_PassportSingleSide() {
    TradingPreview {
        DocumentPreviewSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.PASSPORT,
                frontBytes = byteArrayOf(1),
                previewSelectedSide = DocumentScanSide.FRONT,
                isCheckingCache = false
            ),
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentPreviewSection_ShimmerLoading() {
    TradingPreview {
        DocumentPreviewSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                isCheckingCache = true
            ),
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}
