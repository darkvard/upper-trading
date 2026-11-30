package com.upper.trading.presentation.components.textfield

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.upper.trading.presentation.components.shimmer.AppShimmerBox

@Stable
internal interface AppTextFieldScope {
    val interactionSource: MutableInteractionSource
    val borderColor: Color
}

private class AppTextFieldScopeImpl(
    override val interactionSource: MutableInteractionSource, initialBorderColor: Color
) : AppTextFieldScope {
    override var borderColor: Color by mutableStateOf(initialBorderColor)
}

@Composable
internal fun InputTextFieldContainer(
    modifier: Modifier = Modifier,
    style: AppTextFieldStyle = AppTextFieldDefault.style,
    label: String? = null,
    headerActionText: String? = null,
    onHeaderActionClick: (() -> Unit)? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    isLoading: Boolean = false,
    content: @Composable AppTextFieldScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor = when {
        isLoading -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        isError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }

    val textFieldScope = remember(interactionSource) {
        AppTextFieldScopeImpl(interactionSource, borderColor)
    }
    textFieldScope.borderColor = borderColor

    Column(
        modifier = modifier
    ) {
        if (!label.isNullOrBlank() || (!headerActionText.isNullOrBlank() && onHeaderActionClick != null)) {
            val headerModifier = Modifier
                .fillMaxWidth()
                .padding(bottom = style.headerPaddingVertical)

            if (isLoading) {
                HeaderTextActionShimmer(
                    hasLabel = !label.isNullOrBlank(),
                    hasAction = !headerActionText.isNullOrBlank() && onHeaderActionClick != null,
                    modifier = headerModifier
                )
            } else {
                HeaderTextAction(
                    label = label,
                    headerActionText = headerActionText,
                    onHeaderActionClick = onHeaderActionClick,
                    modifier = headerModifier
                )
            }
        }

        textFieldScope.content()

        if (!isLoading && isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(style.errorPadding)
            )
        }
    }
}


@Composable
internal fun InputTextFieldFrame(
    style: AppTextFieldStyle,
    borderColor: Color,
    isLoading: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(style.cornerRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(style.inputHeight)
            .clip(shape)
            .border(
                width = style.borderWidth,
                color = borderColor,
                shape = shape
            )
            .padding(style.contentPadding),
        horizontalArrangement = Arrangement.spacedBy(style.inputFrameSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            InputTextFieldFrameShimmer(
                hasLeading = leadingContent != null,
                hasTrailing = trailingContent != null
            )
        } else {
            if (leadingContent != null) leadingContent()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterStart,
                content = content
            )

            if (trailingContent != null) trailingContent()
        }
    }
}

/** Shimmer skeleton inside [InputTextFieldFrame] preserving leading/trailing slots. */
@Composable
private fun RowScope.InputTextFieldFrameShimmer(
    hasLeading: Boolean,
    hasTrailing: Boolean
) {
    if (hasLeading) {
        AppShimmerBox(
            modifier = Modifier.size(20.dp),
            shape = CircleShape
        )
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        contentAlignment = Alignment.CenterStart
    ) {
        AppShimmerBox(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(14.dp),
            shape = RoundedCornerShape(4.dp)
        )
    }

    if (hasTrailing) {
        AppShimmerBox(
            modifier = Modifier.size(20.dp),
            shape = CircleShape
        )
    }
}

