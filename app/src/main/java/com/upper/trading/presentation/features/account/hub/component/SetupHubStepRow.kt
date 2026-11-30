package com.upper.trading.presentation.features.account.hub.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.presentation.features.account.hub.SetupHubStepItem
import com.upper.trading.presentation.features.account.hub.SetupStepStatus
import com.upper.trading.presentation.features.account.hub.SetupStepType
import com.upper.trading.presentation.theme.AppColor

@Composable
fun SetupHubStepRow(
    item: SetupHubStepItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLocked = item.status == SetupStepStatus.LOCKED
    val isCurrent = item.status == SetupStepStatus.CURRENT
    val isCompleted = item.status == SetupStepStatus.COMPLETED

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isLocked) 0.55f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                else MaterialTheme.colorScheme.surface
            )
            .border(
                width = if (isCurrent) 1.5.dp else 1.dp,
                color = when {
                    isCurrent -> MaterialTheme.colorScheme.primary
                    isCompleted -> AppColor.success.copy(alpha = 0.4f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .bounceClick(onCLick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCompleted -> AppColor.success.copy(alpha = 0.15f)
                        isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.stepNumber.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = when {
                    isCompleted -> AppColor.success
                    isCurrent -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(
                    when (item.type) {
                        SetupStepType.PERSONAL_AND_ADDRESS -> R.string.setup_hub_step_profile_title
                        SetupStepType.PASSCODE -> R.string.setup_hub_step_passcode_title
                        SetupStepType.KYC_VERIFICATION -> R.string.setup_hub_step_kyc_title
                        SetupStepType.PAYMENT_CARD -> R.string.setup_hub_step_card_title
                    }
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = if (isLocked) {
                    stringResource(R.string.setup_hub_locked_message, item.stepNumber - 1)
                } else {
                    stringResource(
                        when (item.type) {
                            SetupStepType.PERSONAL_AND_ADDRESS -> R.string.setup_hub_step_profile_desc
                            SetupStepType.PASSCODE -> R.string.setup_hub_step_passcode_desc
                            SetupStepType.KYC_VERIFICATION -> R.string.setup_hub_step_kyc_desc
                            SetupStepType.PAYMENT_CARD -> R.string.setup_hub_step_card_desc
                        }
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        when (item.status) {
            SetupStepStatus.COMPLETED -> {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(AppColor.success),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = stringResource(R.string.setup_hub_status_completed),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            SetupStepStatus.CURRENT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.setup_hub_status_start),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            SetupStepStatus.LOCKED -> {
                Icon(
                    painter = painterResource(R.drawable.ic_notif_lock),
                    contentDescription = stringResource(R.string.setup_hub_status_locked),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewSetupHubStepRow() {
    TradingPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SetupHubStepRow(
                item = SetupHubStepItem(1, SetupStepType.PERSONAL_AND_ADDRESS, SetupStepStatus.COMPLETED),
                onClick = {}
            )
            SetupHubStepRow(
                item = SetupHubStepItem(2, SetupStepType.PASSCODE, SetupStepStatus.CURRENT),
                onClick = {}
            )
            SetupHubStepRow(
                item = SetupHubStepItem(3, SetupStepType.KYC_VERIFICATION, SetupStepStatus.LOCKED),
                onClick = {}
            )
        }
    }
}
