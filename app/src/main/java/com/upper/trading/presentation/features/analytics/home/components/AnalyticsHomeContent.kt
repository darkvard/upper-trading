package com.upper.trading.presentation.features.analytics.home.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.presentation.components.layout.StaticSearchFilter
import com.upper.trading.presentation.components.layout.StaticSectionTabs
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.purple4

private val cardShape = RoundedCornerShape(6.dp)

@Composable
internal fun AnalyticsHomeContent(
    isLoading: Boolean,
    modifier: Modifier
) {
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerSlotText(
                isLoading,
                stringResource(R.string.main_preview_chart_title),
                typography.titleSmall,
                placeholderWidth = 86.dp
            )
            Shimmer(
                isLoading,
                RoundedCornerShape(4.dp),
                Modifier.fillMaxSize(),
                Modifier.size(18.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_chart_fullscreen),
                    contentDescription = stringResource(R.string.main_expand_chart),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        SampleGraphic(isLoading, Modifier
            .fillMaxWidth()
            .height(144.dp), cardShape)
        StaticSectionTabs(R.string.main_articles, R.string.main_news, isLoading = isLoading)
        StaticSearchFilter(isLoading)
        FeaturedArticle(isLoading)
        repeat(3) { NewsPreviewRow(isLoading) }
    }
}

@Composable
private fun FeaturedArticle(isLoading: Boolean) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isLoading) colors.surface else colors.primary, cardShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SampleGraphic(isLoading, Modifier.size(56.dp), cardShape)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ShimmerSlotText(
                    isLoading,
                    stringResource(R.string.main_preview_featured),
                    typography.titleMedium.copy(color = colors.onPrimary),
                    placeholderWidth = 148.dp,
                    maxLines = 2
                )
                ArticleMetadata(isLoading, featured = true)
            }
        }
        ShimmerSlotText(
            isLoading,
            stringResource(R.string.main_preview_article_description),
            typography.bodySmall.copy(color = colors.onPrimary),
            placeholderWidth = 210.dp,
            maxLines = 2
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SampleGraphic(isLoading, Modifier.size(28.dp), CircleShape)
            ShimmerSlotText(
                isLoading,
                stringResource(R.string.main_preview_author),
                typography.labelMedium.copy(color = colors.onPrimary),
                placeholderWidth = 90.dp,
                modifier = Modifier.weight(1f)
            )
            Shimmer(
                isLoading, cardShape, Modifier
                    .width(80.dp)
                    .height(ButtonDefaults.MinHeight),
                Modifier.heightIn(min = 48.dp), Alignment.Center,
            ) {
                OutlinedButton(onClick = {}, shape = cardShape) {
                    Text(stringResource(R.string.main_read), color = colors.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun NewsPreviewRow(isLoading: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, cardShape)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SampleGraphic(isLoading, Modifier.size(56.dp), cardShape)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ShimmerSlotText(
                isLoading,
                stringResource(R.string.main_preview_article),
                MaterialTheme.typography.titleSmall,
                placeholderWidth = 154.dp,
                maxLines = 2
            )
            ArticleMetadata(isLoading)
        }
    }
}

@Composable
private fun ArticleMetadata(isLoading: Boolean, featured: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelSmall.copy(
        color = if (featured) colors.onPrimary else colors.onSurfaceVariant
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ShimmerSlotText(
            isLoading,
            stringResource(R.string.main_preview_article_date),
            style,
            placeholderWidth = 68.dp
        )
        ShimmerSlotText(
            isLoading,
            stringResource(R.string.main_preview_article_time),
            style,
            placeholderWidth = 32.dp
        )
    }
}


@Composable
private fun SampleGraphic(isLoading: Boolean, modifier: Modifier, shape: Shape) {
    Shimmer(isLoading, shape, Modifier.fillMaxSize(), modifier) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    if (LocalIsDarkTheme.current) purple4 else MaterialTheme.colorScheme.primaryContainer,
                    shape,
                ),
        )
    }
}
