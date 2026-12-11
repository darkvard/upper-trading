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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.presentation.components.layout.StaticSearchFilter
import com.upper.trading.presentation.components.layout.StaticSectionTabs
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.purple4

private val sectionShape = RoundedCornerShape(6.dp)
private val allocationRing = GenericShape { size, _ ->
    fillType = PathFillType.EvenOdd
    val inset = size.minDimension * 0.13f
    addOval(Rect(0f, 0f, size.width, size.height))
    addOval(Rect(inset, inset, size.width - inset, size.height - inset))
}

@Composable
internal fun WalletHomeContent(
    isLoading: Boolean,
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
            ShimmerSlotText(isLoading, stringResource(R.string.main_preview_balance), MaterialTheme.typography.headlineMedium, placeholderWidth = 154.dp)
            Box(
                modifier = Modifier.background(
                    color = if (!isLoading) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = sectionShape
                )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                ShimmerSlotText(isLoading, stringResource(R.string.main_preview_date), MaterialTheme.typography.labelSmall, placeholderWidth = 80.dp)
            }
        }
        StaticSectionTabs(R.string.main_review, R.string.main_cryptocurrency, R.string.main_nft, isLoading = isLoading)
        ShimmerSlotText(isLoading, stringResource(R.string.main_statistics), MaterialTheme.typography.titleSmall, placeholderWidth = 78.dp)
        SampleGraphic(isLoading, Modifier.fillMaxWidth().height(120.dp), sectionShape)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WalletAssetCard(R.string.main_cryptocurrency, R.string.main_preview_asset_balance, isLoading)
            WalletAssetCard(R.string.main_nft, R.string.main_preview_nft_balance, isLoading)
        }
        Shimmer(
            isLoading, sectionShape, Modifier.fillMaxWidth().height(ButtonDefaults.MinHeight),
            Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Button(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = sectionShape) {
                Text(stringResource(R.string.main_buy))
            }
        }
        WalletAllocationCard(isLoading)
        ShimmerSlotText(isLoading, stringResource(R.string.main_strategies), MaterialTheme.typography.titleMedium, placeholderWidth = 148.dp)
        StaticSearchFilter(isLoading)
        repeat(4) {
            Row(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, sectionShape)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SampleGraphic(isLoading, Modifier.size(52.dp), sectionShape)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ShimmerSlotText(isLoading, stringResource(R.string.main_preview_strategy), MaterialTheme.typography.titleSmall, placeholderWidth = 110.dp)
                    ShimmerSlotText(isLoading, stringResource(R.string.main_preview_strategy_description), MaterialTheme.typography.bodySmall, placeholderWidth = 152.dp, maxLines = 2
                    )
                }
            }
        }
        Shimmer(
            isLoading, sectionShape, Modifier.fillMaxWidth().height(ButtonDefaults.MinHeight),
            Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = sectionShape) {
                Text(stringResource(R.string.main_view_all))
            }
        }
    }
}

@Composable
private fun WalletAssetCard(label: Int, value: Int, isLoading: Boolean) {
    Column(
        modifier = Modifier.width(192.dp).background(MaterialTheme.colorScheme.surface, sectionShape).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ShimmerSlotText(isLoading, stringResource(label), MaterialTheme.typography.titleSmall, placeholderWidth = 96.dp)
        ShimmerSlotText(isLoading, stringResource(value), MaterialTheme.typography.titleLarge, placeholderWidth = 88.dp)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerSlotText(isLoading, stringResource(R.string.main_portfolio_share), MaterialTheme.typography.labelSmall, placeholderWidth = 76.dp)
            ShimmerSlotText(isLoading, stringResource(R.string.main_preview_share), MaterialTheme.typography.labelSmall, placeholderWidth = 44.dp)
        }
        SampleGraphic(isLoading, Modifier.fillMaxWidth().height(4.dp), sectionShape)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) { SampleGraphic(isLoading, Modifier.size(22.dp), sectionShape) }
        }
    }
}

@Composable
private fun WalletAllocationCard(isLoading: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, sectionShape).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ShimmerSlotText(
                text = stringResource(R.string.main_blockchain),
                isLoading = isLoading,
                style = MaterialTheme.typography.titleSmall,
                placeholderWidth = 120.dp
            )
            ShimmerSlotText(
                text = stringResource(R.string.main_view_all),
                isLoading = isLoading,
                style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.primary),
                placeholderWidth = 46.dp
            )
        }
        Shimmer(isLoading, CircleShape, Modifier.fillMaxSize(), Modifier.size(96.dp), Alignment.Center) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                SampleGraphic(false, Modifier.fillMaxSize(), allocationRing)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.main_preview_networks), style = MaterialTheme.typography.labelSmall)
                    Text(stringResource(R.string.main_preview_network_count), style = MaterialTheme.typography.titleMedium)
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
                ShimmerSlotText(isLoading, stringResource(asset), MaterialTheme.typography.labelSmall, placeholderWidth = 50.dp)
            }
        }
    }
}


@Composable
private fun SampleGraphic(isLoading: Boolean, modifier: Modifier, shape: Shape) {
    Shimmer(isLoading, shape, Modifier.fillMaxSize(), modifier) {
        Box(
            Modifier.fillMaxSize().background(
                if (LocalIsDarkTheme.current) purple4 else MaterialTheme.colorScheme.primaryContainer,
                shape,
            ),
        )
    }
}
