package com.binge.designsystem.catalog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.runtime.Composable
import com.binge.designsystem.component.DetailStat
import com.binge.designsystem.component.DetailStatRow
import com.binge.designsystem.preview.ScreenshotTheme

/**
 * Public sample for [DetailStatRow] — divided icon/value/label cells spread across the detail header.
 * See the convention KDoc on [MediaCardRatedSample].
 */
@Frame("stats")
@Composable
fun DetailStatRowSample() {
    ScreenshotTheme {
        DetailStatRow(
            stats = listOf(
                DetailStat(Icons.Filled.Star, "8.5", "Rating"),
                DetailStat(Icons.Filled.ThumbUp, "12.4K", "Votes"),
            ),
        )
    }
}

/**
 * A row where one label is long enough to wrap at the largest font and the others are not. Its frame is at 2x, where the wrapped label is
 * centred and the icons and numbers of all four cells still share one top edge.
 */
@Frame("wrappedLargestFont", matrix = [FrameMatrix.LargestFont])
@Composable
fun DetailStatRowWrappedSample() {
    ScreenshotTheme {
        DetailStatRow(
            stats = listOf(
                DetailStat(Icons.Filled.PlayArrow, "3", "Playing now"),
                DetailStat(Icons.Filled.Person, "12", "Users"),
                DetailStat(Icons.Filled.Star, "408", "Movies"),
                DetailStat(Icons.Filled.ThumbUp, "96", "Series"),
            ),
        )
    }
}
