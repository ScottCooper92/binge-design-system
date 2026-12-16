@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.tv.material3.MaterialTheme
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.component.ExternalScore
import com.binge.designsystem.component.ExternalScoreKind
import com.binge.designsystem.component.HeroItem
import com.binge.designsystem.component.MediaCardStatus
import com.binge.designsystem.preview.WithPreviewImage
import com.binge.designsystem.theme.BingeSentiment
import com.binge.designsystem.tv.R
import com.binge.designsystem.tv.component.TvExpandingMeta
import com.binge.designsystem.tv.template.TvExpandingHeroCard
import com.binge.designsystem.tv.template.TvExpandingHubLoadingSkeleton
import com.binge.designsystem.tv.template.TvExpandingPendingRow
import com.binge.designsystem.tv.template.TvExpandingRetry
import com.binge.designsystem.tv.template.TvExpandingRowBody
import com.binge.designsystem.tv.template.TvExpandingRowState
import com.binge.designsystem.tv.template.TvExpandingRowsHub
import com.binge.designsystem.tv.template.TvExpandingSingleRow
import com.binge.designsystem.tv.template.TvExpandingSlot
import com.binge.designsystem.tv.template.TvExpandingTitles
import com.binge.designsystem.tv.template.TvHubItem
import com.binge.designsystem.tv.template.TvHubRow
import com.binge.designsystem.tv.template.TvTitleExtras

private const val LONG_COUNT = 10
private const val SHORT_COUNT = 4
private const val LOOP_MIN = 8
private const val SEE_ALL_COUNT = 24
private const val SEE_ALL_ITEMS = 2

private val Extras = TvTitleExtras(
    logoUrl = "https://preview.invalid/logo.png",
    certification = "12A",
    overview = "A washed-up bounty hunter takes one last job, and the job takes the rest of what he had left to lose.",
    year = "2024",
)

private val Hero = HeroItem(
    id = 1,
    imageUrl = null,
    title = "The Long Way Home",
    rating = 8.1f,
    genres = listOf("Drama", "Thriller"),
    year = "2024",
    rank = 3,
)

private fun hubItem(index: Int) =
    TvHubItem(
        key = "movie_$index",
        posterUrl = null,
        title = "Title $index",
        rating = 7.4f,
        genres = listOf("Adventure", "Action"),
        year = "2024",
        overview = "A washed-up bounty hunter takes one last job, and the job takes the rest of what he had left to lose.",
    )

private val PopularThenPending = listOf(
    TvHubRow(key = "popular", title = "Popular movies", items = List(LONG_COUNT) { hubItem(it) }),
    TvHubRow(key = "services", title = "On your services", items = emptyList<TvHubItem>(), isLoading = true),
)

@Composable
private fun Row(
    position: Int,
    expanded: Boolean,
    isFocused: Boolean,
    extras: TvTitleExtras? = null,
    count: Int = LONG_COUNT,
    failure: String? = null,
    role: String? = null,
    overview: String? = null,
    runtimeMinutes: Int? = null,
) {
    val items = List(count) { hubItem(it) }
    val titles = TvExpandingTitles(count = count, at = { items.getOrNull(it) }, loops = count >= LOOP_MIN)
    TvExpandingRowBody(
        title = "Popular movies",
        titles = titles,
        position = position,
        item = items[
            titles.index(
                position,
            ),
        ].let { shown ->
            shown.copy(
                failure = failure,
                role = role,
                overview = overview ?: shown.overview,
                runtimeMinutes = runtimeMinutes,
            )
        },
        extras = { extras },
        state = TvExpandingRowState(isFocused = isFocused, expanded = expanded, arrival = { 1f }),
        strip = rememberLazyListState(initialFirstVisibleItemIndex = if (expanded) position + 1 else position),
    )
}

@Composable
private fun SeeAllRow(position: Int) {
    val items = List(LONG_COUNT) { hubItem(it) }
    val titles = TvExpandingTitles(count = LONG_COUNT, at = { items.getOrNull(it) }, loops = false, trailing = true)
    TvExpandingRowBody(
        title = "",
        titles = titles,
        position = position,
        item = items[titles.index(position)],
        extras = { Extras },
        state = TvExpandingRowState(isFocused = true, expanded = true, arrival = { 1f }),
        strip = rememberLazyListState(initialFirstVisibleItemIndex = titles.shownPosition(position) + 1),
        seeAllLabel = "See all",
    )
}

