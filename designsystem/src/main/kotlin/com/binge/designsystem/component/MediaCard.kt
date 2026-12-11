package com.binge.designsystem.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.SubcomposeAsyncImage
import com.binge.designsystem.CARD_ASPECT_RATIO
import com.binge.designsystem.R
import com.binge.designsystem.component.ImagePlaceholder
import com.binge.designsystem.component.MediaCardAction
import com.binge.designsystem.component.MediaTypeTag
import com.binge.designsystem.component.MediaTypeTagType
import com.binge.designsystem.modifier.describedAs
import com.binge.designsystem.modifier.skeleton
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.BingeTheme
import com.binge.designsystem.theme.fill

/**
 * A poster tile for a grid or carousel: the image with a title, rating and optional badges and progress.
 *
 * [favourite] marks the title as a favourite with a small filled heart at the poster's top-end corner, as [status] marks where a request stands
 * with a dot: drawn, not tappable, with no ripple and no focus target of its own. The card announces "Favourite" in its merged state description,
 * ahead of the [status] label ("Arrival, Favourite, Available"). When the corner holds more than one mark they sit side by side
 * and never overlap, in this order from the start: the watched mark or the unwatched count, the favourite heart, the status dot, then the [topEndAction].
 *
 * [watched] draws a tick on a scrim disc and [unwatchedCount] a count badge (above 99 it reads "99+"), for a title or a series the user has or has
 * not finished. They stand for one fact, so a watched card draws the tick alone, and a count of zero draws nothing. Like the heart they are drawn, not
 * tappable; the card announces "Watched" or "3 unwatched" first in its merged state description ("Arrival, Watched, Favourite, Available").
 *
 * @need show a poster tile with a title and rating
 * @group media
 * @replaces a hand-built poster Column with a caption
 */
@Composable
fun MediaCard(
    posterUrl: String?,
    title: String,
    rating: Float?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topEndAction: MediaCardAction? = null,
    typeBadge: MediaTypeTagType? = null,
    userRating: Float? = null,
    status: MediaCardStatus? = null,
    progress: Float? = null,
    subtitle: String? = null,
    favourite: Boolean = false,
    watched: Boolean = false,
    unwatchedCount: Int? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    // The marks are drawn, so what they mean is in the card's own announcement: the watched state first, then the favourite, then the status.
    val favouriteLabel = stringResource(R.string.media_card_favourite)
    val separator = stringResource(R.string.list_separator)
    val watchedLabel = stringResource(R.string.media_card_watched)
    val unwatched = unwatchedCount?.takeIf { it > 0 && !watched }
    val unwatchedLabel = unwatched?.let { pluralStringResource(R.plurals.media_card_unwatched_count, it, it) }
    val announcedState =
        listOfNotNull(watchedLabel.takeIf { watched }, unwatchedLabel, favouriteLabel.takeIf { favourite }, status?.label)
            .joinToString(separator)
            .ifEmpty { null }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clickable(
                // `detectTapGestures` is a gesture detector and `semantics { onClick }` an accessibility action;
                // neither makes a focus target, so nothing navigating by focus could reach a poster. `clickable`
                // supplies focusability, and the interaction source hands the scale above the press signal it once read from the detector.
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            // A dot or a heart alone cannot carry what it marks, so its words join the card's own announcement ("Arrival, Favourite, Available").
            .semantics { if (announcedState != null) stateDescription = announcedState },
    ) {
        Card(
            shape = BingeShapes.MediaCard,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(CARD_ASPECT_RATIO),
            ) {
                SubcomposeAsyncImage(
                    model = posterUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = { ImagePlaceholder(Modifier.fillMaxSize()) },
                    error = { ImagePlaceholder(Modifier.fillMaxSize()) },
                )
                MediaCardOverlays(
                    rating = rating,
                    userRating = userRating,
                    typeBadge = typeBadge,
                    status = status,
                    favourite = favourite,
                    watched = watched,
                    unwatchedCount = unwatched,
                    topEndAction = topEndAction,
                    liftChips = progress != null,
                )
                if (progress != null) {
                    MediaCardProgress(progress = progress, modifier = Modifier.align(Alignment.BottomCenter))
                }
            }
        }
        if (subtitle == null) MediaCardTitle(title) else MediaCardTitle(title, subtitle)
    }
}

/**
 * How far into the title the user is, as a pill inset from the poster's bottom edge, clear of its rounded corners.
 * [progress] is clamped to 0..1. It reports itself as a progress bar, so a screen reader says how far along the title is.
 */
@Composable
private fun MediaCardProgress(progress: Float, modifier: Modifier = Modifier) {
    val fraction = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .padding(dimensionResource(R.dimen.card_rating_padding))
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.card_progress_height))
            .clip(BingeShapes.Pill)
            .background(BingeTheme.colors.onScrim.copy(alpha = PROGRESS_TRACK_ALPHA))
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

/**
 * The card's caption, always two lines so a one-line title and a two-line one leave the row the same
 * height. Shared with [MediaCardSkeleton] rather than repeated there: the placeholder's whole job is to
 * reserve this, and a style or padding change that moved one and not the other is the drift it exists to
 * prevent.
 */
