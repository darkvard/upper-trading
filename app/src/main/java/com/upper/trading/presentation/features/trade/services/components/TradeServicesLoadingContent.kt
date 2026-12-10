package com.upper.trading.presentation.features.trade.services.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upper.trading.R
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot

@Composable
internal fun TradeServicesLoadingContent() {
    LoadingContent(modifier = Modifier.fillMaxWidth()) { shimmer, loadingModifier ->
        Column(
            modifier = loadingModifier.padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            LoadingSection(R.string.services_market_pulse, 104.dp, shimmer) {
                MarketPulseSkeleton(shimmer)
            }
            LoadingSection(R.string.services_market_monitors, 132.dp, shimmer) {
                MarketMonitorsSkeleton(shimmer)
            }
            LoadingSection(R.string.services_activity_highlights, 144.dp, shimmer, showAction = true) {
                ActivityHighlightsSkeleton(shimmer)
            }
        }
    }
}

@Composable
private fun LoadingSection(
    title: Int,
    width: Dp,
    shimmer: SharedShimmer,
    showAction: Boolean = false,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ServicesSkeletonText(
                shimmer, title, width,
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            if (showAction) {
                ServicesSkeletonText(
                    shimmer, R.string.services_see_all, 44.dp,
                    MaterialTheme.typography.labelLarge,
                )
            }
        }
        content()
    }
}

@Composable
private fun MarketPulseSkeleton(shimmer: SharedShimmer) {
    val typography = MaterialTheme.typography
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .heightIn(min = 104.dp).padding(top = 6.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ServicesSkeletonText(shimmer, R.string.services_market_breadth, 110.dp, typography.titleSmall)
            Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                ShimmerShapeSlot(shimmer, Modifier.size(18.dp), CircleShape)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            repeat(2) {
                ServicesSkeletonText(
                    shimmer, R.string.market_price_unavailable, 40.dp,
                    typography.headlineSmall.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
                )
            }
        }
        ShimmerShapeSlot(
            shimmer, Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(8.dp),
            RoundedCornerShape(4.dp),
        )
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ServicesSkeletonText(shimmer, R.string.services_advancing, 62.dp, typography.bodySmall)
            ServicesSkeletonText(shimmer, R.string.services_declining, 56.dp, typography.bodySmall)
        }
    }
}

@Composable
private fun MarketMonitorsSkeleton(shimmer: SharedShimmer) {
    val typography = MaterialTheme.typography
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(2) {
                    Row(
                        Modifier.weight(1f)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ShimmerShapeSlot(shimmer, Modifier.size(36.dp), RoundedCornerShape(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ServicesSkeletonText(shimmer, R.string.services_market_depth, 76.dp, typography.titleSmall)
                            ServicesSkeletonText(shimmer, R.string.services_market_depth_description, 88.dp, typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ActivityHighlightsSkeleton(shimmer: SharedShimmer) {
    val typography = MaterialTheme.typography
    BoxWithConstraints {
        HorizontalPager(
            state = rememberPagerState(pageCount = { 2 }),
            pageSize = PageSize.Fixed(maxWidth * 0.8f),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            verticalAlignment = Alignment.Top,
            userScrollEnabled = false,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ShimmerShapeSlot(shimmer, Modifier.size(36.dp), RoundedCornerShape(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ServicesSkeletonText(shimmer, R.string.main_preview_asset_symbol, 46.dp, typography.titleSmall)
                            ServicesSkeletonText(shimmer, R.string.market_category_crypto, 36.dp, typography.bodySmall)
                        }
                        Column(
                            Modifier.weight(1.5f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            ServicesSkeletonText(
                                shimmer, R.string.market_price_unavailable, 46.dp,
                                typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                            ServicesSkeletonText(
                                shimmer, R.string.services_highlight_price_movement, 100.dp, typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Reserves the real line height while drawing a shorter, centered placeholder. */
@Composable
private fun ServicesSkeletonText(shimmer: SharedShimmer, text: Int, width: Dp, style: TextStyle) {
    val measuredLine = rememberTextMeasurer().measure(stringResource(text), style, maxLines = 1)
    val lineHeight = with(LocalDensity.current) { measuredLine.size.height.toDp() }
    Box(Modifier.width(width).height(lineHeight), contentAlignment = Alignment.CenterStart) {
        ShimmerShapeSlot(
            shimmer, Modifier.fillMaxWidth().height(lineHeight * 0.55f), RoundedCornerShape(4.dp),
        )
    }
}
