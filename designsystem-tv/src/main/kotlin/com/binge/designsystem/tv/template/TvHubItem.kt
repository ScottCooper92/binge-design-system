package com.binge.designsystem.tv.template

import com.binge.designsystem.component.MediaCardStatus
import com.binge.designsystem.tv.component.TvImageKind

/**
 * One title in an expanding hub row, as the row draws it: the app supplies every value already worded and formatted.
 *
 * @property key the title's identity, stable across reloads and unique within a row and across rows that share extras (a movie and
 *   a series can share a number, so a key is more than a bare id). Focus position and the extras cache are keyed on it.
 * @property year the fact that follows the genres, "2024", or the episode's code when the card opens one episode.
 * @property progress how far into the title the viewer is, 0 to 1, drawn as a bar on the poster; null draws none.
 * @property posterKind what the poster stands in for in the See all card's fan when its image fails to load, which decides the glyph the
 *   plate draws. A row's own posters have no placeholder: they show the plain fill until their artwork arrives.
 * @property tileLogoUrl a logo for a tile row ([TvHubRow.tiles]): drawn whole on the tile's plate in place of the backdrop and the name. Null
 *   draws the name over [backdropUrl], or over a plain plate when that is missing too. A poster row does not read it.
 * @property status where a request for the title stands (requested, pending, available), drawn as a dot at the poster's top-end corner
 *   and on the open slot, and announced as its label; null draws none.
 * @property role a credit's role on a person's page, "as The Hero" or, for crew, "Director": drawn as its own one-line row under the meta line, in
 *   secondary text, cut with an ellipsis, in place of the synopsis, which a card with a role does not show. The app supplies the words,
 *   prefix included. Null draws the synopsis; a blank role holds the line empty, so a row of credits where some have no role passes ""
 *   for those and keeps one height whichever card is open.
 * @property runtimeMinutes the title's runtime in minutes, drawn after the year on the open card through `formatRuntime`; null draws none.
 * @property failure a line shown in place of the meta line in the error colour, for a card whose action just failed; null shows the meta.
 */
data class TvHubItem(
    val key: String,
    val title: String,
    val posterUrl: String?,
    val rating: Float?,
    val backdropUrl: String? = null,
    val genres: List<String> = emptyList(),
    val year: String? = null,
    val overview: String? = null,
    val progress: Float? = null,
    val failure: String? = null,
    val posterKind: TvImageKind = TvImageKind.Movie,
    val tileLogoUrl: String? = null,
    val status: MediaCardStatus? = null,
    val role: String? = null,
    val runtimeMinutes: Int? = null,
    /** The caller's own item this was drawn from, handed back by the hub's callbacks; the hub never reads it. */
    internal val source: Any? = null,
)

/** What a hub loads about a title once it is open: its logo, certification, synopsis and the facts the hero's meta line shows. */
data class TvTitleExtras(
    val logoUrl: String?,
    val certification: String?,
    val overview: String? = null,
    val year: String? = null,
    val runtimeMinutes: Int? = null,
    val seasons: Int? = null,
)
