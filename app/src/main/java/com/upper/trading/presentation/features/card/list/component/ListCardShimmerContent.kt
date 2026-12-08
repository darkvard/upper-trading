package com.upper.trading.presentation.features.card.list.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot

/** Shimmer skeleton matching the header and card list rows while linked cards load. */
@Composable
fun ListCardShimmerContent(
    modifier: Modifier = Modifier,
    rowCount: Int = 3
) {
    LoadingContent(modifier) { shimmer, loadingModifier ->
        Column(
            modifier = loadingModifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShimmerShapeSlot(
                shimmer = shimmer,
                modifier = Modifier.size(width = 112.dp, height = 28.dp),
                shape = RoundedCornerShape(6.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            repeat(rowCount) {
                CardRowShimmer(shimmer)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewListCardShimmerContent() {
    TradingPreview {
        ListCardShimmerContent(
            modifier = Modifier.padding(16.dp)
        )
    }
}