@Composable
private fun SampleColumn(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) { content() }
}

/** At rest: bare posters under a large heading, the row's remembered title first. */
@Composable
fun TvExpandingRowRestingSample() {
    SampleColumn { Row(position = 0, expanded = false, isFocused = false) }
}

/** Focused: the slot holds the title the user stepped to, the posters after it, its details below, and the ring on the slot. */
@Composable
fun TvExpandingRowFocusedSample() {
    SampleColumn { Row(position = 2, expanded = true, isFocused = true, extras = Extras) }
}

/** An open card with a runtime: the year, then the runtime, after the genres. */
@Composable
fun TvExpandingRowWithRuntimeSample() {
    SampleColumn { Row(position = 2, expanded = true, isFocused = true, extras = Extras, runtimeMinutes = 108) }
}

/** A card whose action failed: the failure line takes the meta line's place, in the error colour, and the poster and ring are as before. */
@Composable
fun TvExpandingRowActionFailedSample() {
    SampleColumn { Row(position = 2, expanded = true, isFocused = true, extras = Extras, failure = "Couldn't approve") }
}

/** A credit on a person's page: the role is its own secondary line under the meta line, in the synopsis's place, as the app worded it. */
@Composable
fun TvExpandingRowWithRoleSample() {
    SampleColumn { Row(position = 2, expanded = true, isFocused = true, extras = Extras, role = "as The Hero") }
}

/** A role on a card with a long synopsis: the synopsis is not drawn, the role line takes its place. */
@Composable
fun TvExpandingRowWithRoleLongSynopsisSample() {
    SampleColumn {
        Row(
            position = 2,
            expanded = true,
            isFocused = true,
            extras = Extras,
            role = "as The Hero",
            overview = "A washed-up bounty hunter takes one last job, and the job takes the rest of what he had left to lose. " +
                "Pursued across three countries, he finds the only way out is back through everyone he left behind.",
        )
    }
}

/** Back went to the top bar: the row stays open with no ring, as Netflix leaves it. */
@Composable
fun TvExpandingRowHeldOpenSample() {
    SampleColumn { Row(position = 2, expanded = true, isFocused = false, extras = Extras) }
}

/** The slot's name before the extras land: nothing, so a name never flashes ahead of the logo that replaces it. */
@Composable
fun TvExpandingRowExtrasLoadingSample() {
    SampleColumn { Row(position = 1, expanded = true, isFocused = true, extras = null) }
}

/** Extras with no logo: the name in text, the certification beside the rating. */
@Composable
fun TvExpandingRowWithoutLogoSample() {
    SampleColumn { Row(position = 1, expanded = true, isFocused = true, extras = Extras.copy(logoUrl = null)) }
}

/** A short row: the posters stop at its last title and the trailing spacer leaves room for them to slide to the slot. */
@Composable
fun TvExpandingShortRowAtLastTitleSample() {
    SampleColumn { Row(position = SHORT_COUNT - 1, expanded = true, isFocused = true, count = SHORT_COUNT, extras = Extras) }
}

/** The focused row mirrored: the slot, the strip's start and the previous poster's offset all swap sides. */
@Composable
fun TvExpandingRowRtlSample() {
    SampleColumn {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(position = 2, expanded = true, isFocused = true, extras = Extras)
        }
    }
}

/** The slot alone, focused: the ring is drawn round the backdrop, the name in text because the extras carry no logo. */
@Composable
fun TvExpandingSlotFocusedSample() {
    SampleColumn {
        TvExpandingSlot(
            item = hubItem(0),
            extras = {
                Extras.copy(logoUrl = null)
            },
            isFocused = true,
            width = dimensionResource(
                R.dimen.tv_expanding_sample_slot_width,
            ),
            height = dimensionResource(R.dimen.tv_expanding_row_height_focused),
        )
    }
}

/** The skeleton for a page of rows with no hero: the first row drawn open, over two resting ones. */
@Composable
fun TvExpandingHubLoadingSkeletonSample() {
    SampleColumn { TvExpandingHubLoadingSkeleton() }
}

/** The hub while it loads: the hero plate over placeholder rows, the same list the loaded hub fills in place. */
@Composable
fun TvExpandingHubLoadingSample() {
    SampleColumn {
        val sample = rememberSampleExtras()
        TvExpandingRowsHub(
            rows = emptyList<TvHubRow<TvHubItem>>(),
            item = { it },
            onItemClick = {},
            onRowItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
            loading = true,
        )
    }
}

