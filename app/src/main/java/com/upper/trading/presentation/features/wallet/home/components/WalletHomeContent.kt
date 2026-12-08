package com.upper.trading.presentation.features.wallet.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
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

private val sectionShape = RoundedCornerShape(6.dp)
private val allocationRing = GenericShape { size, _ ->
    fillType = PathFillType.EvenOdd
    val inset = size.minDimension * 0.13f
    addOval(Rect(0f, 0f, size.width, size.height))
    addOval(Rect(inset, inset, size.width - inset, size.height - inset))
}

@Composable
internal fun WalletHomeContent(
    shimmer: SharedShimmer?,
    modifier: Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ShimmerTextSlot(R.string.main_preview_balance, shimmer, MaterialTheme.typography.headlineMedium, 154.dp)
            Box(
                modifier = Modifier.background(
                    color = if (shimmer == null) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = sectionShape
                )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                ShimmerTextSlot(R.string.main_preview_date, shimmer, MaterialTheme.typography.labelSmall, 80.dp)
            }
        }
        StaticSectionTabs(R.string.main_review, R.string.main_cryptocurrency, R.string.main_nft, shimmer = shimmer)
        if (shimmer != null) {
            SkeletonTextLine(R.string.main_statistics, shimmer, MaterialTheme.typography.titleSmall, Modifier.width(78.dp))
        } else {
            Text(stringResource(R.string.main_statistics), style = MaterialTheme.typography.titleSmall)
        }
        ShimmerShapeSlot(shimmer, Modifier.fillMaxWidth().height(120.dp), sectionShape)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WalletAssetCard(R.string.main_cryptocurrency, R.string.main_preview_asset_balance, shimmer)
            WalletAssetCard(R.string.main_nft, R.string.main_preview_nft_balance, shimmer)
        }
        if (shimmer != null) {
            WalletActionSkeleton(shimmer)
        } else {
            Button(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = sectionShape) {
                Text(stringResource(R.string.main_buy))
            }
        }
        WalletAllocationCard(shimmer)
        if (shimmer != null) {
            SkeletonTextLine(R.string.main_strategies, shimmer, MaterialTheme.typography.titleMedium, Modifier.width(148.dp))
            SkeletonSearchFilter(shimmer)
        } else {
            Text(stringResource(R.string.main_strategies), style = MaterialTheme.typography.titleMedium)
            StaticSearchFilter()
        }
        repeat(4) {
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, sectionShape)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShimmerShapeSlot(shimmer, Modifier.size(52.dp), sectionShape)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ShimmerTextSlot(R.string.main_preview_strategy, shimmer, MaterialTheme.typography.titleSmall, 110.dp)
                    ShimmerTextSlot(
                        R.string.main_preview_strategy_description, shimmer,
                        MaterialTheme.typography.bodySmall, 152.dp, lines = 2
                    )
                }
            }
        }
        if (shimmer != null) {
            WalletActionSkeleton(shimmer)
        } else {
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = sectionShape) {
                Text(stringResource(R.string.main_view_all))
            }
        }
    }
}

@Composable
private fun WalletActionSkeleton(shimmer: SharedShimmer) {
    Box(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        contentAlignment = Alignment.Center
    ) {
        ShimmerShapeSlot(shimmer, Modifier.fillMaxWidth().height(ButtonDefaults.MinHeight), sectionShape)
    }
}

@Composable
private fun WalletAssetCard(label: Int, value: Int, shimmer: SharedShimmer?) {
    Column(
        modifier = Modifier.width(192.dp).background(MaterialTheme.colorScheme.surface, sectionShape).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ShimmerTextSlot(label, shimmer, MaterialTheme.typography.titleSmall, 96.dp)
        ShimmerTextSlot(value, shimmer, MaterialTheme.typography.titleLarge, 88.dp)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerTextSlot(R.string.main_portfolio_share, shimmer, MaterialTheme.typography.labelSmall, 76.dp)
            ShimmerTextSlot(R.string.main_preview_share, shimmer, MaterialTheme.typography.labelSmall, 44.dp)
        }
        ShimmerShapeSlot(shimmer, Modifier.fillMaxWidth().height(4.dp), sectionShape)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) { ShimmerShapeSlot(shimmer, Modifier.size(22.dp), sectionShape) }
        }
    }
}

@Composable
private fun WalletAllocationCard(shimmer: SharedShimmer?) {
    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, sectionShape).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ShimmerTextSlot(
                text = R.string.main_blockchain,
                shimmer = shimmer,
                style = MaterialTheme.typography.titleSmall,
                width = 120.dp
            )
            ShimmerTextSlot(
                text = R.string.main_view_all,
                shimmer = shimmer,
                style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.primary),
                width = 46.dp
            )
        }
        Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            if (shimmer != null) {
                ShimmerShapeSlot(shimmer, Modifier.fillMaxSize(), CircleShape)
            } else {
                ShimmerShapeSlot(shimmer = null, Modifier.fillMaxSize(), allocationRing)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ShimmerTextSlot(R.string.main_preview_networks, shimmer = null, MaterialTheme.typography.labelSmall, 52.dp)
                    ShimmerTextSlot(R.string.main_preview_network_count, shimmer = null, MaterialTheme.typography.titleMedium, 16.dp)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                R.string.main_preview_ethereum,
                R.string.main_preview_cardano,
                R.string.main_preview_tether
            ).forEach { asset ->
                ShimmerTextSlot(asset, shimmer, MaterialTheme.typography.labelSmall, 50.dp)
            }
        }
    }
}
