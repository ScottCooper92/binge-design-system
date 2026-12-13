@file:SelfDescribing
@file:CatalogGroup("Page templates")

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.catalog.CatalogGroup
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.component.TvButton
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.template.TvHubItem
import com.binge.designsystem.tv.template.TvHubRow
import com.binge.designsystem.tv.template.TvProfile
import com.binge.designsystem.tv.template.TvProfileAction
import com.binge.designsystem.tv.template.TvProfileMeter
import com.binge.designsystem.tv.template.TvProfilePage
import com.binge.designsystem.tv.template.TvProfilePageState
import com.binge.designsystem.tv.template.TvProfileSkeleton
import com.binge.designsystem.tv.template.TvProfileStat

private const val REQUESTS_KEY = "requests"
private const val WATCHED_KEY = "watched"

private val SampleRows = listOf(
    TvHubRow(REQUESTS_KEY, "Requests", List(9) { sampleCredit("request", it) }, onSeeAll = {}, seeAllLabel = "See all"),
    TvHubRow(WATCHED_KEY, "Recently watched", List(5) { sampleCredit("watched", it) }),
)

private val SampleActions = listOf(TvProfileAction(label = "Your settings", icon = Icons.Filled.Settings, onClick = {}))

private val FullProfile = TvProfile(
    name = "A Sample User",
    avatarUrl = null,
    lines = listOf("Administrator · Signed in with a media account", "sample.user@example.com", "Joined 12 March 2024"),
    meters = listOf(
        TvProfileMeter(label = "Movie requests", value = "3 of 10 left this week", fraction = 0.7f),
        TvProfileMeter(label = "Series requests", value = "1 of 4 left this week", fraction = 0.75f),
    ),
    stats = listOf(
        TvProfileStat(value = "48", label = "Requests"),
        TvProfileStat(value = "1.5k", label = "Watched"),
        TvProfileStat(value = "12", label = "Approved"),
    ),
    actions = SampleActions,
)

/** An allowance with no limit: its words stand alone, with no bar. */
private val UnlimitedProfile = FullProfile.copy(
    meters = listOf(
        TvProfileMeter(label = "Movie requests", value = "Unlimited"),
        TvProfileMeter(label = "Series requests", value = "1 of 4 left this week", fraction = 0.75f),
    ),
)

/** The longest words each field is expected to take, for the frames at a large font. */
private val WorstCaseProfile = TvProfile(
    name = "A Sample User With A Name Long Enough To Wrap Onto A Second Line",
    avatarUrl = null,
    lines = listOf(
        "Administrator · Signed in with a media account on a very long server name",
        "a.sample.user.with.a.very.long.address@a-long-example-domain.example.com",
        "Joined on the twelfth of March in the year two thousand and twenty four",
    ),
    meters = listOf(
        TvProfileMeter("Movie requests this week", "3 of 10 requests left this week, resetting on Monday", 0.7f),
        TvProfileMeter("Series requests this week", "1 of 4 requests left this week, resetting on Monday", 0.75f),
    ),
    stats = FullProfile.stats,
    actions = SampleActions,
)

private fun ready(profile: TvProfile, rows: List<TvHubRow<TvHubItem>> = SampleRows) =
    TvProfilePageState.Ready(profile, rows, noRowsMessage = "Nothing to show here yet.")

@Composable
private fun ProfileSample(state: TvProfilePageState) {
    OverlayPageHost { closer ->
        TvProfilePage(
            state = state,
            closer = closer,
            onItemClick = { _, _, _ -> },
            extras = { null },
            onNeedExtras = {},
        )
    }
}

/** A signed-in user's page at rest: the avatar, name and quiet lines, two meters with bars, a strip of stats and a button, over two rows. */
@Composable
fun TvProfilePageSample() {
    ProfileSample(ready(FullProfile))
}

/** A user with no buttons: the header has no focus stop and the first row takes the first focus. */
@Composable
fun TvProfilePageNoActionsSample() {
    ProfileSample(ready(FullProfile.copy(actions = emptyList())))
}

/** A user with no rows: the message stands where they would, and the button is the only focus stop. */
@Composable
fun TvProfilePageNoRowsSample() {
    ProfileSample(ready(FullProfile, rows = emptyList()))
}

/** An allowance with no limit beside one with: the first has only its words, and holds the place of the bar so both are as tall. */
@Composable
fun TvProfilePageUnlimitedSample() {
    ProfileSample(ready(UnlimitedProfile))
}

/** The name, lines and meter values at their longest, every part present, for a frame at a large font. */
@Composable
fun TvProfilePageWorstCaseSample() {
    ProfileSample(ready(WorstCaseProfile))
}

/** A user's page while it loads: the header and two rows as placeholders. */
@Composable
fun TvProfilePageLoadingSample() {
    ProfileSample(TvProfilePageState.Loading())
}

/** A user's page that failed to load, in place of the page, with Try again focused. */
@Composable
fun TvProfilePageFailedSample() {
    var tries by remember { mutableStateOf(0) }
    ProfileSample(TvProfilePageState.Failed(TvFailure(ErrorKind.Network), onRetry = { tries++ }))
}

/** The skeleton a profile page shows while it loads, on its own. */
@Composable
fun TvProfileSkeletonSample() {
    CompositionLocalProvider(LocalTvHostedAsOverlay provides true) { TvProfileSkeleton() }
}

/**
 * The real profile page over a button: OK on the button opens it, and Back closes it and returns focus to the button, through the
 * closer's `restoreTo`.
 */
@Composable
fun TvProfilePageDemo() {
    var open by remember { mutableStateOf(false) }
    val opener = remember { FocusRequester() }
    val closer = rememberTvOverlayCloser(restoreTo = opener) { open = false }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvButton(label = "Open profile", onClick = { open = true }, modifier = Modifier.focusRequester(opener))
    }
    if (open) {
        CompositionLocalProvider(LocalTvHostedAsOverlay provides true) {
            TvProfilePage(
                state = ready(FullProfile),
                closer = closer,
                onItemClick = { _, _, _ -> },
                extras = { null },
                onNeedExtras = {},
            )
        }
    }
}
