package com.upper.trading.presentation.features.account.address.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.domain.model.Country
import com.upper.trading.presentation.components.shimmer.AppShimmerBox
import com.upper.trading.presentation.components.textfield.CountryDropdownIcon

/** Displays the labeled country picker field or its shimmer skeleton while loading. */
@Composable
fun CountrySelectorField(
    selectedCountry: Country,
    isExpanded: Boolean,
    isLoading: Boolean,
    onToggleBottomSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        CountrySelectorFieldShimmer(modifier = modifier)
    } else {
        CountrySelectorFieldContent(
            selectedCountry = selectedCountry,
            isExpanded = isExpanded,
            onToggleBottomSheet = onToggleBottomSheet,
            modifier = modifier
        )
    }
}

@Composable
private fun CountrySelectorFieldContent(
    selectedCountry: Country,
    isExpanded: Boolean,
    onToggleBottomSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.country_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(4.dp)
                )
                .bounceClick(onCLick = onToggleBottomSheet)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(selectedCountry.flagRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Crop
            )
            Text(
                text = selectedCountry.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            CountryDropdownIcon(
                isExpanded = isExpanded,
                onClick = onToggleBottomSheet
            )
        }
    }
}

/** Shimmer skeleton matching [CountrySelectorFieldContent]. */
@Composable
fun CountrySelectorFieldShimmer(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        AppShimmerBox(
            modifier = Modifier
                .padding(bottom = 6.dp)
                .size(width = 64.dp, height = 14.dp),
            shape = RoundedCornerShape(4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppShimmerBox(
                modifier = Modifier.size(width = 24.dp, height = 18.dp),
                shape = RoundedCornerShape(4.dp)
            )
            AppShimmerBox(
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp),
                shape = RoundedCornerShape(4.dp)
            )
            AppShimmerBox(
                modifier = Modifier.size(18.dp),
                shape = RoundedCornerShape(4.dp)
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewCountrySelectorFieldShimmer() {
    TradingPreview {
        CountrySelectorFieldShimmer(
            modifier = Modifier.padding(16.dp)
        )
    }
}
