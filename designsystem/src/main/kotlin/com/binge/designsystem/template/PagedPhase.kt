package com.binge.designsystem.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/** What a paged list shows. Phone and TV both draw from it, so they agree. The app maps its own paging state onto it. */
@Immutable
sealed interface PagedPhase {
    /** Nothing to show yet, and something is on its way. */
    data object Skeleton : PagedPhase

    /** The list has no rows. */
    data object Empty : PagedPhase

    /** Rows are on screen; [refreshing] and [refreshError] are what the refresh behind them is doing. */
    data class Rows(
        val refreshing: Boolean,
        val refreshError: Throwable?,
    ) : PagedPhase

    /** The first load failed and there is nothing cached to show instead. */
    data class Failed(
        val error: Throwable,
    ) : PagedPhase
}

/**
 * A finished network refresh of one list, as its view model records it: how many rows it wrote, and a
 * [sequence] that tells two refreshes writing the same count apart.
 */
@Immutable
data class PagedRefresh(
    val rowsWritten: Int,
    val sequence: Long,
)

/**
 * Shows the skeleton, empty, failed or rows content for a [PagedPhase], so a screen fills slots rather than copying the `when`.
 *
 * @need show skeleton, empty, failed or rows for a paged list
 * @group feedback
 * @sample PagedPhaseSkeletonSample
 * @replaces a hand-built when over the phases of a paged list
 */
@Composable
fun PagedPhaseContent(
    phase: PagedPhase,
    skeleton: @Composable () -> Unit,
    empty: @Composable () -> Unit,
    failed: @Composable (error: Throwable) -> Unit,
    rows: @Composable (refreshing: Boolean, refreshError: Throwable?) -> Unit,
) {
    when (phase) {
        PagedPhase.Skeleton -> skeleton()
        PagedPhase.Empty -> empty()
        is PagedPhase.Failed -> failed(phase.error)
        is PagedPhase.Rows -> rows(phase.refreshing, phase.refreshError)
    }
}
