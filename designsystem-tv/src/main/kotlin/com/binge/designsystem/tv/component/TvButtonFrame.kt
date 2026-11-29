package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.tv.R as TvR

/** The spinner every TV button swaps in or lays over its face while it is busy, at the icon's size. */
@Composable
internal fun TvButtonSpinner(color: Color) {
    TvSpinner(
        color = color,
        diameter = dimensionResource(TvR.dimen.tv_button_icon),
        stroke = dimensionResource(TvR.dimen.tv_button_spinner_stroke),
    )
}

/**
 * The inside of a TV button that keeps its size while it is busy: [content] laid out in a row, and while [loading] the same row
 * hidden (it still takes its room) with the spinner centred over it. [modifier] is the button's own chrome, applied to the outer box.
 */
@Composable
internal fun TvButtonFrame(
    contentColor: Color,
    loading: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Row(
            modifier = if (loading) Modifier.alpha(0f) else Modifier,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_button_icon_gap)),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        if (loading) TvButtonSpinner(contentColor)
    }
}
