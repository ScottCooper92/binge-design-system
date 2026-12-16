package com.binge.designsystem.tv.component

import android.app.Application
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.binge.designsystem.R as DesR

/** [TvPhoneCode] centres its code across the width it is given and keeps a `padding_m` gap under the body. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvPhoneCodeLayoutTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    private var gap by mutableStateOf(0.dp)

    private fun setPane(paneWidth: Dp) {
        rule.setContent {
            BingeTvTheme {
                gap = dimensionResource(DesR.dimen.padding_m)
                TvPhoneCode(
                    title = TITLE,
                    body = BODY,
                    payload = "https://example.com/4F7Q",
                    qrDescription = QR,
                    modifier = Modifier.testTag(ROOT).width(paneWidth),
                    qrSize = QR_SIZE,
                )
            }
        }
    }

    @Test
    fun `in a pane wider than qrSize the code is centred on the component`() {
        setPane(paneWidth = 600.dp)
        val root = rule.onNodeWithTag(ROOT).getUnclippedBoundsInRoot()
        val qr = rule.onNodeWithContentDescription(QR).getUnclippedBoundsInRoot()
        assertEquals(QR_SIZE.value, qr.width.value, 0.5f)
        assertEquals(root.left.value + root.width.value / 2, qr.left.value + qr.width.value / 2, 0.5f)
    }

    @Test
    fun `in a pane narrower than qrSize the code fills the width and stays square`() {
        setPane(paneWidth = 150.dp)
        val root = rule.onNodeWithTag(ROOT).getUnclippedBoundsInRoot()
        val qr = rule.onNodeWithContentDescription(QR).getUnclippedBoundsInRoot()
        assertEquals(root.left.value, qr.left.value, 0.5f)
        assertEquals(150f, qr.width.value, 0.5f)
        assertEquals(qr.width.value, qr.height.value, 0.5f)
    }

    @Test
    fun `the gap under the body is padding_m`() {
        setPane(paneWidth = 600.dp)
        val body = rule.onNodeWithText(BODY).getUnclippedBoundsInRoot()
        val qr = rule.onNodeWithContentDescription(QR).getUnclippedBoundsInRoot()
        assertEquals(gap.value, qr.top.value - body.bottom.value, 0.5f)
    }

    @Test
    fun `the title and body stay at the start`() {
        setPane(paneWidth = 600.dp)
        val root = rule.onNodeWithTag(ROOT).getUnclippedBoundsInRoot()
        val title = rule.onNodeWithText(TITLE).getUnclippedBoundsInRoot()
        val body = rule.onNodeWithText(BODY).getUnclippedBoundsInRoot()
        assertEquals(root.left.value, title.left.value, 0.5f)
        assertEquals(root.left.value, body.left.value, 0.5f)
    }

    private companion object {
        const val ROOT = "root"
        const val TITLE = "Send a report"
        const val BODY = "Scan it."
        const val QR = "QR code"
        val QR_SIZE = 200.dp
    }
}
