package com.upper.trading.presentation.features.main.screen.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.features.main.screen.MainModule
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.darkMainHeaderColors
import com.upper.trading.presentation.theme.lightMainHeaderColors
import kotlinx.collections.immutable.persistentListOf

private val mainModules = persistentListOf(
    MainModule.Trade,
    MainModule.Wallet,
    MainModule.Analytics
)

@Composable
internal fun MainHeader(
    module: MainModule,
    onModuleSelected: (MainModule) -> Unit,
    onOpenDrawer: () -> Unit,
    onNotificationClick: (() -> Unit)?,
    menuFocus: FocusRequester = FocusRequester.Default,
    preview: Boolean
) {
    val colors = if (LocalIsDarkTheme.current) darkMainHeaderColors else lightMainHeaderColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                )
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MainHeaderAction(
            icon = Icons.Rounded.Menu,
            label = stringResource(R.string.main_open_menu),
            containerColor = colors.controlContainer,
            iconColor = colors.icon,
            onClick = onOpenDrawer,
            modifier = Modifier.focusRequester(menuFocus)
        )
        MainModuleTabs(
            module = module,
            onModuleSelected = onModuleSelected,
            containerColor = colors.controlContainer,
            selectedBackground = colors.selectedContainer,
            selectedTextColor = colors.selectedText,
            inactiveTextColor = colors.inactiveText,
            modifier = Modifier.weight(1f)
        )
        MainHeaderAction(
            icon = Icons.Outlined.NotificationsNone,
            label = stringResource(R.string.main_notifications),
            containerColor = colors.controlContainer,
            iconColor = colors.icon,
            onClick = onNotificationClick,
            showDot = preview
        )
    }
}

/** Gives both header actions identical visual bounds and touch targets. */
@Composable
private fun MainHeaderAction(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconColor: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showDot: Boolean = false
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                interactionSource = null,
                indication = null,
                enabled = onClick != null,
                role = Role.Button,
                onClick = { onClick?.invoke() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(containerColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            BadgedBox(badge = {
                if (showDot) Badge(containerColor = MaterialTheme.colorScheme.error)
            }) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(22.dp),
                    tint = iconColor
                )
            }
        }
    }
}

@Composable
private fun MainModuleTabs(
    module: MainModule,
    onModuleSelected: (MainModule) -> Unit,
    containerColor: Color,
    selectedBackground: Color,
    selectedTextColor: Color,
    inactiveTextColor: Color,
    modifier: Modifier = Modifier
) {
    val containerVerticalInset = 3.dp
    val innerPadding = 4.dp
    val indicatorIndex by animateFloatAsState(
        targetValue = mainModules.indexOf(module).toFloat(),
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.92f),
        label = "MainTabIndicator"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .drawWithCache {
                val verticalInset = containerVerticalInset.roundToPx().toFloat()
                val innerInset = innerPadding.roundToPx().toFloat()
                val containerHeight = (size.height - verticalInset * 2).coerceAtLeast(0f)
                val tabWidth = ((size.width - innerInset * 2) / mainModules.size)
                    .coerceAtLeast(0f)
                val indicatorSize = Size(tabWidth, (containerHeight - innerInset * 2).coerceAtLeast(0f))
                val containerRadius = CornerRadius(12.dp.toPx())
                val indicatorRadius = CornerRadius(8.dp.toPx())

                onDrawBehind {
                    drawRoundRect(
                        color = containerColor,
                        topLeft = Offset(0f, verticalInset),
                        size = Size(size.width, containerHeight),
                        cornerRadius = containerRadius
                    )
                    val offsetFromStart = innerInset + tabWidth * indicatorIndex
                    drawRoundRect(
                        color = selectedBackground,
                        topLeft = Offset(
                            x = if (layoutDirection == LayoutDirection.Ltr) {
                                offsetFromStart
                            } else {
                                size.width - tabWidth - offsetFromStart
                            },
                            y = verticalInset + innerInset
                        ),
                        size = indicatorSize,
                        cornerRadius = indicatorRadius
                    )
                }
            }
            .selectableGroup()
            .padding(horizontal = innerPadding)
    ) {
        mainModules.forEach { item ->
            val isSelected = item == module
            val textColor by animateColorAsState(
                targetValue = if (isSelected) selectedTextColor else inactiveTextColor,
                animationSpec = tween(durationMillis = 200),
                label = "MainTabText"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = isSelected,
                        interactionSource = null,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onModuleSelected(item) }
                    )
                    .padding(
                        horizontal = 2.dp,
                        vertical = containerVerticalInset + innerPadding
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(
                        when (item) {
                            MainModule.Trade -> R.string.main_trade
                            MainModule.Wallet -> R.string.main_wallet
                            MainModule.Analytics -> R.string.main_analytics
                        }
                    ),
                    color = textColor,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewMainHeader() {
    TradingPreview {
        var module by remember { mutableStateOf(MainModule.Wallet) }
        MainHeader(
            module = module,
            onModuleSelected = { module = it },
            onOpenDrawer = {},
            onNotificationClick = {},
            preview = true
        )
    }
}
