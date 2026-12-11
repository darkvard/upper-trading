package com.upper.trading.presentation.components.shimmer

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview

/** Matches the text height at the available width and current font scale. */
@Composable
internal fun ShimmerSlotText(
    isLoading: Boolean,
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    placeholderWidth: Dp = 56.dp,
    color: Color = if (style.color == Color.Unspecified) LocalContentColor.current else style.color,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    placeholderLines: Int = maxLines.coerceIn(1, 2),
) {
    val resolvedStyle = if (fontWeight == null) style else style.copy(fontWeight = fontWeight)
    val alignment = when (textAlign) {
        TextAlign.Center -> Alignment.Center
        TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
        else -> Alignment.CenterStart
    }
    val readyText: @Composable () -> Unit = {
        Text(
            text = text,
            style = resolvedStyle,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            color = color,
            textAlign = textAlign,
        )
    }
    if (maxLines in 2 until Int.MAX_VALUE) {
        BoxWithConstraints(modifier) {
            val sample = if (isLoading && text.isEmpty()) {
                List(placeholderLines) { "Ag" }.joinToString("\n")
            } else {
                text
            }
            val height = rememberTextMeasurer().measureTextHeight(
                text = sample,
                style = resolvedStyle,
                density = LocalDensity.current,
                maxLines = maxLines,
                maxWidthPx = constraints.maxWidth,
                overflow = TextOverflow.Ellipsis,
            )
            Shimmer(
                isLoading = isLoading,
                shape = RoundedCornerShape(4.dp),
                placeholderModifier = Modifier.width(placeholderWidth).height(height * 0.55f),
                modifier = Modifier.fillMaxWidth().heightIn(min = height),
                alignment = alignment,
                content = readyText,
            )
        }
    } else {
        val height = if (isLoading) {
            rememberTextMeasurer().measureTextHeight(
                text = text.ifEmpty { "Ag" },
                style = resolvedStyle,
                density = LocalDensity.current,
                softWrap = false,
            )
        } else {
            0.dp
        }
        Shimmer(
            isLoading = isLoading,
            shape = RoundedCornerShape(4.dp),
            placeholderModifier = Modifier.width(placeholderWidth).height(height * 0.55f),
            modifier = modifier.heightIn(min = height),
            alignment = alignment,
            content = readyText,
        )
    }
}


internal fun TextMeasurer.measureTextHeight(
    text: String,
    style: TextStyle,
    density: Density,
    maxLines: Int = 1,
    maxWidthPx: Int = Constraints.Infinity,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
): Dp = with(density) {
    measure(
        text = text,
        style = style,
        overflow = overflow,
        maxLines = maxLines,
        softWrap = softWrap,
        constraints = Constraints(maxWidth = maxWidthPx),
    ).size.height.toDp()
}

@ThemePreviews
@Composable
private fun PreviewShimmerImageRatios() {
    TradingPreview {
        LoadingContent { _ ->
            Column {
                for (ratio in listOf(1f, 16f / 9f)) {
                    Row(Modifier.fillMaxWidth()) {
                        for (loading in listOf(true, false)) {
                            Shimmer(
                                isLoading = loading,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).aspectRatio(ratio),
                                placeholderModifier = Modifier.fillMaxSize(),
                            ) {
                                Image(
                                    painterResource(R.drawable.img_crypto_btc_filled),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewShimmerMultilineText() {
    TradingPreview(modifier = Modifier.width(320.dp)) {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
            val text = stringResource(R.string.services_breadth_description)
            val style = MaterialTheme.typography.bodySmall
            LoadingContent { loadingModifier ->
                Row(
                    modifier = loadingModifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ShimmerSlotText(
                        isLoading = true,
                        text = text,
                        style = style,
                        modifier = Modifier.weight(1f),
                        placeholderWidth = 100.dp,
                        maxLines = 3,
                    )
                    ShimmerSlotText(
                        isLoading = false,
                        text = text,
                        style = style,
                        modifier = Modifier.weight(1f),
                        maxLines = 3,
                    )
                }
            }
        }
    }
}
