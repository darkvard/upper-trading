package com.upper.trading.presentation.components.layout

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText

/** Places a section header and optional action above the caller's content. */
@Composable
internal fun SectionColumn(
    title: String,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    headerStyle: TextStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    action: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerSlotText(
                isLoading, title,
                placeholderWidth = 120.dp,
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(),
                maxLines = 1,
                style = headerStyle,
            )
            action?.invoke()
        }
        content()
    }
}

@ThemePreviews
@Composable
private fun PreviewSectionColumn() {
    TradingPreview {
        SectionColumn(
            title = stringResource(R.string.services_market_pulse),
            headerStyle = MaterialTheme.typography.titleLarge,
            action = {
                Text(stringResource(R.string.see_all))
            }
        ) {
            Text(stringResource(R.string.services_market_breadth), Modifier.padding(horizontal = 16.dp))
            Text(stringResource(R.string.services_market_breadth), Modifier.padding(horizontal = 16.dp))
        }
    }
}
