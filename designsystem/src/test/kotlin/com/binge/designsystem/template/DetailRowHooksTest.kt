package com.binge.designsystem.template

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.component.DetailPerson
import com.binge.designsystem.component.DetailPoster
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultKind
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The rail, credits and collection hooks the detail templates report: what is on screen, under the key the app gave it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w412dp-h2400dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DetailRowHooksTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    @Test
    fun `a rail on screen is reported under its key, and an unkeyed one under its position`() {
        val seen = mutableSetOf<String>()
        val detail = MediaDetail(
            title = "A film",
            peopleRails = listOf(
                PeopleRail("Cast", listOf(PersonItem("a", DetailPerson("Ada", "Lead", null))), key = "cast"),
                PeopleRail("Crew", listOf(PersonItem("b", DetailPerson("Bo", "Director", null)))),
            ),
            posterRails = listOf(PosterRail("Similar", listOf(PosterItem("s", DetailPoster(null, "Sim", 7f))), key = "similar")),
        )
        rule.setContent {
            TestTheme {
                MovieDetailScreen(
                    state = DetailState.Content(detail),
                    callbacks = MediaDetailCallbacks(onBack = {}, onRowVisible = { seen += it }),
                )
            }
        }
        rule.waitForIdle()
        assertEquals(setOf("cast", "people-1", "similar"), seen)
    }

    @Test
    fun `the credits are reported while they are on screen, and the slot before them is drawn`() {
        var visible = 0
        val credits = CreditsState.Ready(
            listOf(
                CreditSection(
                    "acting",
                    "Acting",
                    List(3) {
                        GridItem(key = "k$it", posterUrl = null, title = "Title $it", rating = 7f, subtitle = "Role")
                    },
                ),
            ),
        )
        rule.setContent {
            TestTheme {
                PersonDetailScreen(
                    state = PersonDetailState.Content(
                        PersonDetail(name = "Maya", eyebrow = "Acting", facts = emptyList(), biography = null, credits = credits),
                    ),
                    callbacks = PersonDetailCallbacks(onBack = {}, onRetry = {}, onOpenCredit = {}, onCreditsVisible = { visible++ }),
                    beforeCredits = { androidx.compose.material3.Text("Gallery strip") },
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Gallery strip").assertIsDisplayed()
        assertTrue("the credits were not reported", visible > 0)
    }

    @Test
    fun `a collection reports the deepest part reached once it leaves the screen`() {
        var ended: Int? = -1
        var showing by mutableStateOf(true)
        val parts =
            List(
                3,
            ) { MediaResult(key = "p$it", kind = MediaResultKind.Poster, imageUrl = null, name = "Part $it", rating = 7f, meta = "20$it") }
        rule.setContent {
            TestTheme {
                if (showing) {
                    CollectionDetailScreen(
                        state = CollectionDetailState.Content(
                            CollectionDetail(
                                title = "Saga",
                                metaText = "3 movies",
                                overview = null,
                                parts = parts,
                                emptyTitle = "None",
                                emptyMessage = "None.",
                            ),
                        ),
                        callbacks = CollectionDetailCallbacks(onBack = {}, onRetry = {}, onOpenPart = {}, onVisitEnded = { ended = it }),
                    )
                }
            }
        }
        rule.waitForIdle()
        showing = false
        rule.waitForIdle()
        assertEquals(parts.lastIndex, ended)
    }

    @Test
    fun `a new collection instance while the page stays shown does not end the visit`() {
        var ended: Int? = -1
        var title by mutableStateOf("Saga")
        rule.setContent {
            TestTheme {
                CollectionDetailScreen(
                    state = CollectionDetailState.Content(
                        CollectionDetail(
                            title = title,
                            metaText = "1 movie",
                            overview = null,
                            parts = listOf(
                                MediaResult(
                                    key = "p0",
                                    kind = MediaResultKind.Poster,
                                    imageUrl = null,
                                    name = "Part 0",
                                    rating = 7f,
                                    meta = "200",
                                ),
                            ),
                            emptyTitle = "None",
                            emptyMessage = "None.",
                        ),
                    ),
                    callbacks = CollectionDetailCallbacks(onBack = {}, onRetry = {}, onOpenPart = {}, onVisitEnded = { ended = it }),
                )
            }
        }
        rule.waitForIdle()
        title = "Saga, extended"
        rule.waitForIdle()
        assertEquals(-1, ended)
    }
}
