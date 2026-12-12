package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.tv.component.TvKeywordChip
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/** A keyword chip at rest, focused, with no click (plain text, no focus) and with a label too long for its width, cut with an ellipsis. */
@Composable
fun TvKeywordChipSample() {
    Row(
        modifier = Modifier.padding(dimensionResource(TvR.dimen.tv_overscan_horizontal)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
    ) {
        TvKeywordChip(label = "Road trip", onClick = {})
        TvKeywordChip(label = "Road trip", onClick = {}, initiallyFocused = true)
        TvKeywordChip(label = "Road trip")
        TvKeywordChip(
            label = "Based on a novel by an author with a very long name",
            onClick = {},
            modifier = Modifier.width(dimensionResource(TvR.dimen.tv_detail_copy_width) / 2),
        )
    }
}
