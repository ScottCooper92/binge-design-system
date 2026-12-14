@file:OnePerScreen(fullScreen = true)
@file:SelfDescribing

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.component.BingeMessageDialog
import com.binge.designsystem.component.DetailStat
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultKind
import com.binge.designsystem.component.StatusChip
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.preview.WithPreviewImage
import com.binge.designsystem.template.CollectionDetail
import com.binge.designsystem.template.CollectionDetailCallbacks
import com.binge.designsystem.template.CollectionDetailScreen
import com.binge.designsystem.template.CollectionDetailState
import com.binge.designsystem.template.ScreenFooter
import com.binge.designsystem.theme.BingeSentiment

private const val PREVIEW_WIDTH_PX = 640
private const val PREVIEW_HEIGHT_PX = 360
private const val OVERVIEW =
    "Three friends, one lighthouse and a coastline that keeps changing. The series follows what they find there, and what it costs them to leave."
private const val BLURB =
    "The friends return to the coast to find the lighthouse lit again. Nobody admits to having lit it, and the tide tables no longer agree with the sea."

private fun parts(blurbs: Boolean = true, backdrops: Boolean = true) =
    listOf("The Lighthouse", "The Lighthouse II: Low Tide", "The Lighthouse III: Dead Reckoning").mapIndexed { i, name ->
        MediaResult(
            key = "p$i",
            kind = MediaResultKind.Poster,
            imageUrl = null,
            backdropUrl = if (backdrops) "sample://backdrop" else null,
            name = name,
            rating = if (i == 2) null else 7f + i,
            meta = (2019 + i * 2).toString(),
            blurb = if (blurbs) BLURB else null,
        )
    }

private fun sampleCollection(
    overview: String? = OVERVIEW,
    parts: List<MediaResult> = parts(),
    posterUrl: String? = "sample://poster",
    partsHeading: String? = "Movies",
) = CollectionDetail(
    title = "The Lighthouse Collection",
    posterUrl = posterUrl,
    backdropUrl = posterUrl?.let { "sample://backdrop" },
    metaText = "3 movies",
    genres = listOf("Drama", "Mystery"),
    stats =
        listOf(
            DetailStat(Icons.Filled.Star, "7.8", "Average"),
            DetailStat(Icons.Filled.Movie, "3", "Movies"),
            DetailStat(Icons.Filled.CalendarMonth, "2019–2023", "Released"),
        ),
    overview = overview,
    partsHeading = partsHeading,
    parts = parts,
    emptyTitle = "No movies yet",
    emptyMessage = "This collection has no titles to show.",
)

@Composable
private fun SampleScreen(state: CollectionDetailState, withFooter: Boolean = false) {
    var info by remember { mutableStateOf<String?>(null) }
    ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
        WithPreviewImage(PREVIEW_WIDTH_PX, PREVIEW_HEIGHT_PX) {
            CollectionDetailScreen(
                state = state,
                callbacks = CollectionDetailCallbacks(onBack = LocalDemoBack.current, onRetry = {}, onOpenPart = { info = it }),
                partTrailing = { part ->
                    if (part.key != "p1") {
                        { StatusChip("Available", BingeSentiment.Positive) }
                    } else {
                        null
                    }
                },
                footer =
                    if (withFooter) {
                        {
                            ScreenFooter {
                                Button(
                                    onClick = { info = "Request all" },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text("Request all") }
                            }
                        }
                    } else {
                        null
                    },
            )
            info?.let { BingeMessageDialog(title = "Opened", message = it, onDismiss = { info = null }) }
        }
    }
}

/** A collection's page: the film page's hero with its genres and facts, the overview that expands, then each part as a card with its backdrop on top, its status, rating, year and a four-line blurb, in one, two or three columns, and a pinned request button. */
@Composable
fun CollectionDetailReadySample() = SampleScreen(CollectionDetailState.Content(sampleCollection()), withFooter = true)

/** The page on its way: the hero's plate with its genres and facts, a block of prose, a heading row and four placeholder cards in the loaded page's own room. */
@Composable
fun CollectionDetailLoadingSample() =
    SampleScreen(CollectionDetailState.Loading(hasPartsHeading = true, hasPoster = true, genres = true, stats = 3))

/** The page failed: the message over the back control, with Try again. */
@Composable
fun CollectionDetailFailedSample() = SampleScreen(CollectionDetailState.Failed(ErrorKind.Network))

/** A collection with no titles: the app's own words over the back control. */
@Composable
fun CollectionDetailEmptySample() = SampleScreen(CollectionDetailState.Content(sampleCollection(parts = emptyList())))

/** A collection with a poster and no backdrop, as a hand-made box set often is: the poster is the picture behind the hero, and beside the title at an expanded width. */
@Composable
fun CollectionDetailPosterOnlySample() =
    SampleScreen(
        CollectionDetailState.Content(
            sampleCollection().let {
                CollectionDetail(
                    it.title,
                    null,
                    it.posterUrl,
                    it.metaText,
                    it.overview,
                    it.overviewHeading,
                    it.partsHeading,
                    it.parts,
                    it.emptyTitle,
                    it.emptyMessage,
                    it.genres,
                    it.stats,
                )
            },
        ),
    )

/** The parts with no picture at all: each card's image is the placeholder, and its text is as tall as it is with one. */
@Composable
fun CollectionDetailNoBackdropSample() = SampleScreen(CollectionDetailState.Content(sampleCollection(parts = parts(backdrops = false))))

/** A collection with an overview and no parts heading: the cards start a gap under the overview rather than hard against it. */
@Composable
fun CollectionDetailNoHeadingSample() = SampleScreen(CollectionDetailState.Content(sampleCollection(partsHeading = null)))

/** A collection with no overview and no blurbs: those blocks take no room, and the cards stay as short as their text. */
@Composable
fun CollectionDetailPlainSample() =
    SampleScreen(CollectionDetailState.Content(sampleCollection(overview = null, parts = parts(blurbs = false))))
