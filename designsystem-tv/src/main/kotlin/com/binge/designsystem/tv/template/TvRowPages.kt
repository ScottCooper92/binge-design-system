package com.binge.designsystem.tv.template

/**
 * A paged hub row as the TV row reads it: how many titles have loaded, each by position, and whether the list has ended. Plain
 * values rather than paging-compose's types, which stay with the feature screens; [at] may load the next page as it reads.
 *
 * A page that failed to load is [failure], not an end: the row stops where it is and ends in a focusable "Try again" card, one step
 * right of its last loaded title, in place and with no timer. Activating the card calls [TvRowPagesFailure.onRetry]; once the caller
 * has started the load again it passes a [TvRowPages] with no failure, and the row carries on paging from where it was. [endReached]
 * is for a list that has really ended, so a failed page is never reported as one. With no [failure] the row is as it was.
 */
class TvRowPages<T : Any>(
    val count: Int,
    val endReached: Boolean,
    val failure: TvRowPagesFailure?,
    val at: (Int) -> T?,
) {
    /** A row whose pages have not failed. */
    constructor(count: Int, endReached: Boolean, at: (Int) -> T?) : this(count, endReached, null, at)
}

/**
 * The next page of a [TvRowPages] failed. [onRetry] asks the caller to load it again. [message] says so on the card, in the caller's
 * words; null takes the design system's "Couldn't load more".
 */
class TvRowPagesFailure(
    val onRetry: () -> Unit,
    val message: String? = null,
)
