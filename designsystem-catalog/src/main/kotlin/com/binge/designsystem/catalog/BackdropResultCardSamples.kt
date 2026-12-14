@file:SelfDescribing

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.R
import com.binge.designsystem.component.BackdropResultCard
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultKind
import com.binge.designsystem.component.StatusChip
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.preview.WithPreviewImage
import com.binge.designsystem.theme.BingeSentiment

private const val IMAGE_WIDTH_PX = 640
private const val IMAGE_HEIGHT_PX = 360

private val result =
    MediaResult(
        key = "m1",
        kind = MediaResultKind.Poster,
        imageUrl = null,
        backdropUrl = "sample://backdrop",
        name = "The Lighthouse II: Low Tide",
        rating = 7.8f,
        meta = "2021",
        blurb =
            "The friends return to the coast to find the lighthouse lit again. " +
                "Nobody admits to having lit it, and the tide tables no longer agree with the sea.",
    )

@Composable
private fun Sample(
    result: MediaResult,
    status: Boolean,
    withImages: Boolean = true,
) {
    ScreenshotTheme {
        val card = @Composable {
            Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.screen_content_inset))) {
                BackdropResultCard(
                    result = result,
                    onClick = {},
                    trailing = if (status) ({ StatusChip(label = "Available", sentiment = BingeSentiment.Positive) }) else null,
                )
            }
        }
        if (withImages) WithPreviewImage(IMAGE_WIDTH_PX, IMAGE_HEIGHT_PX, content = card) else card()
    }
}

/** A title as a card: the backdrop on top, then the name, the status, the rating and the year in one wrapping line, and the synopsis in four lines. */
@Composable
fun BackdropResultCardSample() = Sample(result, status = true)

/** The card with no status: the rating starts the line, drawn without its plate. */
@Composable
fun BackdropResultCardNoStatusSample() = Sample(result, status = false)

/** The card with neither a backdrop nor a poster: the image placeholder stands where the picture goes. */
@Composable
fun BackdropResultCardNoImageSample() =
    Sample(MediaResult("m2", MediaResultKind.Poster, null, "Untitled", blurb = "No picture."), status = true, withImages = false)
