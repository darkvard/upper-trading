package com.upper.trading.presentation.features.trade.markets.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.presentation.components.layout.SkeletonSearchFilter
import com.upper.trading.presentation.components.layout.StaticSearchFilter
import com.upper.trading.presentation.components.layout.StaticSectionTabs
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
import com.upper.trading.presentation.components.shimmer.ShimmerTextSlot
import com.upper.trading.presentation.components.shimmer.SkeletonTextLine

@Composable
internal fun MarketsContent(shimmer: SharedShimmer?, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (shimmer != null) {
            SkeletonTextLine(R.string.main_market, shimmer, MaterialTheme.typography.titleLarge, Modifier.width(92.dp))
        } else {
            Text(stringResource(R.string.main_market), style = MaterialTheme.typography.titleLarge)
        }
        StaticSectionTabs(
            R.string.main_all,
            R.string.main_cryptocurrency,
            R.string.main_favorites,
            selected = 1,
            shimmer = shimmer
        )
        if (shimmer != null) {
            SkeletonSearchFilter(shimmer)
        } else {
            StaticSearchFilter()
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(8) {
                MarketPreviewRow(shimmer)
            }
        }
    }
}

@Composable
private fun MarketPreviewRow(shimmer: SharedShimmer?) {
    val shape = RoundedCornerShape(4.dp)
    val typography = MaterialTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerShapeSlot(shimmer, Modifier.size(40.dp), shape)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            ShimmerTextSlot(R.string.main_preview_asset_symbol, shimmer, typography.titleSmall, 42.dp)
            ShimmerTextSlot(R.string.main_preview_asset_name, shimmer, typography.bodySmall, 60.dp)
        }
        Column(
            modifier = Modifier.widthIn(min = 84.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            ShimmerTextSlot(R.string.main_preview_change, shimmer, typography.bodySmall, 40.dp)
            ShimmerTextSlot(R.string.main_preview_price, shimmer, typography.titleSmall, 72.dp)
        }
    }
}
