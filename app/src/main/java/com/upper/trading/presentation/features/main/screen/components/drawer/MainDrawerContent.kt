package com.upper.trading.presentation.features.main.screen.components.drawer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.upper.trading.BuildConfig
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.theme.mainDrawerVerified
import com.upper.trading.presentation.theme.mainDrawerWordmarkAccent
import com.upper.trading.presentation.theme.purple05
import com.upper.trading.presentation.theme.purple2
import com.upper.trading.presentation.theme.red2

@Composable
internal fun MainDrawerContent(profileFocus: FocusRequester, preview: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DrawerIdentity(profileFocus, preview)
        HorizontalDivider(color = purple05.copy(alpha = 0.2f))
        DrawerGroup(R.string.main_account) {
            DrawerRow(R.string.main_profile, Icons.Outlined.PersonOutline, highlighted = preview)
            DrawerRow(R.string.main_manage_accounts, Icons.Outlined.AccountBalanceWallet)
            DrawerRow(R.string.main_identity_verification, Icons.Outlined.VerifiedUser)
        }
        DrawerGroup(R.string.main_preferences) {
            DrawerRow(R.string.main_notifications, Icons.Outlined.Notifications)
            DrawerRow(R.string.main_appearance, ImageVector.vectorResource(R.drawable.ic_sun))
            DrawerRow(R.string.main_currency_language, Icons.Outlined.Language)
        }
        DrawerGroup(R.string.main_security) {
            DrawerRow(R.string.main_security_privacy, Icons.Outlined.Lock)
            DrawerRow(R.string.main_connected_devices, Icons.Outlined.PhoneAndroid)
        }
        DrawerGroup(R.string.main_support) {
            DrawerRow(
                R.string.main_help_center,
                ImageVector.vectorResource(R.drawable.ic_help_outline)
            )
            DrawerRow(R.string.main_about, Icons.Outlined.Info)
        }
        HorizontalDivider(color = purple05.copy(alpha = 0.2f))
        DrawerRow(
            R.string.main_sign_out,
            ImageVector.vectorResource(R.drawable.ic_logout),
            color = red2
        )
        Text(
            text = stringResource(R.string.main_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.labelSmall,
            color = purple2
        )
    }
}

@Composable
private fun DrawerIdentity(profileFocus: FocusRequester, preview: Boolean) {
    val wordmark = stringResource(R.string.main_wordmark)

    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Text(
            text = buildAnnotatedString {
                append(wordmark.dropLast(1))
                appendInlineContent("accentDot", alternateText = wordmark.takeLast(1))
            },
            inlineContent = mapOf(
                "accentDot" to InlineTextContent(
                    placeholder = Placeholder(
                        width = 0.26.em,
                        height = 0.18.em,
                        placeholderVerticalAlign = PlaceholderVerticalAlign.AboveBaseline
                    )
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val radius = size.height / 2f
                        drawCircle(
                            color = mainDrawerWordmarkAccent,
                            radius = radius,
                            center = Offset(size.width - radius, radius)
                        )
                    }
                }
            ),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(profileFocus)
                .focusable()
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(purple05.copy(alpha = 0.15f), CircleShape)
                    .semantics { hideFromAccessibility() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(
                        if (preview) R.string.main_preview_initials else R.string.main_guest_initial
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = purple05
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(
                        if (preview) R.string.main_preview_name else R.string.main_guest
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = purple05
                )
                if (preview) {
                    Text(
                        text = stringResource(R.string.main_preview_verified),
                        style = MaterialTheme.typography.bodySmall,
                        color = mainDrawerVerified
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerGroup(title: Int, content: @Composable () -> Unit) {
    Column {
        Text(
            text = stringResource(title),
            modifier = Modifier
                .padding(bottom = 4.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.labelMedium,
            color = purple2
        )
        content()
    }
}

@Composable
private fun DrawerRow(
    label: Int,
    icon: ImageVector,
    color: Color = purple05,
    highlighted: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .background(
                if (highlighted) purple05.copy(alpha = 0.15f) else Color.Transparent,
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = color)
        Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, color = color)
    }
}

@ThemePreviews
@Composable
private fun PreviewMainDrawerContent() {
    TradingPreview {
        Box(Modifier
            .width(272.dp)
            .height(760.dp)
            .background(mainDrawerBackground)) {
            MainDrawerContent(profileFocus = remember { FocusRequester() }, preview = true)
        }
    }
}
