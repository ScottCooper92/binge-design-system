package com.binge.designsystem.tv.component

import com.binge.designsystem.component.WatchProviderUi

/**
 * One "Where to watch" tier, such as Stream, Rent or Buy, and the providers offering the title on it. [key] names the tier
 * stably, and [label] is its chip.
 */
data class TvDetailProviderFilter(
    val key: String,
    val label: String,
    val providers: List<WatchProviderUi>,
)
