package com.binge.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import com.binge.designsystem.R
import com.binge.designsystem.navOverlayEnd
import com.binge.designsystem.navOverlayStart
import com.binge.designsystem.template.readingEndInset
import com.binge.designsystem.template.readingStartInset

/** What a [DetailPeopleRail] draws for one person: their [name], a one-line [subtitle] (a character, a job) and the [photoUrl], already built. */
@Immutable
class DetailPerson(
    val name: String,
    val subtitle: String?,
    val photoUrl: String?,
)

/**
 * What a [DetailPosterRail] draws for one title: the [posterUrl], already built, the [title] and its [rating], an optional [status] badge,
 * a [progress] bar and a one-line [subtitle] (a role, a year). The caller owns the words.
 */
@Immutable
class DetailPoster(
    val posterUrl: String?,
    val title: String,
    val rating: Float?,
    val status: MediaCardStatus? = null,
    val progress: Float? = null,
    val subtitle: String? = null,
)

/**
 * A detail page's row of people (a cast, a crew): a titled [MediaCarousel] of [PersonCard]s, drawn from [people] by [person]. [itemKey] is
 * each person's stable key, [onOpen] is handed the tapped item, and [onSeeAll], when given, makes the heading a link to the full list. The
 * row's side inset is the page's reading inset, so its first card lines up with the page's copy. [cardStyle] is how each person is drawn:
 * the default tile, or [PersonCardStyle.Compact] for a cast row. Draws nothing for an empty list.
 *
 * @need show a detail page's cast or crew as a titled row of people
 * @group detail
 * @replaces a hand-built MediaCarousel of PersonCards
 * @sample DetailPeopleRailSample
 */
@Composable
fun <T> DetailPeopleRail(
    title: String,
    people: List<T>,
    itemKey: (T) -> Any,
    person: (T) -> DetailPerson,
    onOpen: (T) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
    horizontalPadding: Dp = Dp.Unspecified,
    cardStyle: PersonCardStyle = PersonCardStyle.Default,
) {
    if (people.isEmpty()) return
    val rail = railInsets(horizontalPadding)
    MediaCarousel(
        title = title,
        items = people,
        itemKey = itemKey,
        modifier = modifier,
        onMoreClick = onSeeAll,
        onEndTileClick = null,
        horizontalPadding = rail.horizontal,
        startPadding = rail.startEdge + navOverlayStart(),
        endPadding = rail.endEdge + navOverlayEnd(),
    ) { _, item ->
        val shown = person(item)
        PersonCard(
            name = shown.name,
            subtitle = shown.subtitle,
            photoUrl = shown.photoUrl,
            onClick = { onOpen(item) },
            style = cardStyle,
        )
    }
}

/**
 * A detail page's row of posters (similar titles, recommendations, a person's credits): a titled [MediaCarousel] of [MediaCard]s, drawn
 * from [items] by [poster]. [itemKey] is each item's stable key, [onOpen] is handed the tapped item, and [onSeeAll], when given, adds
 * the trailing see-all tile and makes the heading a link. The row's side inset is the page's reading inset. Draws nothing for an empty list.
 *
 * @need show a detail page's similar or related titles as a titled row of posters
 * @group detail
 * @replaces a hand-built MediaCarousel of MediaCards
 * @sample DetailPosterRailSample
 */
@Composable
fun <T> DetailPosterRail(
    title: String,
    items: List<T>,
    itemKey: (T) -> Any,
    poster: (T) -> DetailPoster,
    onOpen: (T) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
    horizontalPadding: Dp = Dp.Unspecified,
) {
    if (items.isEmpty()) return
    val rail = railInsets(horizontalPadding)
    MediaCarousel(
        title = title,
        items = items,
        itemKey = itemKey,
        modifier = modifier,
        onMoreClick = onSeeAll,
        horizontalPadding = rail.horizontal,
        startPadding = rail.startEdge + navOverlayStart(),
        endPadding = rail.endEdge + navOverlayEnd(),
    ) { _, item ->
        val shown = poster(item)
        MediaCard(
            posterUrl = shown.posterUrl,
            title = shown.title,
            rating = shown.rating,
            onClick = { onOpen(item) },
            modifier = Modifier.width(dimensionResource(R.dimen.card_width)),
            status = shown.status,
            progress = shown.progress,
            subtitle = shown.subtitle,
        )
    }
}

/**
 * The one-line variant of [DetailPeopleRail], for a cast that reads as a line of names: under its heading each person is a single line of
 * name and role ("Amara Okafor · Lead") with no photo, in a row that scrolls sideways. [itemKey], [person] (its photo is not drawn), [onOpen]
 * and [onSeeAll] are as in [DetailPeopleRail]. Each name is a tap target of the minimum touch size and is read out with its role. Draws
 * nothing for an empty list.
 *
 * @need show a detail page's cast as a compact one-line row of names and roles
 * @group detail
 * @replaces a hand-built LazyRow of name and role text
 * @sample DetailPeopleLineSample
 */
@Composable
fun <T> DetailPeopleLine(
    title: String,
    people: List<T>,
    itemKey: (T) -> Any,
    person: (T) -> DetailPerson,
    onOpen: (T) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
    horizontalPadding: Dp = Dp.Unspecified,
) {
    if (people.isEmpty()) return
    val rail = railInsets(horizontalPadding)
    Column(modifier) {
        SectionHeader(
            title = title,
            onMoreClick = onSeeAll,
            horizontalPadding = rail.horizontal,
            startPadding = rail.startEdge + navOverlayStart(),
            endPadding = rail.endEdge + navOverlayEnd(),
        )
        LazyRow(
            contentPadding = PaddingValues(start = rail.startEdge, end = rail.endEdge),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_m)),
        ) {
            items(people, key = itemKey) { item ->
                val shown = person(item)
                val roleColor = MaterialTheme.colorScheme.onSurfaceVariant
                val separator = stringResource(R.string.log_row_meta_separator)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(shown.name) }
                        if (!shown.subtitle.isNullOrBlank()) {
                            withStyle(SpanStyle(color = roleColor)) { append("$separator${shown.subtitle}") }
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(role = Role.Button) { onOpen(item) },
                )
            }
        }
    }
}

/**
 * A detail rail's side insets. A [horizontalPadding] the caller gave is theirs, on both sides; left unspecified, each side is the
 * page's reading inset at that edge of the pane, which is smaller on the edge a pane shares with another. The overlay a shell
 * publishes is added by the rail, as for any carousel.
 */
@Composable
private fun railInsets(horizontalPadding: Dp): RailInsets =
    if (horizontalPadding.isSpecified) {
        RailInsets(horizontalPadding, horizontalPadding, horizontalPadding)
    } else {
        RailInsets(readingStartInset(), readingStartInset(), readingEndInset())
    }

private class RailInsets(
    val horizontal: Dp,
    val startEdge: Dp,
    val endEdge: Dp,
)