/** The hero plate with focus on it: the ring the loaded hero draws, round a card with no title yet. */
@Composable
fun TvExpandingHeroPlateFocusedSample() {
    SampleColumn { TvExpandingHeroCard(hero = null, extras = { null }, isFocused = true) }
}

/** A row whose titles are still loading holds its heading and its resting height, as placeholder posters. */
@Composable
fun TvExpandingPendingRowSample() {
    SampleColumn { TvExpandingPendingRow(title = "On your services") }
}

/** A tile row that is still loading holds tile-shaped plates, the width its tiles arrive at, in place of posters. */
@Composable
fun TvExpandingPendingTileRowSample() {
    SampleColumn { TvExpandingPendingRow(title = "Browse by genre", tiles = true) }
}

/** The meta line held to a width: the rating and certification always show, and genres drop from the end until the line fits. */
@Composable
fun TvExpandingMetaLineWidthsSample() {
    SampleColumn {
        listOf(
            dimensionResource(R.dimen.tv_sample_meta_wide),
            dimensionResource(R.dimen.tv_sample_meta_medium),
            dimensionResource(R.dimen.tv_sample_meta_narrow),
        ).forEach { width ->
            TvExpandingMeta(
                genres = listOf("Science Fiction", "Adventure"),
                trailingFacts = listOf("2024"),
                rating = 8.1f,
                certification = "12A",
                modifier = Modifier.width(width),
            )
        }
    }
}

