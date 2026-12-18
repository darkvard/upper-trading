package com.upper.trading.presentation.components.button

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.core.utils.scaleClick
import com.upper.trading.presentation.theme.AppColor

@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 40.dp,
    color: Color = AppColor.primarySurface,
    shape: Shape = RoundedCornerShape(4.dp),
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    leadingIcon: (@Composable () -> Unit)? = null,
    isThrottled: Boolean = true,
    autoDismissKeyboard: Boolean = true
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(isLoading) {
        if (isLoading && autoDismissKeyboard) {
            keyboardController?.hide()
            focusManager.clearFocus()
        }
    }

    val isClickable = enabled && !isLoading
    val handleClick = {
        if (autoDismissKeyboard) {
            keyboardController?.hide()
            focusManager.clearFocus()
        }
        onClick()
    }

    val clickModifier = if (isThrottled) {
        Modifier.bounceClick(enabled = isClickable) { handleClick() }
    } else {
        Modifier.scaleClick { if (isClickable) handleClick() }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(clickModifier)
            .alpha(if (isClickable) 1f else 0.45f)
            .background(
                color = color,
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isLoading,
            label = "button_loading_transition"
        ) { loading ->
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (leadingIcon != null) leadingIcon()
                    Text(
                        text = text,
                        color = Color.White,
                        style = textStyle
                    )
                }
            }
        }
    }
}

@Composable
fun AppSocialButton(
    text: String,
    icon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    color: Color = MaterialTheme.colorScheme.surface,
    shape: Shape = RoundedCornerShape(4.dp),
    style: TextStyle = MaterialTheme.typography.titleMedium,
    isThrottled: Boolean = true
) {
    val clickModifier = if (isThrottled) {
        Modifier.bounceClick(onCLick = onClick)
    } else {
        Modifier.scaleClick(onClick = onClick)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(clickModifier)
            .background(color = color, shape = shape),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.padding(horizontal = 4.dp))

        Text(
            text = text,
            style = style,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun IconLabelButton(
    painter: Painter,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(4.dp)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun AppIconButton(
    imageVector: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    iconTint: Color = MaterialTheme.colorScheme.onBackground,
    visualSize: Dp = 48.dp,
    containerShape: Shape = RoundedCornerShape(8.dp),
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(visualSize).background(backgroundColor, containerShape))
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@ThemePreviews
@Composable
fun PreviewAppPrimaryButton() {
    TradingPreview {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppPrimaryButton(
                text = "Next", onClick = {

                }
            )

            AppSocialButton(
                text = "Google",
                icon = painterResource(R.drawable.ic_google),
                onClick = {

                }
            )

            AppSocialButton(
                text = "Apple",
                icon = painterResource(R.drawable.ic_apple),
                onClick = {

                }
            )

            IconLabelButton(
                painter = painterResource(R.drawable.ic_camera),
                title = "Camera",
                onClick = {}
            )

            AppIconButton(
                imageVector = Icons.Rounded.Star,
                iconTint = AppColor.attention,
                onClick = {

                }
            )
        }

    }
}
