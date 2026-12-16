package com.binge.designsystem.tv.template

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import coil3.request.ImageResult
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.coroutines.EmptyCoroutineContext

/**
 * The open card's picture: a backdrop at once, the poster only once the extras have answered, and the plain plate while they load. No
 * request for the poster means none was drawn, so the tests read the image requests the slot makes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingSlotPictureTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val requested = mutableListOf<String>()

    private var item by mutableStateOf<TvHubItem?>(null)
    private var extras by mutableStateOf<TvTitleExtras?>(null)

    @Before
    fun recordRequests() {
        SingletonImageLoader.setUnsafe { context ->
            val builder = ImageLoader.Builder(context)
            builder.components { add(RecordingInterceptor()) }
            builder.interceptorCoroutineContext(EmptyCoroutineContext)
            builder.fetcherCoroutineContext(EmptyCoroutineContext)
            builder.decoderCoroutineContext(EmptyCoroutineContext)
            builder.build()
        }
    }

    private inner class RecordingInterceptor : Interceptor {
        override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
            (chain.request.data as? String)?.let { requested += it }
            return ErrorResult(image = null, request = chain.request, throwable = UnsupportedOperationException())
        }
    }

    @After
    fun resetLoader() = SingletonImageLoader.reset()

    private fun setSlot(shown: TvHubItem, loaded: TvTitleExtras?) {
        item = shown
        extras = loaded
        rule.setContent {
            BingeTvTheme {
                TvExpandingSlot(
                    item = item,
                    extras = { if (it == item?.key) extras else null },
                    isFocused = true,
                    width = 400.dp,
                    height = 225.dp,
                )
            }
        }
        rule.waitForIdle()
    }

    private fun title(backdrop: String? = null) =
        TvHubItem(key = "movie_1", title = "Heat", posterUrl = POSTER, rating = 8f, backdropUrl = backdrop)

    private val answered = TvTitleExtras(logoUrl = null, certification = null)

    @Test
    fun `loading with no backdrop asks for no poster`() {
        setSlot(title(), loaded = null)

        assertTrue(requested.toString(), POSTER !in requested)
    }

    @Test
    fun `answered with no backdrop draws the poster`() {
        setSlot(title(), loaded = answered)

        assertTrue(requested.toString(), POSTER in requested)
    }

    @Test
    fun `a backdrop is drawn at once while the extras load`() {
        setSlot(title(backdrop = BACKDROP), loaded = null)

        assertEquals(listOf(BACKDROP), requested.distinct())
    }

    @Test
    fun `the same title gaining a backdrop while loading never shows the poster`() {
        setSlot(title(), loaded = null)

        item = title(backdrop = BACKDROP)
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(CROSSFADE_FRAMES)
        rule.waitForIdle()

        assertTrue(requested.toString(), POSTER !in requested)
        assertTrue(requested.toString(), BACKDROP in requested)
    }

    @Test
    fun `the backdrop and the extras landing together never show the poster`() {
        setSlot(title(), loaded = null)

        item = title(backdrop = BACKDROP)
        extras = answered
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(CROSSFADE_FRAMES)
        rule.waitForIdle()

        assertTrue(requested.toString(), POSTER !in requested)
    }

    private companion object {
        const val POSTER = "https://image.example/poster.jpg"
        const val BACKDROP = "https://image.example/backdrop.jpg"
        const val CROSSFADE_FRAMES = 400L
    }
}