/** A rated and an unrated title's meta lines, each on a tinted band: the bands match in height, so nothing below moves. */
@Composable
fun TvExpandingMetaLineRatedSample() {
    SampleColumn {
        listOf(
            8.1f,
            null,
        ).forEach { rating ->
            TvExpandingMeta(
                genres = listOf("Science Fiction", "Adventure"),
                trailingFacts = listOf("2024"),
                rating = rating,
                certification = null,
                modifier = Modifier
                    .width(
                        dimensionResource(R.dimen.tv_sample_meta_wide),
                    ).background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}

/** The hero at rest: logo, meta, three-line synopsis bottom-left, the trending pill bottom-right, no ring. */
@Composable
fun TvExpandingHeroRestingSample() {
    SampleColumn { TvExpandingHeroCard(hero = Hero, extras = { Extras.copy(runtimeMinutes = 131) }, isFocused = false) }
}

/** The hero focused: the same slide with the ring drawn round the card. */
@Composable
fun TvExpandingHeroFocusedSample() {
    SampleColumn { TvExpandingHeroCard(hero = Hero, extras = { Extras.copy(runtimeMinutes = 131) }, isFocused = true) }
}

/** A series slide: the season count stands in for the runtime, and no logo means the name in text. */
@Composable
fun TvExpandingHeroSeriesSample() {
    SampleColumn {
        TvExpandingHeroCard(hero = Hero, extras = { Extras.copy(logoUrl = null, runtimeMinutes = null, seasons = 3) }, isFocused = false)
    }
}

/**
 * Title extras the way an app keeps them: in its own state, filled when the hub asks. [seed] is there from the first frame, which a
 * screenshot needs since a frame runs no effect; the rest arrive through [need], as a real app's load would land.
 */
private class SampleExtras(
    seed: Map<String, TvTitleExtras>,
) {
    private val held = mutableStateMapOf<String, TvTitleExtras>().apply { putAll(seed) }

    fun get(key: String): TvTitleExtras? = held[key]

    fun need(key: String) {
        held[key] = Extras
    }
}

@Composable
private fun rememberSampleExtras(seed: Map<String, TvTitleExtras> = emptyMap()) = remember { SampleExtras(seed) }

/** The hero before its extras land: no logo, no name, no synopsis, only the meta the list entry already carries. */
@Composable
fun TvExpandingHeroExtrasLoadingSample() {
    SampleColumn { TvExpandingHeroCard(hero = Hero.copy(rank = null), extras = { null }, isFocused = false) }
}

/** The whole hub: the hero over a populated row, then a row still loading that holds its slot. */
@Composable
fun TvExpandingHubWithHeroSample() {
    SampleColumn {
        val sample = rememberSampleExtras()
        TvExpandingRowsHub(
            rows = PopularThenPending,
            item = { it },
            onItemClick = {},
            onRowItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
            heroItems = listOf(Hero),
        )
    }
}

/** The hub with the hero's copy already in the app's extras: a frame runs no effect, so this is how one shows the hero's title and synopsis. */
@Composable
fun TvExpandingHubHeroSeededSample() {
    SampleColumn {
        val sample = rememberSampleExtras(mapOf("hero_${Hero.id}" to Extras.copy(logoUrl = null)))
        TvExpandingRowsHub(
            rows = PopularThenPending,
            item = { it },
            onItemClick = {},
            onRowItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
            heroItems = listOf(Hero),
        )
    }
}

/** Without a hero the rows lead: a populated row, then one still loading that holds its slot. */
@Composable
fun TvExpandingHubRowsOnlySample() {
    SampleColumn {
        val sample = rememberSampleExtras()
        TvExpandingRowsHub(
            rows = PopularThenPending,
            item = { it },
            onItemClick = {},
            onRowItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
        )
    }
}

/** A row that ends in a See all card, on its last title: the card waits beside the slot, poster-sized, where the next title would be. */
@Composable
fun TvExpandingSeeAllLastTitleSample() {
    SampleColumn { SeeAllRow(position = LONG_COUNT - 1) }
}

/**
 * A row whose next page failed to load, on its retry card: the last title stays in the slot, unringed, and the card beside it, in place
 * of See all, says what happened and what OK does, with the ring on it.
 */
@Composable
fun TvExpandingRetryCardSample() {
    SampleColumn {
        val items = List(LONG_COUNT) { hubItem(it) }
        val titles = TvExpandingTitles(count = LONG_COUNT, at = { items.getOrNull(it) }, loops = false, trailing = true)
        TvExpandingRowBody(
            title = "",
            titles = titles,
            position = LONG_COUNT,
            item = items[titles.index(LONG_COUNT)],
            extras = { Extras },
            state = TvExpandingRowState(isFocused = true, expanded = true, arrival = { 1f }),
            strip = rememberLazyListState(initialFirstVisibleItemIndex = titles.shownPosition(LONG_COUNT) + 1),
            retry = TvExpandingRetry(message = "Couldn't load more", actionLabel = "Try again"),
        )
    }
}

/** One step right: the slot keeps the last title, unringed, and the ring and scale go to the card beside it. */
@Composable
fun TvExpandingSeeAllFocusedSample() {
    SampleColumn { SeeAllRow(position = LONG_COUNT) }
}

/** One set of titles as a single row, already open at the detail page's height, with the logo and certification loaded for the first title. */
@Composable
fun TvExpandingSingleRowSample() {
    SampleColumn {
        val sample = rememberSampleExtras()
        TvExpandingSingleRow(
            title = "More like this",
            items = List(SHORT_COUNT) { hubItem(it) },
            item = { it },
            onItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
        )
    }
}

/**
 * A row of credits: each open card shows the meta line and the role line, no synopsis, so the row is the same height whichever card is open
 * and every line drawn is whole.
 */
@Composable
fun TvExpandingSingleRowRoleSample() {
    SampleColumn {
        val sample = rememberSampleExtras()
        TvExpandingSingleRow(
            title = "",
            items = List(SHORT_COUNT) { hubItem(it).copy(role = "as The Hero") },
            item = { it },
            onItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
        )
    }
}

/** The single row of a set whose full list is another screen: its See-all card reads "All 24" once the caller knows the count. */
@Composable
fun TvExpandingSingleRowSeeAllSample() {
    SampleColumn {
        val sample = rememberSampleExtras()
        TvExpandingSingleRow(
            title = "Collection",
            items = List(SEE_ALL_ITEMS) { hubItem(it) },
            item = { it },
            onItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
            onSeeAll = {},
            seeAllCount = SEE_ALL_COUNT,
        )
    }
}

/** One set of names as a single row of tiles, open at the detail page's height: each studio's logo whole on a plate. */
@Composable
fun TvExpandingSingleRowTilesSample() {
    SampleColumn {
        WithPreviewImage(TILE_LOGO_WIDTH_PX, TILE_LOGO_HEIGHT_PX) {
            TvExpandingSingleRow(
                title = "",
                items = List(TILE_COUNT) { tileItem(it, logo = true, backdrop = false) },
                item = { it },
                onItemClick = { _, _ -> },
                extras = { null },
                onNeedExtras = {},
                tiles = true,
            )
        }
    }
}

/** The same single row of tiles for names with no logo: the name alone on the plate, so no tile is blank. */
@Composable
fun TvExpandingSingleRowTilesNoLogoSample() {
    SampleColumn {
        TvExpandingSingleRow(
            title = "",
            items = List(TILE_COUNT) { tileItem(it, logo = false, backdrop = false) },
            item = { it },
            onItemClick = { _, _ -> },
            extras = { null },
            onNeedExtras = {},
            tiles = true,
        )
    }
}

/**
 * The title page's studios, as its Studios tab draws them: the first name on a plate with no logo, open at the tab's tile size, a
 * logo tile and two more names beside it. The name carries about the weight a logo does.
 */
@Composable
fun TvExpandingSingleRowTilesMixedSample() {
    SampleColumn {
        WithPreviewImage(TILE_LOGO_WIDTH_PX, TILE_LOGO_HEIGHT_PX) {
            TvExpandingSingleRow(
                title = "",
                items = MixedTiles,
                item = { it },
                onItemClick = { _, _ -> },
                extras = { null },
                onNeedExtras = {},
                tiles = true,
            )
        }
    }
}

/** The same studios in a hub row, the smaller tiles: the open tile is a name with no logo and the logo sits beside it, unfocused names after. */
@Composable
fun TvExpandingTileRowMixedSample() {
    SampleColumn {
        val titles = TvExpandingTitles(count = MixedTiles.size, at = { MixedTiles.getOrNull(it) }, loops = false, tiles = true)
        WithPreviewImage(TILE_LOGO_WIDTH_PX, TILE_LOGO_HEIGHT_PX) {
            TvExpandingRowBody(
                title = "Studios",
                titles = titles,
                position = 0,
                item = MixedTiles[0],
                extras = { null },
                state = TvExpandingRowState(isFocused = true, expanded = true, arrival = { 1f }),
                strip = rememberLazyListState(initialFirstVisibleItemIndex = 1),
            )
        }
    }
}

private const val TILE_COUNT = 5
private const val TILE_BACKDROP_WIDTH_PX = 1280
private const val TILE_BACKDROP_HEIGHT_PX = 720
private const val TILE_LOGO_WIDTH_PX = 400
private const val TILE_LOGO_HEIGHT_PX = 160

private val TileNames = listOf("Science Fiction", "Netflix", "Walt Disney Pictures", "Documentary", "Warner Bros.")

/** Studios as a title page lists them: two long names, one with a logo, and one that fits on a single line. */
private val MixedTileNames = listOf("Kevin Feige Productions", "Netflix", "Walt Disney Pictures", "Metro-Goldwyn-Mayer")

private val MixedTiles = MixedTileNames.mapIndexed { index, name ->
    TvHubItem(
        key = "studio_$index",
        title = name,
        posterUrl = null,
        rating = null,
        tileLogoUrl = "https://preview.invalid/logo_$index.png".takeIf { index == 1 },
    )
}

private fun tileItem(
    index: Int,
    logo: Boolean,
    backdrop: Boolean,
) = TvHubItem(
    key = "tile_$index",
    title = TileNames[index % TileNames.size],
    posterUrl = null,
    rating = null,
    backdropUrl = "https://preview.invalid/backdrop_$index.jpg".takeIf { backdrop },
    tileLogoUrl = "https://preview.invalid/logo_$index.png".takeIf { logo },
)

@Composable
private fun TileRow(
    position: Int,
    logo: Boolean,
    backdrop: Boolean,
    imageWidthPx: Int,
    imageHeightPx: Int,
) {
    val items = List(TILE_COUNT) { tileItem(it, logo, backdrop) }
    val titles = TvExpandingTitles(count = TILE_COUNT, at = { items.getOrNull(it) }, loops = false, tiles = true)
    WithPreviewImage(imageWidthPx, imageHeightPx) {
        TvExpandingRowBody(
            title = "Browse by genre",
            titles = titles,
            position = position,
            item = items[position],
            extras = { null },
            state = TvExpandingRowState(isFocused = true, expanded = true, arrival = { 1f }),
            strip = rememberLazyListState(initialFirstVisibleItemIndex = position + 1),
        )
    }
}

/**
 * A poster row that ends in See all, held open in the hub: the card sits one step past the last title, poster-sized, with the row's
 * peek images fanned behind its label.
 */
@Composable
fun TvExpandingHubSeeAllRowSample() {
    SampleColumn {
        val sample = rememberSampleExtras()
        TvExpandingRowsHub(
            rows = listOf(
                TvHubRow(
                    key = "popular",
                    title = "Popular movies",
                    items = List(SEE_ALL_ROW_TITLES) { hubItem(it) },
                    onSeeAll = {},
                    seeAllLabel = "All $SEE_ALL_COUNT",
                    seeAllPeek = List(
                        SEE_ALL_PEEK_IMAGES,
                    ) { { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.onSurfaceVariant)) } },
                ),
            ),
            item = { it },
            onItemClick = {},
            onRowItemClick = { _, _ -> },
            extras = sample::get,
            onNeedExtras = sample::need,
        )
    }
}

private const val SEE_ALL_PEEK_IMAGES = 3
private const val SEE_ALL_ROW_TITLES = 1

/** A tile row of logos: each name's logo drawn whole on a plate, landscape rather than cropped to a poster, in the open slot and the strip. */
@Composable
fun TvExpandingTileRowLogosSample() {
    SampleColumn {
        TileRow(position = 1, logo = true, backdrop = false, imageWidthPx = TILE_LOGO_WIDTH_PX, imageHeightPx = TILE_LOGO_HEIGHT_PX)
    }
}

/** A tile row of backdrops: the name sits over the picture, at the bottom of a scrim, in the open slot and the strip. */
@Composable
fun TvExpandingTileRowBackdropsSample() {
    SampleColumn {
        TileRow(position = 1, logo = false, backdrop = true, imageWidthPx = TILE_BACKDROP_WIDTH_PX, imageHeightPx = TILE_BACKDROP_HEIGHT_PX)
    }
}

/** A tile row with no image at all: the name alone on the plate, centred, so the row keeps its height and each tile still reads. */
@Composable
fun TvExpandingTileRowMissingImageSample() {
    SampleColumn {
        TileRow(
            position = 1,
            logo = false,
            backdrop = false,
            imageWidthPx = TILE_BACKDROP_WIDTH_PX,
            imageHeightPx = TILE_BACKDROP_HEIGHT_PX,
        )
    }
}

private val StatusCycle = listOf(
    MediaCardStatus("Requested", BingeSentiment.Info),
    MediaCardStatus("Pending approval", BingeSentiment.Caution),
    MediaCardStatus("Available", BingeSentiment.Positive),
    MediaCardStatus("Partially available", BingeSentiment.Neutral),
)

private val HeroScores = listOf(
    ExternalScore(ExternalScoreKind.CriticsFresh, "92%", "Critics 92 percent"),
    ExternalScore(ExternalScoreKind.Audience, "88%", "Audience 88 percent"),
    ExternalScore(ExternalScoreKind.Imdb, "8.1", "IMDb 8.1"),
)

@Composable
private fun StatusRow(position: Int, focused: Boolean) {
    val items = List(StatusCycle.size + 1) { index -> hubItem(index).copy(status = StatusCycle.getOrNull(index)) }
    val titles = TvExpandingTitles(count = items.size, at = { items.getOrNull(it) }, loops = false)
    TvExpandingRowBody(
        title = "Requests",
        titles = titles,
        position = position,
        item = items[position],
        extras = { Extras },
        state = TvExpandingRowState(isFocused = focused, expanded = focused, arrival = { 1f }),
        strip = rememberLazyListState(initialFirstVisibleItemIndex = if (focused) position + 1 else position),
    )
}

/** A row at rest with a status on each poster: requested, pending approval, available, partially available, and one with none. */
@Composable
fun TvExpandingRowStatusRestingSample() {
    SampleColumn { StatusRow(position = 0, focused = false) }
}

/** A row focused on a pending title: the dot is on the open slot, and the posters beside it keep theirs. */
@Composable
fun TvExpandingRowStatusFocusedSample() {
    SampleColumn { StatusRow(position = 1, focused = true) }
}

/** The hero with every new field: the tagline under the logo, then the status and the review scores on a line of their own. */
@Composable
fun TvExpandingHeroStatusScoresSample() {
    SampleColumn {
        TvExpandingHeroCard(
            hero = Hero.copy(tagline = "One last job.", status = StatusCycle[2], externalScores = HeroScores),
            extras = { Extras.copy(runtimeMinutes = 131) },
            isFocused = false,
        )
    }
}

/** The hero with only a status: one extra line, and the synopsis gives up a line for it so the card does not grow. */
@Composable
fun TvExpandingHeroStatusOnlySample() {
    SampleColumn {
        TvExpandingHeroCard(hero = Hero.copy(status = StatusCycle[0]), extras = { Extras.copy(runtimeMinutes = 131) }, isFocused = true)
    }
}
