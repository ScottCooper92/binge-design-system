package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.focus.tvFocusContentColor
import com.binge.designsystem.tv.focus.tvFocusFill
import com.binge.designsystem.tv.R as TvR

private const val CHIP_REST_ALPHA = 0.12f

/**
 * A short label in a small-radius chip: a keyword, a tag. Given an [onClick] it is one focus stop, filled when focused with
 * the style's focus colours ([tvFocusFill] and [tvFocusContentColor], so it follows `TvStyle`), and Select runs it. With a
 * null [onClick] it is plain text in the same chip and takes no focus. The label is one line, cut with an ellipsis.
 * [initiallyFocused] seeds the focused look for frames.
 *
 * @need show a keyword or tag a viewer can open, in a row of chips
 * @group tv
 * @replaces a hand-built focusable tag chip
 */
@Composable
fun TvKeywordChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    initiallyFocused: Boolean = false,
) {
    var focused by remember { mutableStateOf(initiallyFocused) }
    val active = onClick != null && focused
    val shape = MaterialTheme.shapes.small
    val resting = MaterialTheme.colorScheme.onSurface
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(dimensionResource(TvR.dimen.tv_compact_button_height))
            .clip(shape)
            .background(resting.copy(alpha = CHIP_REST_ALPHA))
            .tvFocusFill(isFocused = active, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.tvClickable(role = Role.Button, onFocusChanged = { focused = it }, onClick = onClick)
                } else {
                    Modifier
                },
            ).padding(horizontal = dimensionResource(TvR.dimen.tv_compact_button_padding_horizontal)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = tvFocusContentColor(active, resting),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
