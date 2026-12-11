package com.upper.trading.presentation.features.country.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.features.country.CountryBottomSheetDefaults
import com.upper.trading.presentation.features.country.CountryBottomSheetStyle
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
    if (!isLoading && isEmpty && searchQuery.isNotBlank()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.no_results_for_query, searchQuery),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
        return
    }

    val showPlaceholders = isLoading || isEmpty
    LoadingContent(modifier, enabled = showPlaceholders) { loadingModifier ->
        LazyColumn(
            modifier = loadingModifier,
            userScrollEnabled = !showPlaceholders,
            verticalArrangement = Arrangement.spacedBy(style.countryListSpacing),
        ) {
            if (showPlaceholders || popularCountries.isNotEmpty()) {
                item(key = POPULAR_COUNTRIES_KEY) {
                    PopularSection(style, showPlaceholders) {
                        if (showPlaceholders) {
                            placeholderChipWidths.forEach { width ->
                                PopularCountryChip(
                                    item = null,
                                    onClick = {},
                                    style = style,
                                    placeholderWidth = width
                                )
                            }
                        } else {
                            popularCountries.forEach { item ->
                                PopularCountryChip(
                                    item = item,
                                    isSelected = item.code == selectedCountry?.code,
                                    onClick = { onCountryClick(item) },
                                    style = style,
                                )
                            }
                        }
                    }
                }
            }

            if (showPlaceholders) {
                placeholderRowWidths.forEachIndexed { section, widths ->
                    item(key = "placeholder-header-$section", contentType = STICKY_HEADER_KEY) {
                        GroupHeader(text = "", isLoading = true, style = style)
                    }
                    items(
                        count = widths.size,
                        key = { index -> "placeholder-row-$section-$index" },
                        contentType = { COUNTRIES_KEY },
                    ) { index ->
                        CountryRowItem(
                            item = null,
                            onClick = {},
                            style = style,
                            placeholderWidth = widths[index]
                        )
                    }
                }
            } else {
                groupedCountries.forEach { (group, rows) ->
                    stickyHeader(
                        key = "${STICKY_HEADER_KEY}_${group}",
                        contentType = STICKY_HEADER_KEY
                    ) {
                        GroupHeader(text = group.toString(), isLoading = false, style = style)
                    }
                    items(rows, key = { it.code }, contentType = { COUNTRIES_KEY }) { item ->
                        CountryRowItem(
                            item = item,
                            isSelected = item.code == selectedCountry?.code,
                            onClick = { onCountryClick(item) },
                            style = style,
                        )
                    }
                }
            }
        }
    }
}

private val placeholderChipWidths = listOf(52.dp, 44.dp, 36.dp, 40.dp, 86.dp)
private val placeholderRowWidths = listOf(
    listOf(88.dp, 76.dp, 80.dp, 68.dp),
    listOf(96.dp, 72.dp, 64.dp, 58.dp, 78.dp),
    listOf(70.dp, 54.dp, 60.dp, 86.dp),
)

@Composable
private fun PopularSection(
    style: CountryBottomSheetStyle,
    isLoading: Boolean,
    chips: @Composable androidx.compose.foundation.layout.FlowRowScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        ShimmerSlotText(
            isLoading = isLoading,
            text = stringResource(R.string.popular_countries).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            placeholderWidth = 100.dp,
        )
        Spacer(Modifier.height(style.popularHeaderSpacingBottom))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
            verticalArrangement = Arrangement.spacedBy(style.popularChipSpacing),
            content = chips,
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = style.dividerPaddingVertical),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun GroupHeader(text: String, isLoading: Boolean, style: CountryBottomSheetStyle) {
    ShimmerSlotText(
        isLoading = isLoading,
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                vertical = style.stickyHeaderPaddingVertical,
                horizontal = style.itemRowPaddingHorizontal
            ),
        color = MaterialTheme.colorScheme.primary,
        placeholderWidth = 14.dp,
    )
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
        CountryContent(
            groupedCountries = kotlinx.collections.immutable.persistentMapOf(),
            popularCountries = kotlinx.collections.immutable.persistentListOf(),
            selectedCountry = null,
            onCountryClick = {},
            isLoading = true,
        )
    }
}
