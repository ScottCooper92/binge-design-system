package com.binge.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.R
import com.binge.designsystem.modifier.describedAs
import com.binge.designsystem.navOverlayEnd
import com.binge.designsystem.navOverlayStart
import com.binge.designsystem.resolvedContentPadding

private const val SKELETON_CARD_COUNT = 6

/**
 * Loading placeholder for a [MediaCarousel] under its [SectionHeader]: the heading plate, then [count] card
 * plates on the loaded row's insets.
 *
 * [description] names the loading state for a screen reader; without one it stays silent. [contentPadding] is the row's start and end, as a
 * loaded [MediaCarousel]'s: the heading plate takes it, and the cards sit inside it, so they still run to the window's edge. A page
 * whose loaded rails start at the reading column's edge passes its [com.binge.designsystem.template.readingInset] on both sides, so the
 * plates start where the loaded rail does and nothing moves sideways when it loads. [headerModifier] goes on the heading's row, the node a loaded [SectionHeader]'s own modifier sits on (its padding and touch-target height included), for a page that marks where its rails begin.
 *
 * @need show a loading placeholder for a poster row
 * @group feedback
 * @replaces a hand-built row of grey placeholder boxes under a heading
 */
@Composable
fun CarouselSkeleton(
    modifier: Modifier = Modifier,
    count: Int = SKELETON_CARD_COUNT,
    description: String? = null,
    contentPadding: PaddingValues = carouselSkeletonSidePadding(),
    headerModifier: Modifier = Modifier,
) {
    val sides = contentPadding
    Column(modifier = modifier.fillMaxWidth().describedAs(description)) {
        // Reserve the loaded SectionHeader's row height: its content is floored at the touch target
        // (SectionHeader), so this reserves the same token rather than a line height of its own.
        Box(
            modifier = headerModifier
                .fillMaxWidth()
                .padding(sides)
                .padding(vertical = dimensionResource(R.dimen.section_header_padding_v))
                .height(dimensionResource(R.dimen.min_touch_target)),
            contentAlignment = Alignment.CenterStart,
        ) {
            SkeletonPlate(
                Modifier
                    .width(dimensionResource(R.dimen.skeleton_header_width))
                    .height(dimensionResource(R.dimen.skeleton_header_height)),
            )
        }
        LazyRow(
            contentPadding = sides,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_sm)),
            userScrollEnabled = false,
        ) {
            items(count) {
                // MediaCardSkeleton, not a bare poster plate: the row resolves to MediaCards, whose two-line
                // title sits 46dp below the poster and moved every rail after this one when unreserved.
                MediaCardSkeleton(Modifier.width(dimensionResource(R.dimen.card_width)))
            }
        }
    }
}

/**
 * The skeleton's side padding, as the loaded MediaCarousel and SectionHeader take theirs: the content inset, plus an
 * overlay a shell or hub publishes on either side, so the first and last columns clear it as the loaded row's do.
 */
@Composable
internal fun carouselSkeletonSidePadding(): PaddingValues {
    val padding = resolvedContentPadding()
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = padding.calculateStartPadding(direction) + navOverlayStart(),
        end = padding.calculateEndPadding(direction) + navOverlayEnd(),
    )
}
