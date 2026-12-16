package com.binge.designsystem.tv.template

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.component.WrappingRow
import com.binge.designsystem.modifier.describedAs
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.component.BingeTvInitialsAvatar
import com.binge.designsystem.tv.component.TvCompactButton
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.component.TvImageKind
import com.binge.designsystem.tv.component.TvProgressTrack
import com.binge.designsystem.tv.component.TvSkeletonBlock
import com.binge.designsystem.tv.component.TvSkeletonLine
import com.binge.designsystem.tv.component.TvSkeletonParagraph
import com.binge.designsystem.tv.component.tvDetailHeroBand
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.tvEntryFocusGroup
import com.binge.designsystem.tv.layout.TvLayoutAnchors
import com.binge.designsystem.tv.layout.tvLayoutAnchor
import com.binge.designsystem.tv.nav.tvContentGutterStart
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val SKELETON_NAME_WIDTH = 0.55f
private const val SKELETON_LINE_WIDTH = 0.8f
private const val SKELETON_METER_LABEL_WIDTH = 0.5f
private const val SKELETON_STAT_VALUE_WIDTH = 0.5f
private const val SKELETON_STAT_LABEL_WIDTH = 0.8f
private const val SKELETON_METER_VALUE_LINES = 2
private const val SKELETON_METER_VALUE_LAST_LINE = 0.6f
private const val METER_VALUE_LINES = 2
private const val NAME_MAX_LINES = 2

/** The tags a profile page's header and its skeleton both carry, so a test measures that loading reserves what the page fills. */
internal object TvProfileAnchors {
    val AVATAR: String = TvLayoutAnchors.entry("profile-avatar")
    val COPY: String = TvLayoutAnchors.entry("profile-copy")
    val METERS: String = TvLayoutAnchors.entry("profile-meters")
    val STATS: String = TvLayoutAnchors.entry("profile-stats")
    val ACTIONS: String = TvLayoutAnchors.entry("profile-actions")
}

/**
 * A button in a profile's header, such as the way to the user's settings. The app owns the words.
 *
 * @property label what the button says, and what a screen reader reads.
 * @property icon the glyph drawn before the label.
 * @property focusRequester attached to the button, so an app that opens a sheet from it can return focus to it when the sheet closes
 *   (the `restoreTo` of the sheet's closer). Null leaves the button to the page's own memory of the button that last held focus.
 */
@Immutable
data class TvProfileAction(
    val label: String,
    val icon: ImageVector,
    val focusRequester: FocusRequester? = null,
    val onClick: () -> Unit,
)

/**
 * One allowance on a profile, as the page draws it: a [label], the app's own words for where the user stands in [value], and, when the
 * allowance has a limit, how much of it is used as a bar.
 *
 * @property value the words under the bar, such as "3 of 10 left this week" or "Unlimited". Nothing is added to it.
 * @property fraction how much is used, 0 to 1, drawn as a bar; null draws no bar, for an allowance with no limit. The bar's place is
 *   held either way, so a meter without one is as tall as a meter with one.
 */
@Immutable
data class TvProfileMeter(
    val label: String,
    val value: String,
    val fraction: Float? = null,
)

/** One figure in a profile's strip of stats: a [value] over its [label], both already worded. */
@Immutable
data class TvProfileStat(
    val value: String,
    val label: String,
)

/**
 * A signed-in user as the page draws them, every word already in the user's language.
 *
 * @property avatarUrl their picture; null, blank, or a picture that has not loaded draws their initials in the same circle.
 * @property lines a few quiet lines under the name, such as their role and how they signed in, their email and when they joined, each cut
 *   to one line with an ellipsis. Blank lines are not drawn.
 * @property meters their allowances, side by side and wrapping onto a further line when they do not fit.
 * @property stats a strip of figures under the meters.
 * @property actions buttons in the header. The first is the page's first focus stop; with none, it is the first row.
 */
@Immutable
data class TvProfile(
    val name: String,
    val avatarUrl: String? = null,
    val lines: List<String> = emptyList(),
    val meters: List<TvProfileMeter> = emptyList(),
    val stats: List<TvProfileStat> = emptyList(),
    val actions: List<TvProfileAction> = emptyList(),
)

/** The three states of a profile page. */
sealed interface TvProfilePageState {
    /**
     * The profile is on its way: the header and [rows] rows as placeholders. The counts are how many of each part the header is
     * expected to have, as the app last knew them or as it usually is, so what loads in fills the place held for it.
     */
    @Immutable
    class Loading(
        val lines: Int = 2,
        val meters: Int = 2,
        val stats: Int = 3,
        val actions: Int = 1,
        val rows: Int = 2,
    ) : TvProfilePageState

