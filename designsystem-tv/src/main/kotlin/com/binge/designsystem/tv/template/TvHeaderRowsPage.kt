package com.binge.designsystem.tv.template

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.MaterialTheme
import com.binge.designsystem.CARD_ASPECT_RATIO
import com.binge.designsystem.modifier.describedAs
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.component.TvDetailHero
import com.binge.designsystem.tv.component.TvDetailHeroItem
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.component.TvHeroOverview
import com.binge.designsystem.tv.component.TvImageKind
import com.binge.designsystem.tv.component.TvMessagePlate
import com.binge.designsystem.tv.component.TvSkeletonBlock
import com.binge.designsystem.tv.component.TvSkeletonParagraph
import com.binge.designsystem.tv.component.tvDetailHeroBand
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.tryRequestFocus
import com.binge.designsystem.tv.nav.tvContentGutterStart
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val NO_ROWS_KEY = "no-rows"
private const val SKELETON_SYNOPSIS_LINES = 3
private const val SKELETON_SYNOPSIS_LAST_LINE = 0.6f

/**
 * What the page draws over its rows: the [title] and [overline], the [summary] clamped under them (a person's biography, a
 * collection's overview), and the [artwork] and [poster] slots. [summary] is also what the reader opens on, over [readerPosterUrl]
 * or [readerBackdropUrl]. A header with no summary has one focus stop fewer: the page's entry goes to the first row.
 */
internal class TvHeaderRowsHeader(
    val title: String,
    val overline: String?,
    val summary: String?,
    val artwork: @Composable () -> Unit,
    val poster: @Composable () -> Unit,
    val readerPosterUrl: String?,
    val readerBackdropUrl: String?,
    val readerStillKind: TvImageKind = TvImageKind.Photo,
    /**
     * A header that draws itself in place of the hero band, handed the page's entry requester: the header attaches it to the one
     * focus stop it has (an action row) and the page's first focus is that stop. Null draws the hero band from the fields above.
     */
    val custom: (@Composable (entry: FocusRequester) -> Unit)? = null,
    /** Whether [custom] has a focus stop to attach the entry to. False sends the entry to the first row. */
    val customHasEntry: Boolean = false,
)

/**
 * A header band over rows of titles, the shape of a person's page and a collection's page: the hero band at the top, then each
 * row of [rows] as an expanding-hub row, the focused one pulled to a fixed rest as the detail page does it.
 *
 * A row with `onSeeAll` ends in its See-all card, one step right of its last title, as the expanding hub's does; the row keeps the
 * position it was left on, the card included, so Back from the page it opens lands on the card. Every other [TvHubRow] field is
 * read: `loops`, `tiles`, `failure`, `seeAllLabel` and `seeAllPeek`.
 *
 * Entry is the summary when there is one, the first row that has titles (or a retry) otherwise, and nothing when the page has
 * neither: a page of only a header is reached with Back alone. OK on the summary opens it whole in the full-screen reader, and
 * Back closes the reader before it closes the page. Back on the page itself is [closer]'s: it releases the page and returns focus to
 * the closer's `restoreTo`.
 */
