package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.tv.component.TvMediaGridSkeleton
import com.binge.designsystem.tv.component.TvPosterCell
import com.binge.designsystem.tv.component.TvPosterGrid
import com.binge.designsystem.tv.R as TvR

private const val SAMPLE_CELLS = 12
private const val ALL_MARKS_PROGRESS = 0.6f
private const val ALL_MARKS_RATING = 8.1f

/** The poster grid resolved. The cells carry no art, so each draws its title in its place. */
@Composable
fun TvPosterGridSample() {
    PosterGrid(loading = false)
}

/** A focused cell: the white ring over its art. */
@Composable
fun TvPosterGridFocusedCellSample() {
    PosterGrid(loading = false, seededIndex = 5)
}

/** While the grid loads: the same cells as plates, which take no focus. */
@Composable
fun TvPosterGridLoadingSample() {
    PosterGrid(loading = true)
}

/** The loading plates with the first one ringed: where focus is shown while a hold in front of the grid has it. */
@Composable
fun TvPosterGridSkeletonFocusedSample() {
    PosterGrid(loading = true, seededIndex = 0)
}

/** A grid that loads in place (`stablePlates`): a plate takes focus and shows the ring before its poster arrives. */
@Composable
fun TvPosterGridFocusedPlateSample() {
    PosterGrid(loading = true, seededIndex = 1, stablePlates = true)
}

/** A cell with every mark and a rating: the badge sits bottom start, above the progress bar, clear of the tick and the heart. */
@Composable
fun TvPosterGridAllMarksRatedSample() {
    PosterGrid(loading = false, cell = { index ->
        if (index == 0) {
            TvPosterCell(null, "Title 1", {}, watched = true, favourite = true, progress = ALL_MARKS_PROGRESS, rating = ALL_MARKS_RATING)
        } else {
            TvPosterCell(null, "Title ${index + 1}", {})
        }
    })
}

/** The grid skeleton on its own, with the shared insets: plates in the geometry the results will take. */
@Composable
fun TvMediaGridSkeletonSample() {
    TvMediaGridSkeleton()
}

@Composable
private fun PosterGrid(
    loading: Boolean,
    seededIndex: Int? = null,
    stablePlates: Boolean = false,
    cell: (Int) -> TvPosterCell = { TvPosterCell(imageUrl = null, title = "Title $it", onClick = {}) },
) {
    Box(Modifier.fillMaxSize().padding(start = dimensionResource(TvR.dimen.tv_overscan_horizontal))) {
        TvPosterGrid(
            count = SAMPLE_CELLS,
            posterAt = cell,
            loading = loading,
            entry = remember { FocusRequester() },
            entryIndex = 0,
            listKey = Unit,
            onCellFocused = {},
            seededIndex = seededIndex,
            stablePlates = stablePlates,
        )
    }
}
