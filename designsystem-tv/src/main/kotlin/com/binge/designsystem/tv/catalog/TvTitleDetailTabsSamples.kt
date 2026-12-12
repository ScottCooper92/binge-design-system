@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.component.ExternalScore
import com.binge.designsystem.component.ExternalScoreKind
import com.binge.designsystem.tv.R
import com.binge.designsystem.tv.component.TvInfoGroup
import com.binge.designsystem.tv.template.TV_DETAIL_WIDE_ASPECT
import com.binge.designsystem.tv.template.TvCastCell
import com.binge.designsystem.tv.template.TvDetailCaption
import com.binge.designsystem.tv.template.TvDetailCast
import com.binge.designsystem.tv.template.TvDetailGalleryGrid
import com.binge.designsystem.tv.template.TvDetailGalleryImage
import com.binge.designsystem.tv.template.TvDetailOverview
import com.binge.designsystem.tv.template.TvDetailOverviewLayout
import com.binge.designsystem.tv.template.TvDetailSlotCarousel
import com.binge.designsystem.tv.template.TvDetailTab
import com.binge.designsystem.tv.template.TvKeyword
import com.binge.designsystem.tv.template.TvTitleDetailPage
import com.binge.designsystem.tv.template.mixedForGrid

private val Info = listOf(
    TvInfoGroup("Status", "Released"),
    TvInfoGroup("Original language", "English"),
    TvInfoGroup("Budget", "$40,000,000"),
    TvInfoGroup("Revenue", "$126,000,000"),
    TvInfoGroup("Production", "Long Way Pictures, Northern Lights"),
    TvInfoGroup("Collection", "The Long Way series"),
)

private val Cast = listOf(TvCastCell("director", "Dee Director", "Director", "https://preview.invalid/dee.jpg")) +
    List(5) { TvCastCell(key = "cast-$it", name = "Actor $it", role = "Role $it", profileUrl = null) }

private val Gallery = List(10) { TvDetailGalleryImage("https://preview.invalid/$it.jpg", portrait = it % 5 == 4, index = it) }

private const val SEE_ALL_POSITION = 99

/** The Details tab alone: the logo, meta and synopsis, then the info fields in columns. It is one scrollable stop, so it has no ring. */
@Composable
fun TvDetailOverviewSample() {
    TvDetailOverview(title = DetailSampleTitle, infoGroups = Info)
}

private val LinkedInfo = listOf(
    TvInfoGroup("Status", "Released"),
    TvInfoGroup("Original language", "English"),
    TvInfoGroup("Studio", "Long Way Pictures", onClick = {}),
    TvInfoGroup("Tags", "Road trip", onClick = {}),
    TvInfoGroup("Collection", "The Long Way series"),
)

/** The Details tab with two groups that open something: each is a row with a chevron, and the plain groups beside them are unchanged. */
@Composable
fun TvDetailOverviewLinkedSample() {
    TvDetailOverview(title = DetailSampleTitle, infoGroups = LinkedInfo)
}

/** The same tab with the studio group focused: the row is filled and its text and chevron take the fill's content colour. */
@Composable
fun TvDetailOverviewLinkedFocusedSample() {
    TvDetailOverview(title = DetailSampleTitle, infoGroups = LinkedInfo, initialFocusedGroup = 2)
}

private val TwoLineInfo = Info + TvInfoGroup("Keywords", "Road trip", onClick = {})

/** Seven groups wrap onto a second line, the focused one among them: its fill stays clear of the line above. */
@Composable
fun TvDetailOverviewLinkedSecondLineFocusedSample() {
    TvDetailOverview(title = DetailSampleTitle, infoGroups = TwoLineInfo, initialFocusedGroup = 6)
}

private val Keywords = listOf(
    "Road trip",
    "Revenge",
    "Bounty hunter",
    "Heist",
    "Neo-noir",
    "Small town",
    "Based on a novel",
    "Chase",
    "Betrayal",
    "Redemption",
).map { TvKeyword(it, onClick = {}) }

/**
 * The Details tab with a keyword row under the info grid: the label over chips that run off the right edge, the first one in line
 * with the text above. A long value in the grid is held to two lines.
 */
@Composable
fun TvDetailOverviewKeywordsSample() {
    TvDetailOverview(title = DetailSampleTitle, infoGroups = KeywordsInfo, keywordsLabel = "Keywords", keywords = Keywords)
}

/** The same row with the second chip focused: it fills with the style's focus colours and its label takes the fill's content colour. */
@Composable
fun TvDetailOverviewKeywordsFocusedSample() {
    TvDetailOverview(
        title = DetailSampleTitle,
        infoGroups = KeywordsInfo,
        keywordsLabel = "Keywords",
        keywords = Keywords,
        initialFocusedKeyword = 1,
    )
}