    /**
     * The profile could not be read: the failure in place of the page, with Try again as its focus stop when [onRetry] is set. A
     * failure the app cannot retry has no button, because a dead button is worse than none on a remote.
     */
    @Immutable
    class Failed(
        val failure: TvFailure,
        val onRetry: (() -> Unit)?,
    ) : TvProfilePageState

    /**
     * The profile, and [rows] of titles under it, such as their requests or their history, each row's items in the order the app
     * wants them. A row with no titles is not drawn; one with a failure draws it with a retry; one that is loading holds its place.
     * With no row to draw, [noRowsMessage] stands where they would.
     */
    @Immutable
    class Ready(
        val profile: TvProfile,
        val rows: List<TvHubRow<TvHubItem>>,
        val noRowsMessage: String,
    ) : TvProfilePageState
}

/**
 * A signed-in user's page: a header with their avatar, name and a few quiet lines, their allowances as meters, a strip of stats and
 * buttons, then rows of titles that open under focus. The app supplies the data, already worded; the page has no copy of its own and
 * nothing here loads anything.
 *
 * Host it as a full-screen overlay and hand it the [closer] built with the `restoreTo` of what opened it: Back closes the page through it,
 * so focus returns there. First focus is the first button in the header, or the first row when there is none, and with neither
 * nothing takes it and Back alone leaves. ↑ from the first row goes to the first button and, with none, stays on the row. Meters and stats
 * are not focus stops; a screen reader reads each as one item.
 *
 * @need show a signed-in user's profile with their allowances, stats and actions above rows of titles on a tv screen
 * @group tv
 * @replaces a hand-built tv profile or account page with its own header, meters and rows
 * @sample TvProfilePageSample
 *
 * @param closer closes the overlay the page is in; Back calls it, and the page reports its disposal to it.
 * @param onItemClick a title was opened: its row's key, its position in the row and the item.
 * @param extras a title's logo and certification by [TvHubItem.key], or null while the app has none.
 *   Return a non-null [TvTitleExtras] once the load ends, including when it fails (for example `TvTitleExtras(logoUrl = null, certification = null)`): until then an open card whose title has no backdrop shows neither its name nor its poster, only the plain plate. If you fill a backdrop in from the same details, publish it with the extras or before them.
 * @param onNeedExtras a title's extras are wanted and [extras] has none; load them and put them where [extras] reads. Not called again once it has them.
 * @param onRowVisible a row took focus, by its key.
 * @param onVisitEnded how far down the page the visit got, as the index of the deepest part focus reached (the header is 0), once as
 *   the page leaves; null when focus never reached any.
 * @param loadingDescription what a screen reader says while the page loads.
 */
@Composable
fun TvProfilePage(
    state: TvProfilePageState,
    closer: TvOverlayCloser,
    onItemClick: (rowKey: String, index: Int, item: TvHubItem) -> Unit,
    extras: (key: String) -> TvTitleExtras?,
    onNeedExtras: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    onRowVisible: (key: String) -> Unit = {},
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loadingDescription: String? = null,
    initialFocusedRowKey: String? = null,
) {
    when (state) {
        is TvProfilePageState.Loading -> {
            closer.ReportDisposal()
            BackHandler { closer.close() }
            TvProfileSkeleton(
                modifier = modifier,
                description = loadingDescription,
                lines = state.lines,
                meters = state.meters,
                stats = state.stats,
                actions = state.actions,
                rows = state.rows,
            )
        }
        is TvProfilePageState.Failed -> TvFailedPage(state.failure, state.onRetry, closer, modifier, hosting)
        is TvProfilePageState.Ready -> {
            val profile = state.profile
            TvHeaderRowsPage(
                header = TvHeaderRowsHeader(
                    title = profile.name,
                    overline = null,
                    summary = null,
                    artwork = {},
                    poster = {},
                    readerPosterUrl = null,
                    readerBackdropUrl = null,
                    readerStillKind = TvImageKind.Person,
                    custom = { entry -> TvProfileHeader(profile, entry) },
                    customHasEntry = profile.actions.isNotEmpty(),
                ),
                rows = state.rows,
                noRowsMessage = state.noRowsMessage,
                closer = closer,
                onRowItemClick = onItemClick,
                modifier = modifier,
                hosting = hosting,
                extras = rememberTvExtrasSource(extras, onNeedExtras),
                onRowVisible = onRowVisible,
                onVisitEnded = onVisitEnded,
                initialFocusedRowKey = initialFocusedRowKey,
            )
        }
    }
}