@Composable
internal fun TvHeaderRowsPage(
    header: TvHeaderRowsHeader,
    rows: List<TvHubRow<TvHubItem>>,
    noRowsMessage: String,
    closer: TvOverlayCloser,
    onRowItemClick: (rowKey: String, index: Int, item: TvHubItem) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    extras: TvExtrasSource,
    onRowVisible: (key: String) -> Unit = {},
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    val depth = rememberTvVisitDepth(onVisitEnded)
    val entry = remember { FocusRequester() }
    var reading by rememberSaveable { mutableStateOf(initiallyReading) }
    var summaryFocused by remember { mutableStateOf(false) }
    val summary = header.summary?.takeIf { it.isNotBlank() }
    val shown = rows.filter { it.items.isNotEmpty() || it.isLoading || it.failure != null }
    val firstFocusableKey = shown.firstOrNull { it.items.isNotEmpty() || it.failure != null }?.key
    val headerEntry = header.custom != null && header.customHasEntry
    val hasEntry = headerEntry || summary != null || firstFocusableKey != null
    closer.ReportDisposal()
    BackHandler(enabled = reading && summary != null) { reading = false }
    BackHandler(enabled = !(reading && summary != null)) { closer.close() }
    // The reader is composed over the page, so the page's summary lost focus when it took it; hand it back when the reader goes.
    var wasReading by remember { mutableStateOf(reading) }
    LaunchedEffect(reading) {
        if (wasReading && !reading) entry.tryRequestFocus()
        wasReading = reading
    }
    val showMore = stringResource(DesR.string.detail_show_more)
    val seeAllDefault = stringResource(DesR.string.gallery_see_all)
    // A page with its own header is held in place while it is an overlay over a still-composed screen: ↑ from the first row, with no
    // stop above it, stays on it rather than leaking onto what the page covers. A shell destination leaves upward to its top bar.
    // Only D-pad moves are held: a request for focus from a layer the app opens above the page (a sheet) is let through.
    val traps = header.custom != null && hosting != TvPageHosting.Destination
    Box(modifier.fillMaxSize().then(if (traps) Modifier.holdsDirectionalMoves { closer.trapping } else Modifier)) {
        TvDetailPage(
            entryFocus = entry.takeIf { hasEntry },
            hosting = hosting,
            initialFocusedSectionKey = initialFocusedRowKey,
        ) {
            hero {
                val custom = header.custom
                if (custom != null) {
                    Box(Modifier.onFocusChanged { if (it.hasFocus) depth.reach(0) }) { custom(entry) }
                    return@hero
                }
                TvDetailHero(
                    item = TvDetailHeroItem(title = header.title, overline = header.overline, overview = summary),
                    artwork = header.artwork,
                    poster = header.poster,
                    overview = summary?.let {
                        TvHeroOverview(
                            isFocused = summaryFocused,
                            onFocusChanged = {
                                summaryFocused = it
                                if (it) depth.reach(0)
                            },
                            onClick = { reading = true },
                            focusRequester = entry,
                            onClickLabel = showMore,
                        )
                    },
                    actions = {},
                )
            }
            if (shown.isEmpty()) {
                section(NO_ROWS_KEY) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(TvR.dimen.tv_expanding_row_height))
                            .padding(start = tvContentGutterStart(), end = dimensionResource(TvR.dimen.tv_overscan_horizontal)),
                    ) {
                        TvMessagePlate(body = noRowsMessage, alignment = Alignment.TopStart)
                    }
                }
            }
            shown.forEachIndexed { index, row ->
                section(row.key) { onFocused ->
                    val entryRequester = entry.takeIf { summary == null && !headerEntry && row.key == firstFocusableKey }
                    val reach = {
                        depth.reach(index + 1)
                        onFocused(row.key)
                        onRowVisible(row.key)
                    }
                    when {
                        row.items.isNotEmpty() -> TvExpandingRow(
                            row = row,
                            pages = null,
                            heldOpen = false,
                            settleIn = false,
                            focusable = true,
                            extras = extras,
                            entryRequester = entryRequester,
                            onRowFocused = reach,
                            onItemClick = { itemIndex, item -> onRowItemClick(row.key, itemIndex, item) },
                            headingAnchor = TvExpandingAnchors.heading(index),
                            seeAll = row.onSeeAll?.let { TvExpandingSeeAll(row.seeAllLabel ?: seeAllDefault, it, row.seeAllPeek) },
                            initiallyFocused = row.key == initialFocusedRowKey,
                        )
                        row.failure != null -> TvExpandingFailedRow(
                            title = row.title,
                            failure = row.failure,
                            rowIndex = index,
                            focusable = true,
                            entryRequester = entryRequester,
                            onFocused = reach,
                        )
                        else -> TvExpandingPendingRow(row.title, index, tiles = row.tiles)
                    }
                }
            }
        }
        if (reading && summary != null) {
            TvOverviewScreen(
                title = header.title,
                overview = summary,
                backdropUrl = header.readerBackdropUrl,
                posterUrl = header.readerPosterUrl,
                stillKind = header.readerStillKind,
                subtitle = header.overline,
                onDismiss = { reading = false },
            )
        }
    }
}

