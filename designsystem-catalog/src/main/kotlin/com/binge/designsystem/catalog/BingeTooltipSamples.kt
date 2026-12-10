@file:CatalogGroup("Feedback")

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.R
import com.binge.designsystem.component.BingeTooltip
import com.binge.designsystem.preview.ScreenshotTheme

/** An icon-only Share button wrapped in a [BingeTooltip], shown at rest. Long press or hover it to see the label. */
@Composable
fun BingeTooltipSample() {
    ScreenshotTheme {
        Box(Modifier.padding(dimensionResource(R.dimen.padding_m))) {
            BingeTooltip(text = "Share") {
                IconButton(onClick = {}) { Icon(Icons.Filled.Share, contentDescription = "Share") }
            }
        }
    }
}

/** The Share button live: long press or hover it to open the tooltip, which no frame can show. */
@Composable
fun BingeTooltipDemo() {
    BingeTooltipSample()
}