/**
 * The loading state of a profile page: a circle, the name and [lines] quiet lines as plates, [meters] allowances, [stats] figures and
 * [actions] buttons, then [rows] rows of placeholder posters, laid out where the loaded page puts them so nothing moves when the
 * content arrives. The counts are what the header is expected to have: a header with more of a part than that grows when it loads.
 *
 * Nothing in it is focusable, so while it shows the D-pad has nowhere to go, and Back is the host's. [description] names the state for a
 * screen reader.
 *
 * @need show a loading placeholder for a signed-in user's profile page on a tv screen
 * @group tv
 * @sample TvProfileSkeletonSample
 */
@Composable
fun TvProfileSkeleton(
    modifier: Modifier = Modifier,
    description: String? = null,
    lines: Int = 2,
    meters: Int = 2,
    stats: Int = 3,
    actions: Int = 1,
    rows: Int = 2,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .describedAs(description),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_page_section_gap)),
    ) {
        TvProfileHeaderFrame(
            modifier = Modifier.tvLayoutAnchor(TvLayoutAnchors.entry(TvLayoutAnchors.HERO_KEY)),
            avatar = { TvSkeletonBlock(Modifier.fillMaxSize(), shape = BingeShapes.Pill) },
            copy = {
                TvSkeletonLine(MaterialTheme.typography.headlineLarge, SKELETON_NAME_WIDTH)
                repeat(lines) { TvSkeletonLine(MaterialTheme.typography.bodyLarge, SKELETON_LINE_WIDTH) }
            },
            meters = if (meters > 0) {
                {
                    repeat(meters) {
                        TvProfileMeterFrame(
                            label = { TvSkeletonLine(MaterialTheme.typography.labelLarge, SKELETON_METER_LABEL_WIDTH) },
                            bar = {
                                TvSkeletonBlock(
                                    Modifier.fillMaxWidth().height(dimensionResource(TvR.dimen.tv_poster_progress_height)),
                                )
                            },
                            value = {
                                TvSkeletonParagraph(
                                    MaterialTheme.typography.bodyMedium,
                                    SKELETON_METER_VALUE_LINES,
                                    SKELETON_METER_VALUE_LAST_LINE,
                                )
                            },
                        )
                    }
                }
            } else {
                null
            },
            stats = if (stats > 0) {
                {
                    repeat(stats) {
                        TvProfileStatFrame(
                            value = { TvSkeletonLine(MaterialTheme.typography.titleLarge, SKELETON_STAT_VALUE_WIDTH) },
                            label = { TvSkeletonLine(MaterialTheme.typography.labelMedium, SKELETON_STAT_LABEL_WIDTH) },
                        )
                    }
                }
            } else {
                null
            },
            actions = if (actions > 0) {
                {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(TvR.dimen.tv_compact_button_height))
                            .tvLayoutAnchor(TvProfileAnchors.ACTIONS),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
                    ) {
                        repeat(actions) {
                            TvSkeletonBlock(
                                Modifier
                                    .width(dimensionResource(TvR.dimen.tv_detail_page_action_primary_min_width))
                                    .height(dimensionResource(TvR.dimen.tv_compact_button_height)),
                            )
                        }
                    }
                }
            } else {
                null
            },
        )
        // Measured at their own height and clipped by the screen, as a loaded page's rows run off the bottom.
        Column(
            modifier = Modifier.wrapContentHeight(align = Alignment.Top, unbounded = true),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_page_section_gap)),
        ) {
            repeat(rows) { index -> TvExpandingPendingRow("", index) }
        }
    }
}

