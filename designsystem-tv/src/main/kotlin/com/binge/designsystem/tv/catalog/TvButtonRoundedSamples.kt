package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.tv.component.TvButtonShape
import com.binge.designsystem.tv.component.TvButtonSurface
import com.binge.designsystem.tv.theme.TvButtonStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/** The button with the small TV corner instead of the pill: primary resting and focused, secondary, and disabled. */
@Composable
fun TvButtonRoundedSample() {
    Row(
        modifier = Modifier.padding(dimensionResource(TvR.dimen.tv_overscan_horizontal)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_l)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TvButtonSurface("Sign in", TvButtonStyle.Primary, enabled = true, isFocused = false, shape = TvButtonShape.Rounded)
        TvButtonSurface("Sign in", TvButtonStyle.Primary, enabled = true, isFocused = true, shape = TvButtonShape.Rounded)
        TvButtonSurface("Forgot password?", TvButtonStyle.Secondary, enabled = true, isFocused = false, shape = TvButtonShape.Rounded)
        TvButtonSurface("Continue", TvButtonStyle.Primary, enabled = false, isFocused = false, shape = TvButtonShape.Rounded)
    }
}
