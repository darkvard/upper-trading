package com.upper.trading.presentation.components.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
import com.upper.trading.presentation.components.shimmer.SkeletonTextLine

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
    shimmer: SharedShimmer? = null,
    onTabSelected: ((Int) -> Unit)? = null,
) {
    if (shimmer != null) {
        SkeletonSectionTabs(shimmer, labels)
        return
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth()
                .then(if (onTabSelected != null) Modifier.selectableGroup() else Modifier),
            horizontalArrangement = Arrangement.spacedBy(controlSpacing)
        ) {
            labels.forEachIndexed { index, label ->
                Column(
                    modifier = Modifier.weight(1f).then(
                        if (onTabSelected != null) {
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
                    Text(
                        text = stringResource(label),
                        modifier = Modifier.padding(vertical = tabVerticalPadding),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (index == selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                    )
                    if (index == selected) {
                        HorizontalDivider(thickness = tabIndicatorHeight, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        HorizontalDivider()
    }
}

/** Reserves the footprint of the content tabs without rendering labels or tab indicators. */
@Composable
private fun SkeletonSectionTabs(shimmer: SharedShimmer, labels: IntArray) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(controlSpacing)
        ) {
            labels.forEach { label ->
                Box(
                    modifier = Modifier.weight(1f).padding(vertical = tabVerticalPadding),
                    contentAlignment = Alignment.Center
                ) {
                    SkeletonTextLine(label, shimmer, MaterialTheme.typography.labelMedium, Modifier.fillMaxWidth(0.48f))
                }
            }
        }
        Spacer(Modifier.height(tabIndicatorHeight))
        Spacer(Modifier.height(1.dp))
    }
}

/** Renders the search and filter chrome for available content. */
@Composable
internal fun StaticSearchFilter() {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(controlSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(searchControlHeight)
                .border(1.dp, colors.outline, controlShape)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.main_search),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Icon(painterResource(R.drawable.ic_search), contentDescription = null, modifier = Modifier.size(20.dp))
        }
        Box(
            modifier = Modifier.size(searchControlHeight).border(1.dp, colors.outline, controlShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_filter_outline),
                contentDescription = stringResource(R.string.main_filter),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Reserves the search and filter bounds while the screen has no content. */
@Composable
internal fun SkeletonSearchFilter(shimmer: SharedShimmer, controlHeight: Dp = searchControlHeight) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(controlSpacing)
    ) {
        ShimmerShapeSlot(shimmer, Modifier.weight(1f).height(controlHeight), controlShape)
        ShimmerShapeSlot(shimmer, Modifier.size(controlHeight), controlShape)
    }
}

@ThemePreviews
@Composable
private fun StaticSectionTabsComponent() {
    TradingPreview {
        StaticSectionTabs(R.string.main_all, R.string.main_cryptocurrency, R.string.main_favorites, selected = 1)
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
        LoadingContent { shimmer, loadingModifier ->
            Column(
                modifier = loadingModifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkeletonSectionTabs(shimmer, intArrayOf(R.string.main_all, R.string.main_cryptocurrency, R.string.main_favorites))
                SkeletonSearchFilter(shimmer)
            }
        }
    }
}
