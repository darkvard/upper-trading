package com.upper.trading.presentation.components.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText

private val controlSpacing = 8.dp
private val tabVerticalPadding = 10.dp
private val tabIndicatorHeight = 2.dp
private val searchControlHeight = 40.dp
private val controlShape = RoundedCornerShape(4.dp)

/** Displays section tabs with optional selection and their matching loading skeleton. */
@Composable
internal fun StaticSectionTabs(
    vararg labels: Int,
    selected: Int = 0,
    isLoading: Boolean = false,
    onTabSelected: ((Int) -> Unit)? = null,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (!isLoading && onTabSelected != null) Modifier.selectableGroup() else Modifier),
            horizontalArrangement = Arrangement.spacedBy(controlSpacing)
        ) {
            labels.forEachIndexed { index, label ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (!isLoading && onTabSelected != null) {
                                Modifier.selectable(
                                    selected = index == selected,
                                    role = Role.Tab,
                                    onClick = { onTabSelected(index) },
                                )
                            } else {
                                Modifier
                            }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ShimmerSlotText(
                        isLoading = isLoading,
                        text = stringResource(label),
                        modifier = Modifier.padding(vertical = tabVerticalPadding),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        color = if (index == selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                    )
                    if (index == selected) {
                        if (isLoading) Spacer(Modifier.height(tabIndicatorHeight))
                        else HorizontalDivider(
                            thickness = tabIndicatorHeight,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        if (isLoading) Spacer(Modifier.height(1.dp)) else HorizontalDivider()
    }
}

/** Renders the search and filter chrome for available content. */
@Composable
internal fun StaticSearchFilter(isLoading: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    SearchFilterSlots(isLoading, searchControlHeight, search = {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, colors.outline, controlShape)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.main_search),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Icon(
                painterResource(R.drawable.ic_search),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }, filter = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, colors.outline, controlShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_filter_outline),
                contentDescription = stringResource(R.string.main_filter),
                modifier = Modifier.size(20.dp),
            )
        }
    })
}

/** Keeps search and filter bounds stable while the controls are loading. */
@Composable
internal fun SearchFilterSlots(
    isLoading: Boolean,
    controlHeight: androidx.compose.ui.unit.Dp,
    search: @Composable () -> Unit,
    filter: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(controlSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Shimmer(
            isLoading,
            controlShape,
            Modifier.fillMaxSize(),
            Modifier
                .weight(1f)
                .height(controlHeight),
            content = search
        )
        Shimmer(
            isLoading,
            controlShape,
            Modifier.fillMaxSize(),
            Modifier.size(controlHeight),
            content = filter
        )
    }
}

@ThemePreviews
@Composable
private fun StaticSectionTabsComponent() {
    TradingPreview {
        StaticSectionTabs(
            R.string.main_all,
            R.string.main_cryptocurrency,
            R.string.main_favorites,
            selected = 1
        )
    }
}

@ThemePreviews
@Composable
private fun StaticSearchFilterComponent() {
    TradingPreview {
        Box(Modifier.padding(16.dp)) {
            StaticSearchFilter()
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewSkeletonSectionControls() {
    TradingPreview {
        LoadingContent { loadingModifier ->
            Column(
                modifier = loadingModifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StaticSectionTabs(
                    R.string.main_all,
                    R.string.main_cryptocurrency,
                    R.string.main_favorites,
                    isLoading = true
                )
                StaticSearchFilter(isLoading = true)
            }
        }
    }
}
