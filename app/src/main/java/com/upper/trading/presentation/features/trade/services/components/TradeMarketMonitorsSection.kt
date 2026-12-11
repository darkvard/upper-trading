package com.upper.trading.presentation.features.trade.services.components

import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.features.trade.services.TradeServicesIntent
import com.upper.trading.presentation.features.trade.services.MarketMonitorType
import com.upper.trading.presentation.components.layout.SectionColumn
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.purple7
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview

@Composable
internal fun MarketMonitorsSection(
    onIntent: (TradeServicesIntent) -> Unit,
    isLoading: Boolean = false
) {
    SectionColumn(
        title = stringResource(R.string.services_market_monitors),
        isLoading = isLoading
    ) {
        val monitors = remember {
            listOf(
                MonitorSpec(
                    MarketMonitorType.MARKET_DEPTH,
                    Icons.Outlined.Layers,
                    R.string.services_market_depth,
                    R.string.services_market_depth_description
                ),
                MonitorSpec(
                    MarketMonitorType.VOLATILITY,
                    Icons.Outlined.ShowChart,
                    R.string.services_volatility,
                    R.string.services_volatility_description
                ),
                MonitorSpec(
                    MarketMonitorType.VOLUME,
                    Icons.Outlined.BarChart,
                    R.string.services_volume_monitor,
                    R.string.services_volume_monitor_description
                ),
                MonitorSpec(
                    MarketMonitorType.SESSIONS,
                    Icons.Outlined.AccessTime,
                    R.string.services_market_sessions,
                    R.string.services_market_sessions_description
                ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            monitors.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { monitor ->
                        MonitorCard(monitor, Modifier
                            .weight(1f)
                            .fillMaxHeight(), isLoading) {
                            onIntent(TradeServicesIntent.MonitorClick(monitor.type))
                        }
                    }
                }
            }
        }
    }
}

private data class MonitorSpec(
    val type: MarketMonitorType,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val titleRes: Int,
    val descriptionRes: Int,
)

@Composable
private fun MonitorCard(
    monitor: MonitorSpec,
    modifier: Modifier,
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .then(
                if (isLoading) Modifier else Modifier.clickable(
                    role = Role.Button,
                    onClick = onClick
                )
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Shimmer(
            isLoading,
            RoundedCornerShape(10.dp),
            Modifier.fillMaxSize(),
            Modifier.size(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (LocalIsDarkTheme.current) {
                            lerp(purple7, MaterialTheme.colorScheme.surface, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    monitor.icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.White
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ShimmerSlotText(
                isLoading, stringResource(monitor.titleRes),
                modifier = Modifier.basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall,
            )
            ShimmerSlotText(
                isLoading, stringResource(monitor.descriptionRes),
                modifier = Modifier.basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketMonitorsSection() {
    TradingPreview {
        MarketMonitorsSection(onIntent = {})
    }
}
