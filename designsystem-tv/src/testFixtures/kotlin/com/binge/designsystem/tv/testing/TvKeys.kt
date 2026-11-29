package com.binge.designsystem.tv.testing

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey

/** Presses [key] on the node that has focus, as a remote does, then waits for the UI to settle. */
fun ComposeTestRule.pressFocused(key: Key) {
    onNode(isFocused()).performKeyInput { pressKey(key) }
    waitForIdle()
}

/** Presses [key] on the root, for a test whose focus is not yet on a node, then waits for the UI to settle. */
fun ComposeTestRule.pressOnRoot(key: Key) {
    onRoot().performKeyInput { pressKey(key) }
    waitForIdle()
}
