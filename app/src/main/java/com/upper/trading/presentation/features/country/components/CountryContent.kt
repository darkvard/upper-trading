package com.upper.trading.presentation.features.country.components

import com.upper.trading.presentation.features.country.CountryBottomSheetDefaults
import com.upper.trading.presentation.features.country.CountryBottomSheetStyle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.data.local.datasource.CountryLocalDataSource
import com.upper.trading.domain.model.Country
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentList

private const val POPULAR_COUNTRIES_KEY = "POPULAR_COUNTRIES_KEY"
private const val STICKY_HEADER_KEY = "STICKY_HEADER_KEY"
private const val COUNTRIES_KEY = "COUNTRIES_KEY"

@Composable
fun CountryContent(
    groupedCountries: ImmutableMap<Char, List<Country>>,
    popularCountries: ImmutableList<Country>,
    selectedCountry: Country?,
    onCountryClick: (Country) -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    isLoading: Boolean = false,
    style: CountryBottomSheetStyle = CountryBottomSheetDefaults.style
) {
    val isEmpty = popularCountries.isEmpty() && groupedCountries.isEmpty()

    if (isLoading) {
        CountryShimmerContent(
            style = style,
            modifier = modifier
        )
    } else if (isEmpty && searchQuery.isNotBlank()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.no_results_for_query, searchQuery),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    } else if (isEmpty) {
        CountryShimmerContent(
            style = style,
            modifier = modifier
        )
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(style.countryListSpacing)
        ) {
            if (popularCountries.isNotEmpty()) {
                popularCountryHeader(
                    items = popularCountries,
                    itemSelected = selectedCountry,
                    onClick = onCountryClick,
                    style = style
                )
            }

            stickyHeaderWithCountrySection(
                groupedCountries = groupedCountries,
                selectedCountry = selectedCountry,
                onCountryClick = onCountryClick,
                style = style
            )
        }
    }
}

@Composable
private fun CountryShimmerContent(
    style: CountryBottomSheetStyle,
    modifier: Modifier = Modifier
) {
    val shimmerSections = remember {
        listOf(
            listOf(88.dp, 76.dp, 80.dp, 68.dp),
            listOf(96.dp, 72.dp, 64.dp, 58.dp, 78.dp),
            listOf(70.dp, 54.dp, 60.dp, 86.dp)
        )
    }

    LoadingContent(modifier) { shimmer, loadingModifier ->
        LazyColumn(
            modifier = loadingModifier,
            userScrollEnabled = false,
            verticalArrangement = Arrangement.spacedBy(style.countryListSpacing)
        ) {
            item(key = "SHIMMER_POPULAR") {
                CountryPopularSectionShimmer(shimmer = shimmer, style = style)
            }

            shimmerSections.forEachIndexed { sectionIndex, nameWidths ->
                item(key = "SHIMMER_HEADER_$sectionIndex") {
                    CountryGroupHeaderShimmer(shimmer = shimmer, style = style)
                }

                items(
                    count = nameWidths.size,
                    key = { rowIndex -> "SHIMMER_ROW_${sectionIndex}_$rowIndex" }
                ) { rowIndex ->
                    CountryRowItemShimmer(
                        shimmer = shimmer,
                        nameWidth = nameWidths[rowIndex],
                        style = style
                    )
                }
            }
        }
    }
}

/** Shimmer skeleton matching the Popular Countries header, chips, and divider. */
@Composable
private fun CountryPopularSectionShimmer(
    shimmer: SharedShimmer,
    style: CountryBottomSheetStyle,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.popular_countries).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(style.popularHeaderSpacingBottom))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
            verticalArrangement = Arrangement.spacedBy(style.popularChipSpacing)
        ) {
            listOf(52.dp, 44.dp, 36.dp, 40.dp, 86.dp).forEach { chipWidth ->
                PopularCountryChipShimmer(
                    shimmer = shimmer,
                    labelWidth = chipWidth,
                    style = style
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = style.dividerPaddingVertical),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

/** Shimmer skeleton matching the alphabetical group sticky header. */
@Composable
private fun CountryGroupHeaderShimmer(
    shimmer: SharedShimmer,
    style: CountryBottomSheetStyle,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                vertical = style.stickyHeaderPaddingVertical,
                horizontal = style.itemRowPaddingHorizontal
            )
    ) {
        ShimmerShapeSlot(
            shimmer = shimmer,
            modifier = Modifier.size(width = 14.dp, height = 16.dp),
            shape = RoundedCornerShape(4.dp)
        )
    }
}

private fun LazyListScope.popularCountryHeader(
    items: ImmutableList<Country>,
    itemSelected: Country? = null,
    onClick: (Country) -> Unit,
    modifier: Modifier = Modifier,
    style: CountryBottomSheetStyle = CountryBottomSheetDefaults.style
) {
    item(key = POPULAR_COUNTRIES_KEY) {
        Column(
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.popular_countries).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(style.popularHeaderSpacingBottom))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
                verticalArrangement = Arrangement.spacedBy(style.popularChipSpacing)
            ) {
                items.forEach { country ->
                    PopularCountryChip(
                        item = country,
                        isSelected = country.code == itemSelected?.code,
                        onClick = { onClick(country) },
                        style = style
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = style.dividerPaddingVertical),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

private fun LazyListScope.stickyHeaderWithCountrySection(
    groupedCountries: ImmutableMap<Char, List<Country>>,
    selectedCountry: Country? = null,
    onCountryClick: (Country) -> Unit,
    modifier: Modifier = Modifier,
    style: CountryBottomSheetStyle = CountryBottomSheetDefaults.style
) {
    groupedCountries.forEach { (group, countries) ->
        stickyHeader(
            key = "${STICKY_HEADER_KEY}_$group",
            contentType = STICKY_HEADER_KEY
        ) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(
                        vertical = style.stickyHeaderPaddingVertical,
                        horizontal = style.itemRowPaddingHorizontal
                    )
            ) {
                Text(
                    text = group.toString(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        items(
            count = countries.size,
            key = { index -> countries[index].code },
            contentType = { COUNTRIES_KEY }
        ) { index ->
            val country = countries[index]
            CountryRowItem(
                item = country,
                isSelected = country.code == selectedCountry?.code,
                onClick = { onCountryClick(country) },
                style = style
            )
        }
    }
}

@ThemePreviews
@Composable
fun PreviewCountryContent() {
    TradingPreview {
        val countries = remember {
            mockGroupedCountries()
        }

        val popularCountries = remember(countries) {
            mockPopularCountries()
        }

        CountryContent(
            groupedCountries = countries,
            popularCountries = popularCountries,
            selectedCountry = popularCountries.firstOrNull(),
            onCountryClick = { }
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewCountryShimmerContent() {
    TradingPreview {
        CountryShimmerContent(
            style = CountryBottomSheetDefaults.style,
            modifier = Modifier.padding(16.dp)
        )
    }
}


fun mockPopularCountries(): ImmutableList<Country> {
    return CountryLocalDataSource.POPULAR_COUNTRY.toPersistentList()
}

fun mockGroupedCountries(): ImmutableMap<Char, List<Country>> {
    return CountryLocalDataSource.COUNTRIES
        .sortedBy { it.name.lowercase() }
        .groupBy {
            it.name.firstOrNull()?.uppercaseChar() ?: '#'
        }.toImmutableMap()
}
