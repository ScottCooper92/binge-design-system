package com.binge.designsystem.tv.template

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowOverflow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.component.ExternalScore
import com.binge.designsystem.component.ExternalScoreKind
import com.binge.designsystem.component.MediaCardStatus
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.BingeTheme
import com.binge.designsystem.theme.accent
import com.binge.designsystem.theme.fill
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val IMDB_BADGE_TEXT = "IMDb"

/** The hero's tagline: one line under the title, clipped with an ellipsis. */
@Composable
internal fun TvExpandingHeroTagline(tagline: String) {
    Text(
        text = tagline,
        style = MaterialTheme.typography.titleMedium,
        color = BingeTheme.colors.onScrim,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * The hero's status and review scores on one line: the status first, then each score. The line never wraps: what does not fit is dropped
 * whole from the end, so the hero does not grow a line at a large font. Each part reads as its own description.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TvExpandingHeroFacts(
    status: MediaCardStatus?,
    scores: List<ExternalScore>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_meta_gap) * 2),
        itemVerticalAlignment = Alignment.CenterVertically,
        maxLines = 1,
        overflow = FlowRowOverflow.Clip,
    ) {
        status?.let { TvHeroStatus(it) }
        scores.forEach { TvHeroScore(it) }
    }
}

@Composable
private fun TvHeroStatus(status: MediaCardStatus) {
    val fill = status.sentiment.fill()
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = status.label },
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_meta_gap)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.size(dimensionResource(TvR.dimen.tv_status_dot_size)).background(fill, CircleShape))
        Text(
            text = status.label,
            style = MaterialTheme.typography.titleMedium,
            color = status.sentiment.accent(),
            maxLines = 1,
        )
    }
}

/** One review score: its glyph (an IMDb badge for that source) and value, read as the score's own description. */
@Composable
internal fun TvHeroScore(score: ExternalScore) {
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = score.contentDescription },
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_meta_gap)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val drawable = when (score.kind) {
            ExternalScoreKind.CriticsFresh -> DesR.drawable.ic_score_tomato
            ExternalScoreKind.CriticsRotten -> DesR.drawable.ic_score_splat
            ExternalScoreKind.Audience -> DesR.drawable.ic_score_popcorn
            ExternalScoreKind.Imdb -> null
        }
        if (drawable != null) {
            Image(
                painter = painterResource(drawable),
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(TvR.dimen.tv_hero_score_icon_size)),
            )
        } else {
            Text(
                text = IMDB_BADGE_TEXT,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = BingeTheme.colors.onScrim,
                maxLines = 1,
                modifier = Modifier
                    .border(
                        dimensionResource(DesR.dimen.external_score_badge_border),
                        BingeTheme.colors.onScrim,
                        BingeShapes.ElementExtraSmall,
                    ).padding(
                        horizontal = dimensionResource(DesR.dimen.external_score_badge_padding_h),
                        vertical = dimensionResource(DesR.dimen.external_score_badge_padding_v),
                    ),
            )
        }
        Text(text = score.value, style = MaterialTheme.typography.titleMedium, color = BingeTheme.colors.onScrim, maxLines = 1)
    }
}