/**
 * The loading state of a detail page that is a header band over rows of titles (a person's page, a collection's): the poster and
 * the title, overline and synopsis as plates in the band, then [rows] rows of placeholder posters, laid out where the loaded
 * page puts them so nothing moves when the content arrives.
 *
 * Nothing in it is focusable, so while it shows the D-pad has nowhere to go, and Back is the host's. [description] names the
 * state for a screen reader.
 *
 * @need show a loading placeholder for a person's or a collection's page on a tv screen
 * @group tv
 * @sample TvDetailRowsSkeletonSample
 */
@Composable
fun TvDetailRowsSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 2,
    description: String? = null,
) {
    val band = tvDetailHeroBand()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .describedAs(description),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_page_section_gap)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(band.height)
                .padding(
                    start = tvContentGutterStart(),
                    end = dimensionResource(TvR.dimen.tv_overscan_horizontal),
                    top = band.contentTop,
                ),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_page_hero_gap)),
        ) {
            TvSkeletonBlock(
                Modifier.width(dimensionResource(TvR.dimen.tv_detail_page_poster_width)).aspectRatio(CARD_ASPECT_RATIO),
                shape = BingeShapes.MediaCard,
            )
            Column(
                modifier = Modifier.width(dimensionResource(TvR.dimen.tv_detail_page_copy_width)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_page_copy_gap)),
            ) {
                TvSkeletonBlock(
                    Modifier
                        .width(dimensionResource(TvR.dimen.tv_skeleton_overline_width))
                        .height(dimensionResource(TvR.dimen.tv_skeleton_meta_height)),
                )
                TvSkeletonBlock(
                    Modifier
                        .width(dimensionResource(TvR.dimen.tv_skeleton_title_width))
                        .height(dimensionResource(TvR.dimen.tv_skeleton_title_height)),
                )
                TvSkeletonParagraph(MaterialTheme.typography.bodyLarge, SKELETON_SYNOPSIS_LINES, SKELETON_SYNOPSIS_LAST_LINE)
            }
        }
        // Measured at their own height and clipped by the screen, as a loaded page's rows run off the bottom.
        Column(
            modifier = Modifier.wrapContentHeight(align = Alignment.Top, unbounded = true),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_page_section_gap)),
        ) {
            repeat(rows) { index -> TvExpandingPendingRow("", index) }
        }
    }
}

/**
 * A failure as the whole page, in place of the header and rows: [TvErrorPage] with Try again as the focus stop when the app can
 * retry. Back goes through the [closer] like the loaded page's, so a failed page still hands focus back to where it was opened.
 */
@Composable
internal fun TvFailedPage(
    failure: TvFailure,
    onRetry: (() -> Unit)?,
    closer: TvOverlayCloser,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
) {
    closer.ReportDisposal()
    BackHandler { closer.close() }
    TvErrorPage(
        kind = failure.kind,
        onRetry = onRetry,
        modifier = modifier,
        hosting = hosting,
        title = failure.title,
        message = failure.message,
    )
}

/**
 * [TvDetailRowsSkeleton] as the whole page while it loads. Nothing in it takes focus, but Back still closes the page through the
 * [closer], so a user who leaves before the data arrives lands back on the card that opened it.
 */
@Composable
internal fun TvLoadingPage(
    description: String?,
    closer: TvOverlayCloser,
    modifier: Modifier = Modifier,
) {
    closer.ReportDisposal()
    BackHandler { closer.close() }
    TvDetailRowsSkeleton(modifier, description = description)
}

/**
 * A focus group that refuses every D-pad move out of it while [trapping], and lets a programmatic request for focus through, so a layer
 * the app opens over it can take focus. [tvExitFocusGroup] cancels both.
 */
@OptIn(ExperimentalComposeUiApi::class)
private fun Modifier.holdsDirectionalMoves(trapping: () -> Boolean): Modifier =
    this
        .focusProperties {
            onExit = {
                val moved = when (requestedFocusDirection) {
                    FocusDirection.Up, FocusDirection.Down, FocusDirection.Left, FocusDirection.Right -> true
                    else -> false
                }
                if (moved && trapping()) cancelFocusChange()
            }
        }.focusGroup()