@Composable
private fun MediaCardTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
        minLines = 2,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.card_title_padding_h),
                vertical = dimensionResource(R.dimen.card_title_padding_v),
            ),
    )
}

/**
 * The caption with a second line under the title, such as the episode a card opens: the title and [subtitle] take a
 * line each, so the band keeps the two-line height of a plain caption.
 */
@Composable
private fun MediaCardTitle(title: String, subtitle: String) {
    val style = MaterialTheme.typography.bodySmall
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.card_title_padding_h),
                vertical = dimensionResource(R.dimen.card_title_padding_v),
            ),
    ) {
        Text(
            text = title,
            style = style.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = style,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * What a poster grid draws in a [MediaCard]'s place while it loads: the poster plate, and the blank title
 * band the card fills beneath it.
 *
 * The band is the point. A cell that reserved the poster alone measured 46dp short of the card replacing
 * it, and a grid's first cell keeps its corner whatever its height — so the check that compares positions
 * passed while every row below the first dropped on resolve — the same shape found next door in the
 * carousel skeleton.
 *
 * [description] names the loading state for a screen reader; without one it stays silent.
 *
 * @need show a loading placeholder for a poster grid
 * @group feedback
 */
@Composable
fun MediaCardSkeleton(modifier: Modifier = Modifier, description: String? = null) {
    Column(modifier = modifier.fillMaxWidth().describedAs(description)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(CARD_ASPECT_RATIO)
                .skeleton(visible = true),
        )
        MediaCardTitle(title = " ")
    }
}

/**
 * The stacked poster overlays: the community [rating] bottom-start, the user's own [userRating] as an
 * accent chip bottom-end, the [typeBadge] top-start (for mixed movie/TV grids), and the contextual
 * [topEndAction] top-end, with the [favourite] heart and the [status] dot beside it. Each is optional so a plain [MediaCard] renders an image alone.
 */
@Composable
private fun MediaCardOverlays(
    rating: Float?,
    userRating: Float?,
    typeBadge: MediaTypeTagType?,
    status: MediaCardStatus?,
    favourite: Boolean,
    watched: Boolean,
    unwatchedCount: Int?,
    topEndAction: MediaCardAction?,
    liftChips: Boolean,
) {
    val badgeInset = dimensionResource(R.dimen.card_badge_inset)
    // Over a progress bar the rating chips sit just above it rather than on it.
    val chipLift =
        if (liftChips) {
            Modifier.padding(
                bottom = dimensionResource(R.dimen.card_progress_height) + dimensionResource(R.dimen.padding_xs),
            )
        } else {
            Modifier
        }
    Box(modifier = Modifier.fillMaxSize()) {
        if (rating != null) {
            RatingChip(
                rating = rating,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .then(chipLift)
                    .padding(dimensionResource(R.dimen.card_rating_padding)),
            )
        }
        if (userRating != null) {
            RatingChip(
                rating = userRating,
                tone = RatingChipTone.Accent,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .then(chipLift)
                    .padding(dimensionResource(R.dimen.card_rating_padding)),
            )
        }
        if (typeBadge != null) {
            MediaTypeTag(
                type = typeBadge,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(badgeInset),
            )
        }
        if (status != null || favourite || watched || unwatchedCount != null || topEndAction != null) {
            // The watched mark or the unwatched count, the favourite heart, the status dot and the action share the top-end corner: each sits to the start of the next, never under it.
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        dimensionResource(
                            if (topEndAction != null) R.dimen.card_action_inset else R.dimen.card_rating_padding,
                        ),
                    ),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_xs)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (watched) {
                    WatchedMark()
                } else if (unwatchedCount != null) {
                    UnwatchedCountMark(unwatchedCount)
                }
                if (favourite) FavouriteMark()
                if (status != null) {
                    // The chip's dot, a little larger, on a thin scrim so it holds 3:1 over a bright poster. The label is in the card's semantics.
                    StatusDot(
                        fill = status.sentiment.fill(),
                        dotSize = dimensionResource(R.dimen.media_card_status_dot_size),
                        haloSize = dimensionResource(R.dimen.media_card_status_dot_halo_size),
                        overArtwork = true,
                    )
                }
                if (topEndAction != null) MediaCardActionButton(action = topEndAction)
            }
        }
    }
}

@Composable
private fun MediaCardActionButton(action: MediaCardAction, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(dimensionResource(R.dimen.card_action_button_size))
            .clip(CircleShape)
            .background(BingeTheme.colors.scrim.copy(alpha = ACTION_SCRIM_ALPHA)),
        contentAlignment = Alignment.Center,
    ) {
        BingeTooltip(text = action.contentDescription, modifier = Modifier.fillMaxSize()) {
            IconButton(onClick = action.onClick, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = action.contentDescription,
                    tint = BingeTheme.colors.onScrim,
                    modifier = Modifier.size(dimensionResource(R.dimen.card_action_icon_size)),
                )
            }
        }
    }
}

private const val ACTION_SCRIM_ALPHA = 0.65f
private const val PROGRESS_TRACK_ALPHA = 0.35f
