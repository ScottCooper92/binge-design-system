package com.binge.designsystem.catalog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.binge.designsystem.component.HubCard
import com.binge.designsystem.component.ServerCard
import com.binge.designsystem.component.ServerCardChip
import com.binge.designsystem.component.ServerCardStat
import com.binge.designsystem.component.ServerCardUpdate
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.theme.BingeSentiment

private val health = ServerCardChip("Connected", BingeSentiment.Positive)

@Composable
private fun logo(): Painter = rememberVectorPainter(Icons.Filled.Tv)

private val threeStats =
    listOf(
        ServerCardStat(Icons.Filled.Movie, "128", "Movies"),
        ServerCardStat(Icons.Filled.Tv, "42", "TV"),
        ServerCardStat(Icons.Filled.HourglassEmpty, "7", "Pending"),
    )

/** A server card with every pill: the flags and the health pill in the header's top row, and four totals. */
@Frame("AllChips", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont, FrameMatrix.FontScale])
@Composable
fun ServerCardAllChipsSample() {
    ScreenshotTheme {
        ServerCard(
            title = "Home server",
            logo = logo(),
            subtitle = "Jellyseerr 2.5.2",
            address = "https://requests.example.com",
            chips = listOf(ServerCardChip("Demo", BingeSentiment.Caution), ServerCardChip("Update available", BingeSentiment.Caution)),
            statusChip = health,
            stats = threeStats + ServerCardStat(Icons.Filled.People, "9", "Users"),
        )
    }
}

/** A server card whose "Update available" pill is a button beside a plain "Demo" pill: both are the same size, and the button has the touch target around it. */
@Frame("TappableChip", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont, FrameMatrix.FontScale])
@Composable
fun ServerCardTappableChipSample() {
    ScreenshotTheme {
        ServerCard(
            title = "Home server",
            logo = logo(),
            subtitle = "Jellyseerr 2.5.2",
            address = "https://requests.example.com",
            chips = listOf(
                ServerCardChip("Demo", BingeSentiment.Caution),
                ServerCardChip("Update available", BingeSentiment.Caution, onClick = {}, contentDescription = "Release notes"),
            ),
            statusChip = health,
            stats = threeStats,
        )
    }
}

/**
 * A server with an update and requests waiting: the full-width update row under the header, and the pending total in the
 * caution accent while the other totals stay plain.
 */
@Frame("Update", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont, FrameMatrix.FontScale])
@Composable
fun ServerCardUpdateSample() {
    ScreenshotTheme {
        ServerCard(
            title = "Home server",
            logo = logo(),
            subtitle = "Jellyseerr 2.5.2",
            address = "https://requests.example.com",
            chips = listOf(ServerCardChip("Demo", BingeSentiment.Caution)),
            statusChip = health,
            update = ServerCardUpdate(label = "Update available: 2.6.0", actionLabel = "Release notes", onClick = {}),
            stats =
                listOf(
                    ServerCardStat(Icons.Filled.Movie, "128", "Movies"),
                    ServerCardStat(Icons.Filled.Tv, "42", "TV"),
                    ServerCardStat(Icons.Filled.People, "9", "Users"),
                    ServerCardStat(Icons.Filled.HourglassEmpty, "7", "Pending", BingeSentiment.Caution),
                ),
        )
    }
}

/**
 * The update row whose action leaves the app: a small open-in-new mark after "Release notes", announced with the row ("Opens outside the
 * app"). The words are the sample's own, since the caller owns them.
 */
@Frame("UpdateExternal", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont])
@Composable
fun ServerCardUpdateExternalSample() {
    ScreenshotTheme {
        ServerCard(
            title = "Home server",
            logo = logo(),
            subtitle = "Jellyseerr 2.5.2",
            address = "https://requests.example.com",
            chips = listOf(ServerCardChip("Demo", BingeSentiment.Caution)),
            statusChip = health,
            update =
                ServerCardUpdate(
                    label = "Update available: 2.6.0",
                    actionLabel = "Release notes",
                    onClick = {},
                    actionTrailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
                    actionTrailingContentDescription = "Opens outside the app",
                ),
            stats = threeStats,
        )
    }
}

/** A server card with no pill beside the logo and three totals: the health pill alone. */
@Frame("Plain", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont])
@Composable
fun ServerCardPlainSample() {
    ScreenshotTheme {
        ServerCard(
            title = "Home server",
            logo = logo(),
            subtitle = "Jellyseerr 2.5.2",
            address = "https://requests.example.com",
            statusChip = health,
            stats = threeStats,
        )
    }
}

/** A name and an address too long for the card: each holds to one line and ends in an ellipsis. */
@Frame("Long", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont, FrameMatrix.FontScale])
@Composable
fun ServerCardLongSample() {
    ScreenshotTheme {
        ServerCard(
            title = "The family media server in the downstairs cupboard",
            logo = logo(),
            subtitle = "Jellyseerr 2.5.2",
            address = "https://requests.a-very-long-hostname.home.example.com:5055/",
            statusChip = health,
            stats = threeStats,
        )
    }
}

/** Totals still loading: a null value shows the placeholder, and the labels hold their place. */
@Frame("LoadingStats")
@Composable
fun ServerCardLoadingStatsSample() {
    ScreenshotTheme {
        ServerCard(
            title = "Home server",
            logo = logo(),
            subtitle = "Jellyseerr 2.5.2",
            address = "https://requests.example.com",
            statusChip = health,
            stats = threeStats.map { it.copy(value = null) },
        )
    }
}

/** A card with no subtitle, address, pill or totals: just the logo and the name. */
@Frame("Bare")
@Composable
fun ServerCardBareSample() {
    ScreenshotTheme { ServerCard(title = "Home server", logo = logo()) }
}

/** A hub card holding plain content: the surface, the side inset and the section spacing, with the caller's own slot. */
@Frame("Hub")
@Composable
fun HubCardSample() {
    ScreenshotTheme {
        HubCard {
            Text("Recently added", style = MaterialTheme.typography.titleMedium)
            Text("Whatever the app wants to show goes in this slot.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Three pills beside the logo: they flow onto a second line, end-aligned, with the logo held at the top and no label broken. */
@Frame("ManyChips", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont])
@Composable
fun ServerCardManyChipsSample() {
    ScreenshotTheme {
        ServerCard(
            title = "Home server",
            logo = logo(),
            subtitle = "Jellyfin 10.11.0",
            address = "http://192.168.1.20:8096",
            chips =
                listOf(
                    ServerCardChip("Not encrypted", BingeSentiment.Caution),
                    ServerCardChip("Update available", BingeSentiment.Caution),
                    ServerCardChip("Restart pending", BingeSentiment.Info),
                ),
            statusChip = health,
            stats = threeStats,
        )
    }
}
