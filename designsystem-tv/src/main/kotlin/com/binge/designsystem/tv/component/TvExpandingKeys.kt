package com.binge.designsystem.tv.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.binge.designsystem.tv.focus.tvEndDirectionKey
import com.binge.designsystem.tv.focus.tvStartDirectionKey

/**
 * The keys toward the end and start edges step a focused expanding row along its titles: [onStep] gets +1 or -1. The end key (→
 * under LTR, ← under RTL) is always taken, so at a short row's end it stops there instead of moving focus off the row; the start
 * key at the first title is handed on.
 */
@Composable
internal fun Modifier.tvExpandingStepKeys(
    enabled: Boolean,
    canStepRight: Boolean,
    canStepLeft: Boolean,
    onStep: (Int) -> Unit,
): Modifier {
    val endKey = tvEndDirectionKey()
    val startKey = tvStartDirectionKey()
    return onPreviewKeyEvent { event ->
        if (!enabled || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        when {
            event.key == endKey -> {
                if (canStepRight) onStep(1)
                true
            }
            event.key == startKey && canStepLeft -> {
                onStep(-1)
                true
            }
            else -> false
        }
    }
}
