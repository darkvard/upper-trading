package com.upper.trading.presentation.features.analytics.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.presentation.components.layout.SkeletonSearchFilter
import com.upper.trading.presentation.components.layout.StaticSearchFilter
import com.upper.trading.presentation.components.layout.StaticSectionTabs
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
import com.upper.trading.presentation.components.shimmer.ShimmerTextSlot

private val cardShape = RoundedCornerShape(6.dp)

@Composable
internal fun AnalyticsHomeContent(
    shimmer: SharedShimmer?,
    modifier: Modifier
) {
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerTextSlot(R.string.main_preview_chart_title, shimmer, typography.titleSmall, 86.dp)
            if (shimmer != null) {
                ShimmerShapeSlot(shimmer, Modifier.size(18.dp), RoundedCornerShape(4.dp))
            } else {
                Icon(
                    painterResource(R.drawable.ic_chart_fullscreen),
                    contentDescription = stringResource(R.string.main_expand_chart),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        ShimmerShapeSlot(shimmer, Modifier.fillMaxWidth().height(144.dp), cardShape)
        StaticSectionTabs(R.string.main_articles, R.string.main_news, shimmer = shimmer)
        if (shimmer != null) {
            SkeletonSearchFilter(shimmer)
        } else {
            StaticSearchFilter()
        }
        FeaturedArticle(shimmer)
        repeat(3) { NewsPreviewRow(shimmer) }
    }
}

@Composable
private fun FeaturedArticle(shimmer: SharedShimmer?) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (shimmer != null) colors.surface else colors.primary, cardShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            ShimmerShapeSlot(shimmer, Modifier.size(56.dp), cardShape)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ShimmerTextSlot(
                    R.string.main_preview_featured, shimmer,
                    typography.titleMedium.copy(color = colors.onPrimary), 148.dp, lines = 2
                )
                ArticleMetadata(shimmer, featured = true)
            }
        }
        ShimmerTextSlot(
            R.string.main_preview_article_description, shimmer,
            typography.bodySmall.copy(color = colors.onPrimary), 210.dp, lines = 2
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerShapeSlot(shimmer, Modifier.size(28.dp), CircleShape)
            ShimmerTextSlot(
                R.string.main_preview_author, shimmer,
                typography.labelMedium.copy(color = colors.onPrimary), 90.dp, modifier = Modifier.weight(1f)
            )
            if (shimmer != null) {
                Box(modifier = Modifier.size(width = 80.dp, height = 48.dp), contentAlignment = Alignment.Center) {
                    ShimmerShapeSlot(shimmer, Modifier.fillMaxWidth().height(ButtonDefaults.MinHeight), cardShape)
                }
            } else {
                OutlinedButton(onClick = {}, shape = cardShape) {
                    Text(stringResource(R.string.main_read), color = colors.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun NewsPreviewRow(shimmer: SharedShimmer?) {
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, cardShape).padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerShapeSlot(shimmer, Modifier.size(56.dp), cardShape)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ShimmerTextSlot(
                R.string.main_preview_article, shimmer, MaterialTheme.typography.titleSmall, 154.dp, lines = 2
            )
            ArticleMetadata(shimmer)
        }
    }
}

@Composable
private fun ArticleMetadata(shimmer: SharedShimmer?, featured: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelSmall.copy(
        color = if (featured) colors.onPrimary else colors.onSurfaceVariant
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ShimmerTextSlot(R.string.main_preview_article_date, shimmer, style, 68.dp)
        ShimmerTextSlot(R.string.main_preview_article_time, shimmer, style, 32.dp)
    }
}
