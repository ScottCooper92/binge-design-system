package com.binge.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import coil3.compose.SubcomposeAsyncImage
import com.binge.designsystem.CARD_ASPECT_RATIO
import com.binge.designsystem.R
import com.binge.designsystem.theme.BingeShapes

/**
 * The shared full-width list **Row** (see the Card / Tile / Row taxonomy in CLAUDE.md): a tonal
 * surface holding an optional [leading] visual, a content column, and an optional [trailingContent]
 * element, stacked in a `LazyColumn`.
 *
 * `ListRow` owns the row chrome — rounded [containerColor] surface (`surfaceContainer` by default),
 * click, padding and gaps — so callers never re-roll it; pass a [containerColor] to tint a selected
 * row, or a [containerBrush] for a row that paints a gradient instead of a flat tone. The main line
 * is measured at [IntrinsicSize.Min], so [leading] and the [content] slot match each other's height
 * rather than each wrapping its own — the [content] slot's `Modifier` carries both `weight(1f)` and
 * `fillMaxHeight()`, so a caller with a short top group and a line it wants read as anchored to the
 * poster's bottom edge (a requester's name and date, say) reaches for a trailing `Spacer(weight(1f))`
 * between the two: on a short title the spacer pushes the bottom line down to the poster's height, and
 * on a title long enough to already exceed it the spacer simply has nothing left to give, so the two
 * groups sit stacked with no overlap and no clipping either way. Supply [leading] via [ListRowPoster]
 * (or an avatar) and [trailingContent] for an action or status element — [verticalAlignment] centers it
 * against the row's full matched height rather than pinning it to the top beside a two-line title.
 * Because that main line is measured at [IntrinsicSize.Min], wrapping content in [content] or [trailingContent] must be
 * a [WrappingRow], not a `FlowRow`: `FlowRow` reports fewer lines than it draws, so the card comes out too short and
 * clips what sits below. An optional [footer] spans the full inner width below the main line (e.g. a progress bar that also
 * runs under the poster).
 * A non-null [flowText] lays a passage out as one paragraph around [leading]: its first lines under the [content] column and beside the
 * visual, the rest at the full width below the visual's bottom edge. The row is then top-aligned and has no intrinsic measure, so put it in a
 * plain column, not under an `IntrinsicSize` parent. Null, the default, keeps the row as it was.
 * A non-null [selected] makes the row one choice of a single-select list: it takes `Role.RadioButton` and the selected
 * state, so a screen reader hears "Label, radio button, selected", and paints nothing itself (tint the row with
 * [containerColor], or show a tick, as the caller likes).
 *
 * @need show a full-width list row with a leading visual and text
 * @group rows
 * @replaces a hand-built clickable Row on a tonal surface
 */
@Composable
fun ListRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    // Wins over [containerColor] when set. The one thing a flat tone cannot express, and the only
    // reason a gradient call-to-action row (DiscoverEntryRow) would otherwise re-roll this chrome.
    containerBrush: Brush? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    trailingGap: Dp = dimensionResource(R.dimen.list_row_gap),
    footer: (@Composable () -> Unit)? = null,
    selected: Boolean? = null,
    flowText: ListRowFlowText? = null,
    content: @Composable RowScope.(Modifier) -> Unit,
) {
    val clickable = if (onClick != null && selected != null) {
        Modifier.selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
    } else if (onClick != null) {
        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .then(
                if (containerBrush != null) {
                    Modifier.background(containerBrush)
                } else {
                    Modifier.background(containerColor)
                },
            ).then(clickable)
            .padding(dimensionResource(R.dimen.list_row_padding)),
    ) {
        if (flowText != null) {
            ListRowFlowLine(
                flow = flowText,
                gap = dimensionResource(R.dimen.list_row_gap),
                trailingGap = trailingGap,
                verticalAlignment = verticalAlignment,
                leading = leading,
                trailingContent = trailingContent,
                content = content,
            )
        } else {
            Row(modifier = Modifier.height(IntrinsicSize.Min), verticalAlignment = verticalAlignment) {
                if (leading != null) {
                    leading()
                    Spacer(Modifier.width(dimensionResource(R.dimen.list_row_gap)))
                }
                content(Modifier.weight(1f).fillMaxHeight())
                if (trailingContent != null) {
                    Spacer(Modifier.width(trailingGap))
                    trailingContent()
                }
            }
        }
        if (footer != null) {
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_s)))
            footer()
        }
    }
}

/**
 * A list row's header line: the [title] (the row's primary text) with an optional [trailingContent] element
 * beside it — a status badge or action. Top-aligned so the trailing content stays put when the title wraps to
 * a second line, and the title takes the remaining width. This is the single home for a row title's
 * style, so every adopting row reads the same; drop it at the top of a [ListRow] content column.
 *
 * @need show a row title with a trailing badge or action
 * @group rows
 * @replaces a hand-built Row of title and trailing content
 */
@Composable
fun ListRowHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.Top) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailingContent != null) {
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_s)))
            trailingContent()
        }
    }
}

/**
 * The standard [ListRow] leading poster: a fixed-width image clipped to the row's poster corner,
 * over a tonal placeholder. [aspectRatio] defaults to [CARD_ASPECT_RATIO] (a portrait poster); pass
 * a wider ratio for backdrop-style stills. Pass [onClick] to make the poster tappable on its own
 * (e.g. opening the title while the row body opens an actions sheet) — the ripple stays clipped to
 * the poster's rounded corners. [onClickLabel] is what a screen reader announces for that tap, such as "Open title".
 *
 * @need lead a list row with a poster image
 * @group rows
 * @replaces a hand-built clipped image beside row text
 */
@Composable
fun ListRowPoster(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    width: Dp = dimensionResource(R.dimen.list_row_poster_width),
    aspectRatio: Float = CARD_ASPECT_RATIO,
    onClick: (() -> Unit)? = null,
    dimmed: Boolean = false,
    onClickLabel: String? = null,
) {
    Box(
        modifier = modifier
            .width(width)
            .aspectRatio(aspectRatio)
            .clip(BingeShapes.ListRowPoster)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(
                if (onClick != null) Modifier.clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick) else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            colorFilter = if (dimmed) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(POSTER_DIMMED_SATURATION) })
            } else {
                null
            },
            modifier = Modifier.fillMaxSize(),
            loading = { ImagePlaceholder(Modifier.fillMaxSize()) },
            error = { ImagePlaceholder(Modifier.fillMaxSize()) },
        )
    }
}

/** Desaturation for a dimmed poster — muted but still recognisable (0 = greyscale, 1 = full colour). */
private const val POSTER_DIMMED_SATURATION = 0.4f
