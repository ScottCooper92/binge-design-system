package com.binge.designsystem.tv.focus

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.Dp

/**
 * A node that holds focus while something that had it is replaced: always composed, with no size and nothing drawn, so its
 * [requester] has a node whenever a request is made, and focusable only while [active] says so. A hand-off turns the flag on, asks
 * for the hold, swaps what held focus, then gives focus on to the new target and turns the flag off.
 *
 * [active] is read when focus is asked for, not when the hold composes, so a hand-off can turn it on and ask for focus in the
 * same press, before any recomposition has run.
 *
 * [onFocusChanged] hears when the hold gains or loses focus, and [onKey] sees each key before anything else does and answers
 * whether it took it, for a hold that must give focus on at the first press.
 */
@Composable
internal fun TvFocusHold(
    requester: FocusRequester,
    active: () -> Boolean,
    modifier: Modifier = Modifier,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onKey: ((KeyEvent) -> Boolean)? = null,
) {
    Box(
        modifier
            .size(Dp.Hairline)
            .focusProperties { canFocus = active() }
            .focusRequester(requester)
            .then(if (onFocusChanged != null) Modifier.onFocusChanged { onFocusChanged(it.isFocused) } else Modifier)
            .then(if (onKey != null) Modifier.onPreviewKeyEvent(onKey) else Modifier)
            .focusable(),
    )
}
