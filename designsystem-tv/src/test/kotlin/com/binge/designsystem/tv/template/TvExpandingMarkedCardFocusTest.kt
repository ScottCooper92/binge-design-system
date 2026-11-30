package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.component.MediaCardStatus
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.theme.BingeSentiment
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val BAR = "bar"

/** A card that carries a status is entered, stepped, scrolled and re-entered like one that does not, and counts the same visit depth. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingMarkedCardFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val opened = mutableListOf<Int>()
    private val visits = mutableListOf<Int?>()
    private val shown = mutableStateOf(true)

    @Test
    fun `a marked card is entered, stepped, and wraps in a long row as an unmarked one does`() {
        setHub(listOf(row("marked", FIRST, COUNT)))
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionCenter)
        repeat(COUNT) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST, FIRST), opened)
    }

    @Test
    fun `a marked row remembers its card across a visit to the row below and reports the same depth`() {
        setHub(listOf(row("marked", FIRST, COUNT), row("below", FIRST + COUNT, 2)))
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST + 1), opened)

        shown.value = false
        composeTestRule.waitForIdle()
        assertEquals(listOf<Int?>(1), visits)
    }

    @Test
    fun `a marked card is re-entered after the hub is rebuilt`() {
        setHub(listOf(row("marked", FIRST, COUNT)))
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionRight)
        shown.value = false
        composeTestRule.waitForIdle()
        shown.value = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(BAR).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST + 1), opened)
    }

    private fun enterFromBar() {
        composeTestRule.onNodeWithTag(BAR).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
    }

    private fun setHub(rows: List<TvHubRow<TvHubItem>>) {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Row(Modifier.testTag(BAR).size(BAR_SIZE).focusable()) {}
                    val holder = rememberSaveableStateHolder()
                    if (shown.value) {
                        holder.SaveableStateProvider("hub") {
                            TvExpandingRowsHub(rows = rows, onItemClick = { opened += it }, onVisitEnded = { visits += it })
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun row(
        key: String,
        first: Int,
        count: Int,
    ) = TvHubRow(key = key, title = key, items = List(count) { title(first + it) })

    private companion object {
        val BAR_SIZE = 20.dp
        const val FIRST = 1
        const val COUNT = 9

        fun title(id: Int) =
            TvHubItem(
                key = "movie_$id",
                posterUrl = null,
                title = "Title $id",
                rating = null,
                status = MediaCardStatus("Requested", BingeSentiment.Info),
            )
    }
}