/** The loaded header: the one drawing of the profile, which [TvProfileSkeleton] mirrors part for part. */
@Composable
private fun TvProfileHeader(profile: TvProfile, entry: FocusRequester) {
    TvProfileHeaderFrame(
        avatar = {
            BingeTvInitialsAvatar(
                name = profile.name,
                size = dimensionResource(TvR.dimen.tv_profile_avatar_size),
                avatarUrl = profile.avatarUrl,
            )
        },
        copy = {
            Text(
                text = profile.name,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = NAME_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            profile.lines.filter { it.isNotBlank() }.forEach { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        meters = if (profile.meters.isNotEmpty()) {
            {
                profile.meters.forEach { meter ->
                    TvProfileMeterFrame(
                        label = {
                            Text(
                                text = meter.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        bar = {
                            // The bar's place is held with none, so a meter without a limit is as tall as one with.
                            val fraction = meter.fraction
                            if (fraction != null) {
                                TvProgressTrack(fraction)
                            } else {
                                Spacer(Modifier.height(dimensionResource(TvR.dimen.tv_poster_progress_height)))
                            }
                        },
                        value = {
                            Text(
                                text = meter.value,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                minLines = METER_VALUE_LINES,
                                maxLines = METER_VALUE_LINES,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        } else {
            null
        },
        stats = if (profile.stats.isNotEmpty()) {
            {
                profile.stats.forEach { stat ->
                    TvProfileStatFrame(
                        value = {
                            Text(
                                text = stat.value,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        label = {
                            Text(
                                text = stat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        } else {
            null
        },
        actions = if (profile.actions.isNotEmpty()) {
            {
                TvProfileActions(profile.actions, entry)
            }
        } else {
            null
        },
    )
}

/**
 * The header's buttons, one focus unit. Entry, whether the page's first arrival or a move up from the rows, lands on the button that last
 * held focus, and on the first before any has: the index rides `rememberSaveable`, so a page rebuilt after something opened over it
 * returns to the button that opened it.
 */
@Composable
private fun TvProfileActions(actions: List<TvProfileAction>, entry: FocusRequester) {
    var last by rememberSaveable { mutableIntStateOf(0) }
    val own = remember(actions.size) { List(actions.size) { FocusRequester() } }
    val requesters = actions.mapIndexed { index, action -> action.focusRequester ?: own[index] }
    WrappingRow(
        modifier = Modifier
            .fillMaxWidth()
            .tvLayoutAnchor(TvProfileAnchors.ACTIONS)
            .focusRequester(entry)
            .tvEntryFocusGroup(requesters[last.coerceIn(0, requesters.lastIndex)]),
        horizontalSpacing = dimensionResource(DesR.dimen.padding_m),
        verticalSpacing = dimensionResource(DesR.dimen.padding_m),
    ) {
        actions.forEachIndexed { index, action ->
            TvCompactButton(
                label = action.label,
                onClick = action.onClick,
                leadingIcon = action.icon,
                modifier = Modifier
                    .focusRequester(requesters[index])
                    .onFocusChanged { if (it.isFocused) last = index },
            )
        }
    }
}

/**
 * Where each part of the header goes, for the loaded header and its skeleton alike: the avatar and the copy beside it, then the meters,
 * the stats and the actions, each only when it has anything. The copy is at least as tall as the avatar, so a short name and few lines
 * leave the band as it was.
 */
@Composable
private fun TvProfileHeaderFrame(
    avatar: @Composable () -> Unit,
    copy: @Composable () -> Unit,
    meters: (@Composable () -> Unit)?,
    stats: (@Composable () -> Unit)?,
    actions: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val band = tvDetailHeroBand()
    val avatarSize = dimensionResource(TvR.dimen.tv_profile_avatar_size)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = tvContentGutterStart(),
                end = dimensionResource(TvR.dimen.tv_overscan_horizontal),
                top = band.contentTop,
            ),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_profile_block_gap)),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_page_hero_gap))) {
            Box(Modifier.size(avatarSize).tvLayoutAnchor(TvProfileAnchors.AVATAR)) { avatar() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = avatarSize)
                    .tvLayoutAnchor(TvProfileAnchors.COPY),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs)),
            ) {
                copy()
            }
        }
        meters?.let {
            WrappingRow(
                modifier = Modifier.fillMaxWidth().tvLayoutAnchor(TvProfileAnchors.METERS),
                horizontalSpacing = dimensionResource(DesR.dimen.padding_l),
                verticalSpacing = dimensionResource(DesR.dimen.padding_m),
                content = it,
            )
        }
        stats?.let {
            WrappingRow(
                modifier = Modifier.fillMaxWidth().tvLayoutAnchor(TvProfileAnchors.STATS),
                horizontalSpacing = dimensionResource(DesR.dimen.padding_l),
                verticalSpacing = dimensionResource(DesR.dimen.padding_m),
                content = it,
            )
        }
        actions?.invoke()
    }
}

/** One meter's column, a fixed width: its [label], its [bar] and its [value] under it. A screen reader reads the three as one item. */
@Composable
private fun TvProfileMeterFrame(
    label: @Composable () -> Unit,
    bar: @Composable () -> Unit,
    value: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(dimensionResource(TvR.dimen.tv_profile_meter_width))
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs)),
    ) {
        label()
        bar()
        value()
    }
}

/** One stat's column, a fixed width: its [value] over its [label]. A screen reader reads the two as one item. */
@Composable
private fun TvProfileStatFrame(value: @Composable () -> Unit, label: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .width(dimensionResource(TvR.dimen.tv_profile_stat_width))
            .semantics(mergeDescendants = true) {},
    ) {
        value()
        label()
    }
}
