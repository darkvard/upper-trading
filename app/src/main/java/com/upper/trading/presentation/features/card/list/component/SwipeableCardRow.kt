package com.upper.trading.presentation.features.card.list.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.presentation.components.bottomsheet.card.CardBrandIcon
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
import com.upper.trading.presentation.theme.AppColor
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.blueShades4
import com.upper.trading.presentation.theme.red05
import com.upper.trading.presentation.theme.red5
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val CARD_ROW_HEIGHT = 56.dp
private val DELETE_ACTION_WIDTH = 56.dp
private val CARD_CORNER_RADIUS = 10.dp

/**
 * Swipeable payment card row that smoothly reveals a trailing delete button on left-swipe
 * and snaps back closed on right-swipe.
 */
@Composable
fun SwipeableCardRow(
    card: LinkedCard,
    isRevealed: Boolean,
    onRevealChange: (Boolean) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val actionSpacingPx = with(density) { 8.dp.toPx() }
    val revealWidthPx = with(density) { DELETE_ACTION_WIDTH.toPx() } + actionSpacingPx
    val offsetX = remember { Animatable(if (isRevealed) -revealWidthPx else 0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(isRevealed, revealWidthPx) {
        val target = if (isRevealed) -revealWidthPx else 0f
        if (offsetX.value != target) {
            offsetX.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val draggableState = rememberDraggableState { delta ->
        scope.launch {
            val clamped = (offsetX.value + delta).coerceIn(-revealWidthPx, 0f)
            offsetX.snapTo(clamped)
        }
    }

    val cardBackground = if (isDark) MaterialTheme.colorScheme.surface else blueShades4
    val deleteBackground = if (isDark) AppColor.bearishSurface else red05
    val shape = RoundedCornerShape(CARD_CORNER_RADIUS)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(CARD_ROW_HEIGHT)
    ) {
        // Revealed delete button anchored at the trailing edge
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(width = DELETE_ACTION_WIDTH, height = CARD_ROW_HEIGHT)
                .clip(shape)
                .background(deleteBackground, shape)
                .bounceClick(onCLick = onDeleteClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_trash),
                contentDescription = stringResource(R.string.dialog_delete_confirm),
                tint = red5,
                modifier = Modifier.size(20.dp)
            )
        }

        // Foreground card surface
        Row(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .clip(shape)
                .background(cardBackground, shape)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = draggableState,
                    onDragStopped = { velocity ->
                        val shouldReveal = when {
                            velocity < -400f -> true
                            velocity > 400f -> false
                            else -> offsetX.value < -revealWidthPx * 0.45f
                        }
                        onRevealChange(shouldReveal)
                        val target = if (shouldReveal) -revealWidthPx else 0f
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = target,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardBrandIcon(
                iconRes = card.iconRes,
                contentDescription = card.type.displayName,
                modifier = Modifier.size(width = 28.dp, height = 20.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = formatDisplayMaskedNumber(card.maskedNumber),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Shimmer skeleton matching [SwipeableCardRow] dimensions while loading linked cards. */
@Composable
internal fun CardRowShimmer(shimmer: SharedShimmer, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(CARD_ROW_HEIGHT)
            .clip(RoundedCornerShape(CARD_CORNER_RADIUS))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ShimmerShapeSlot(
            shimmer = shimmer,
            modifier = Modifier.size(width = 28.dp, height = 20.dp),
            shape = RoundedCornerShape(4.dp)
        )
        ShimmerShapeSlot(
            shimmer = shimmer,
            modifier = Modifier
                .fillMaxWidth(0.58f)
                .height(18.dp),
            shape = RoundedCornerShape(4.dp)
        )
    }
}

private fun formatDisplayMaskedNumber(masked: String): String {
    return masked.replace("*", " * ").replace("  ", " ").trim()
}

@ThemePreviews
@Composable
private fun PreviewSwipeableCardRow() {
    TradingPreview {
        val sampleCard = LinkedCard(
            id = "1",
            type = CardType.MASTER_CARD,
            maskedNumber = "**** **** **** **34",
            nameOnCard = "ROBERT ROBSON",
            expiryMmYy = "08/28",
            isVerified = true,
            isDefault = true,
            iconRes = R.drawable.img_card_global_mastercard
        )
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SwipeableCardRow(
                card = sampleCard,
                isRevealed = false,
                onRevealChange = {},
                onDeleteClick = {}
            )
            SwipeableCardRow(
                card = sampleCard,
                isRevealed = true,
                onRevealChange = {},
                onDeleteClick = {}
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewSwipeableCardRowVsShimmer() {
    TradingPreview {
        val sampleCard = LinkedCard(
            id = "1",
            type = CardType.MASTER_CARD,
            maskedNumber = "**** **** **** **34",
            nameOnCard = "ROBERT ROBSON",
            expiryMmYy = "08/28",
            isVerified = true,
            isDefault = true,
            iconRes = R.drawable.img_card_global_mastercard
        )
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SwipeableCardRow(
                card = sampleCard,
                isRevealed = false,
                onRevealChange = {},
                onDeleteClick = {}
            )
            LoadingContent { shimmer, loadingModifier ->
                CardRowShimmer(shimmer, loadingModifier)
            }
        }
    }
}
