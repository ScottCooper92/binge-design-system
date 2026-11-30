package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.theme.BingeTvCorners
import com.binge.designsystem.tv.R as TvR

/**
 * A one-time code the user types in another app, on a raised panel as wide as its container: large and monospace, so every
 * character reads from across a room. The panel is the setup card's way to show a sign-in code; [TvLinkCode] is the
 * smaller code for a form step.
 *
 * [codeDescription] is what a screen reader says for [code], for one that reads better as words than as its characters.
 *
 * @need show a sign-in code large on a tv setup card
 * @group tv
 * @replaces a hand-built Box of a large monospace code on a tinted panel
 */
@Composable
fun TvCodePanel(
    code: String,
    modifier: Modifier = Modifier,
    codeDescription: String? = null,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(BingeTvCorners.Small)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(vertical = dimensionResource(TvR.dimen.tv_code_panel_padding)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.displayLarge,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = codeDescription?.let { Modifier.semantics { contentDescription = it } } ?: Modifier,
        )
    }
}
