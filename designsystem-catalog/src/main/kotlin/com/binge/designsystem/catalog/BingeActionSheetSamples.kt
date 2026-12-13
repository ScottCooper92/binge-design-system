@file:CatalogGroup("Sheets")
@file:SelfDescribing

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.R
import com.binge.designsystem.component.BingeActionSheet
import com.binge.designsystem.component.BingeActionSheetContent
import com.binge.designsystem.component.BingeBarIconAction
import com.binge.designsystem.component.OverflowItem
import com.binge.designsystem.preview.ScreenshotTheme

private fun sampleItems(onClick: (String) -> Unit = {}) =
    listOf(
        OverflowItem("Trailer", Icons.Filled.PlayArrow, onClick = { onClick("Trailer") }, external = true),
        OverflowItem("Share", Icons.Filled.Share, onClick = { onClick("Share") }),
        OverflowItem("Block", Icons.Filled.Block, onClick = { onClick("Block") }, destructive = true),
        OverflowItem("Open in browser", Icons.Filled.OpenInBrowser, onClick = { onClick("Open in browser") }, external = true),
        OverflowItem("Edit", Icons.Filled.Edit, onClick = { onClick("Edit") }, enabled = false),
    )

/**
 * The rows of a [BingeActionSheet] on the sheet's surface: two plain rows, two that leave the app (Trailer and Open in browser, ending in the
 * open-in-new glyph), Edit disabled so it is dimmed, and Block, which is destructive, so it is red and last although it was given third.
 * A real sheet is a window a frame cannot capture, so this draws its content.
 */
@Composable
fun BingeActionSheetSample() {
    ScreenshotTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            BingeActionSheetContent(items = sampleItems(), onDismissRequest = {
            }, modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_m)))
        }
    }
}

/** A [BingeActionSheet] opened for real from a more button: tap a row and the sheet closes. */
@Composable
fun BingeActionSheetDemo() {
    ScreenshotTheme {
        var open by remember { mutableStateOf(false) }
        Box(modifier = Modifier.padding(dimensionResource(R.dimen.padding_m))) {
            BingeBarIconAction(Icons.Filled.MoreVert, "More", onClick = { open = true })
        }
        if (open) BingeActionSheet(onDismissRequest = { open = false }, items = sampleItems())
    }
}
