@file:CatalogGroup("Chips")

package com.binge.designsystem.catalog

import androidx.compose.runtime.Composable
import com.binge.designsystem.component.FilterChipRowSkeleton
import com.binge.designsystem.preview.ScreenshotTheme

/**
 * Public sample for [FilterChipRowSkeleton] — see the convention on
 * [MediaCardRatedSample].
 */
@Frame("Skeleton")
@Composable
fun FilterChipRowSkeletonSample() {
    ScreenshotTheme {
        FilterChipRowSkeleton()
    }
}