private val KeywordsInfo = LinkedInfo + TvInfoGroup(
    "Production",
    "Long Way Pictures, Northern Lights, Harbour Road Films, Second Unit, A Fourth Studio With A Very Long Name",
)

private val Genres = listOf("Drama", "Thriller", "Crime").map { TvKeyword(it, onClick = {}) }

private val Scores = listOf(
    ExternalScore(ExternalScoreKind.CriticsFresh, "92%", "Critics score 92 percent"),
    ExternalScore(ExternalScoreKind.Audience, "88%", "Audience score 88 percent"),
    ExternalScore(ExternalScoreKind.Imdb, "8.1", "IMDb rating 8.1"),
)

/**
 * The Details tab in its chips layout: the logo, a score row (the amber rating, then the critics, audience and IMDb scores), the
 * synopsis, a genre chip row, a keyword chip row, and the facts as plain text. Both chip rows run off the right edge.
 */
@Composable
fun TvDetailOverviewChipsSample() {
    TvDetailOverview(
        title = DetailSampleTitle,
        infoGroups = KeywordsInfo,
        layout = TvDetailOverviewLayout.Chips,
        scores = Scores,
        genresLabel = "Genres",
        genres = Genres,
        keywordsLabel = "Keywords",
        keywords = Keywords,
    )
}

/** The same tab with a keyword chip focused: it fills with the style's focus colours, and the facts below stay plain text. */
@Composable
fun TvDetailOverviewChipsFocusedSample() {
    TvDetailOverview(
        title = DetailSampleTitle,
        infoGroups = KeywordsInfo,
        layout = TvDetailOverviewLayout.Chips,
        scores = Scores,
        genresLabel = "Genres",
        genres = Genres,
        keywordsLabel = "Keywords",
        keywords = Keywords,
        initialFocusedChip = Genres.size + 1,
    )
}

/** The Cast tab at rest: the first person large in the slot, the rest along the strip, and no ring until the tab is focused. */
@Composable
fun TvDetailCastSample() {
    TvDetailCast(people = Cast, onCastClick = {})
}

/** The Cast tab focused on its second person: the slot and caption follow the step, and the card is ringed. */
@Composable
fun TvDetailCastFocusedSample() {
    TvDetailCast(people = Cast, onCastClick = {}, initialPosition = 1, initialFocused = true)
}

/** The Cast tab stepped past the last person onto the See all card: the slot keeps the last person, and the card in the strip is the focus stop. */
@Composable
fun TvDetailCastSeeAllFocusedSample() {
    TvDetailCast(people = Cast, onCastClick = {}, onSeeAll = {}, initialPosition = SEE_ALL_POSITION, initialFocused = true)
}

/** A cast with no one to show: the tab is the See all card alone, focused, so the full list stays reachable. */
@Composable
fun TvDetailCastSeeAllOnlySample() {
    TvDetailCast(people = emptyList(), onCastClick = {}, onSeeAll = {}, initialFocused = true)
}

/** A 16:9 carousel with a title over a quieter line, as a Videos tab draws it. */
@Composable
fun TvDetailSlotCarouselSample() {
    TvDetailSlotCarousel(
        items = listOf("Official Trailer", "Teaser", "Behind the scenes"),
        key = { it },
        aspect = TV_DETAIL_WIDE_ASPECT,
        slotHeight = dimensionResource(R.dimen.tv_detail_wide_slot_height),
        stripHeight = dimensionResource(R.dimen.tv_detail_wide_strip_height),
        onClick = {},
        image = {},
        caption = { TvDetailCaption(title = it, subtitle = "Trailer · 2025") },
        initialFocused = true,
    )
}

/** The gallery: landscape images paired in two rows, a portrait one spanning both, and the ring on one image. */
@Composable
fun TvDetailGalleryGridSample() {
    TvDetailGalleryGrid(images = Gallery.mixedForGrid(), onOpen = {}, initialFocusedIndex = 2)
}

/** The page expanded onto its Cast tab, with the Details and Cast tabs drawing their real content. */
@Composable
fun TvTitleDetailPageTabsSample() {
    val actionsFocus = remember { FocusRequester() }
    TvTitleDetailPage(
        title = DetailSampleTitle,
        tabs = listOf(
            TvDetailTab("details", "Details") { TvDetailOverview(DetailSampleTitle, Info) },
            TvDetailTab("cast", "Cast") { TvDetailCast(people = Cast, onCastClick = {}) },
        ),
        actionsFocus = actionsFocus,
        hasActions = false,
        initialExpanded = true,
        initialTabKey = "cast",
    ) {}
}
