package com.upper.trading.presentation.features.account.address.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.components.textfield.AppTextFieldDefault
import com.upper.trading.presentation.components.textfield.CountryDropdownIcon

/** Displays the labeled country picker field with inner shimmer content while loading. */
@Composable
fun CountrySelectorField(
    selectedCountry: Country,
    isExpanded: Boolean,
    isLoading: Boolean,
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

        LoadingContent(enabled = isLoading) { loadingModifier ->
            Row(
                modifier = loadingModifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .then(
                        if (isLoading) Modifier
                        else Modifier.bounceClick(onCLick = onToggleBottomSheet)
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Shimmer(
                    isLoading,
                    RoundedCornerShape(4.dp),
                    Modifier.size(24.dp, 18.dp),
                    Modifier.size(24.dp)
                ) {
                    Image(
                        painter = painterResource(selectedCountry.flagRes),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
                ShimmerSlotText(
                    isLoading = isLoading,
                    text = selectedCountry.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    placeholderWidth = 96.dp,
                )
                Shimmer(
                    isLoading, RoundedCornerShape(4.dp), Modifier.fillMaxSize(),
                    Modifier.size(AppTextFieldDefault.style.iconSize),
                ) {
                    CountryDropdownIcon(isExpanded = isExpanded, onClick = onToggleBottomSheet)
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewCountrySelectorFieldComparison() {
    TradingPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CountrySelectorField(
                selectedCountry = Country(),
                isExpanded = false,
                isLoading = false,
                onToggleBottomSheet = {}
            )
            CountrySelectorField(
                selectedCountry = Country(),
                isExpanded = false,
                isLoading = true,
                onToggleBottomSheet = {}
            )
        }
    }
}
