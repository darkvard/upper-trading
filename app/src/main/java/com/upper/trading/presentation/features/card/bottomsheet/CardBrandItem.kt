package com.upper.trading.presentation.features.card.bottomsheet

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText

@Composable
fun PopularCardChip(
    item: CardBrand?,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CardBrandBottomSheetStyle = CardBrandBottomSheetDefaults.style,
    placeholderWidth: Dp = 52.dp,
) {
    val isLoading = item == null
    val shape = RoundedCornerShape(style.itemChipCorner)
    val contentColor = getCardContentColor(isSelected)
    val backgroundColor = getCardChipBackgroundColor(isSelected)
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(color = backgroundColor, shape = shape)
            .border(width = style.itemChipBorderWidth, color = borderColor, shape = shape)
            .then(
                if (isLoading) Modifier
                else Modifier.selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            )
            .padding(
                vertical = style.itemChipPaddingVertical,
                horizontal = style.itemChipPaddingHorizontal
            ),
        horizontalArrangement = Arrangement.spacedBy(style.itemChipSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Shimmer(
            isLoading = isLoading,
            shape = RoundedCornerShape(3.dp),
            placeholderModifier = Modifier.fillMaxSize(),
            modifier = Modifier.size(style.itemChipIconWidth, style.itemChipIconHeight),
        ) {
            CardBrandIcon(
                iconRes = checkNotNull(item).iconRes,
                contentDescription = item.displayName,
                modifier = Modifier.fillMaxSize()
            )
        }

        ShimmerSlotText(
            isLoading = isLoading,
            text = item?.displayName.orEmpty(),
            placeholderWidth = placeholderWidth,
            maxLines = Int.MAX_VALUE,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}

@Composable
fun CardBrandRowItem(
    item: CardBrand?,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CardBrandBottomSheetStyle = CardBrandBottomSheetDefaults.style,
    placeholderWidth: Dp = 88.dp,
) {
    val isLoading = item == null
    val contentColor = getCardContentColor(isSelected)
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val shape = if (isSelected) RoundedCornerShape(style.itemRowCorner) else RectangleShape

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color = backgroundColor, shape = shape)
            .then(
                if (isLoading) Modifier
                else Modifier.selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            )
            .padding(
                vertical = style.itemRowPaddingVertical,
                horizontal = style.itemRowPaddingHorizontal
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Shimmer(
            isLoading = isLoading,
            shape = RoundedCornerShape(3.dp),
            placeholderModifier = Modifier.fillMaxSize(),
            modifier = Modifier.size(style.itemRowIconWidth, style.itemRowIconHeight),
        ) {
            CardBrandIcon(
                iconRes = checkNotNull(item).iconRes,
                contentDescription = item.displayName,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(style.itemRowSpacing))

        ShimmerSlotText(
            isLoading = isLoading,
            text = item?.displayName.orEmpty(),
            placeholderWidth = placeholderWidth,
            modifier = Modifier.weight(1f),
            maxLines = Int.MAX_VALUE,
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor
        )

        ShimmerSlotText(
            isLoading = isLoading,
            text = if (item == null) "" else stringResource(R.string.card_brand_cvv_digits, item.type.cvvLength),
            placeholderWidth = 58.dp,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!isLoading && isSelected) {
            Spacer(modifier = Modifier.width(style.itemRowCheckSpacing))

            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(style.itemRowCheckIconSize)
            )
        }
    }
}

@Composable
fun CardBrandIcon(
    iconRes: Int?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    if (iconRes != null) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        Icon(
            imageVector = Icons.Rounded.CreditCard,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
    }
}

@Composable
private fun getCardChipBackgroundColor(isSelected: Boolean): Color =
    if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    } else {
        MaterialTheme.colorScheme.surface
    }

@Composable
private fun getCardContentColor(isSelected: Boolean): Color =
    if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
