package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.theme.BingeTvCorners
import com.binge.designsystem.tv.theme.TvButtonColors
import com.binge.designsystem.tv.theme.TvButtonStyle
import com.binge.designsystem.tv.theme.tvButtonColors
import com.binge.designsystem.tv.R as TvR

/**
 * The full-size 10-foot button: a pill coloured by [tvButtonColors], focus filling it with the accent. Reach for
 * [TvCompactButton] first: retries, dialog answers and action rows all use it, and this pill is kept for poster-adjacent
 * uses where the taller target belongs. The text styles ([TvButtonStyle.Text], [TvButtonStyle.TextDestructive]) are
 * a bare label with no edge, since a dialog's panel is the shape. The red styles keep their hue: [TvButtonStyle.DestructiveOutline] fills red on focus, and [TvButtonStyle.Destructive]
 * is already solid red, so focus adds only a light border.
 *
 * Danger is a [style], not a `destructive` flag as on the phone's buttons: a TV control's role fixes its resting
 * fill, its border and its focus fill together, and the roles share one colour model with [TvIconButton].
 *
 * A disabled button stays focusable but inert — a D-pad control that refuses focus reads as broken, not
 * "not ready". Except for the text styles, it is drawn as an outline, not filled: a `colors.surface` fill composites to nothing
 * on a panel, whereas a transparent container with a dimmed border keeps its shape on any background.
 *
 * [loading] draws a spinner over the content and swallows OK, as the phone's buttons do, so an in-flight action cannot
 * be sent twice. It is independent of [enabled]: the button keeps its colours, its size and focus, so the remote does
 * not lose its place, and [label] stays its accessible name.
 *
 * [leadingContent] is a composable slot before the label, for what an icon can't be (an account's picture). The caller sizes it,
 * keeping it inside the pill's height ([TvR.dimen.tv_button_icon] is the icon's size), and `LocalContentColor` is the button's
 * content colour, so a glyph drawn with it inverts on focus as [leadingIcon] does. When both are given the content is drawn and
 * the icon is not. A slot that is only decoration adds nothing for a screen reader: [label] stays the button's name.
 *
 * [shape] is the button's outline: the pill by default, or [TvButtonShape.Rounded] for a button that sits in a card or a
 * dialog beside other squarer surfaces. It shapes the clip, the border and the focus fill alike.
 *
 * [initiallyFocused] seeds the focus flag so a screenshot can show the focused state (a baseline runs no
 * coroutines, so no real focus event lands); production leaves it false. Reach for [TvButtonSurface] when
 * the caller owns the flag outright.
 *
 * @need add a full-size button to a TV screen
 * @group tv
 * @replaces a hand-built focusable pill button
 */
@Composable
fun TvButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: TvButtonStyle = TvButtonStyle.Secondary,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    initiallyFocused: Boolean = false,
    shape: TvButtonShape = TvButtonShape.Pill,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(initiallyFocused) }
    TvButtonSurface(
        label = label,
        style = style,
        enabled = enabled,
        isFocused = focused,
        leadingIcon = leadingIcon,
        loading = loading,
        shape = shape,
        leadingContent = leadingContent,
        modifier = modifier
            .tvClickable(
                enabled = enabled,
                role = Role.Button,
                onFocusChanged = { focused = it },
                onClick = { if (!loading) onClick() },
            ),
    )
}

/**
 * The stateless surface behind [TvButton] — focus is a parameter, not owned here, so a preview or
 * screenshot can render the focused frame without a real focus request landing by capture time.
 *
 * An optional [leadingIcon] sits before the label at the button's content colour, so it inverts with the
 * label when focus fills the pill. [leadingContent] takes its place when a caller needs more than an icon; see [TvButton].
 *
 * [loading] hides the icon and label, keeping their room, and centres a spinner in their place, so the pill does not
 * change width. The hidden label still names the control to a screen reader, and the surface says it is busy.
 *
 * @need draw a TV button face with custom or fixed focus state
 * @group tv
 * @replaces a hand-built pill with focus colours
 */
@Composable
fun TvButtonSurface(
    label: String,
    style: TvButtonStyle,
    enabled: Boolean,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    loading: Boolean = false,
    shape: TvButtonShape = TvButtonShape.Pill,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    TvButtonSurface(
        label = label,
        palette = tvButtonColors(style = style, enabled = enabled, isFocused = isFocused),
        isFocused = isFocused,
        modifier = modifier,
        leadingIcon = leadingIcon,
        loading = loading,
        shape = shape,
        leadingContent = leadingContent,
    )
}

/**
 * The same pill with a caller-supplied [palette], for a consumer whose button needs its own colours (a tone for one
 * kind of request, a placeholder look) without re-rolling the chrome. [TvButtonSurface] with a `style` is this
 * overload with the palette [tvButtonColors] resolves, so the two draw identically.
 *
 * [palette] is taken as given: it already encodes the enabled and focused state, so a caller resolves it per state.
 * [isFocused] only mirrors the flag the caller owns; it changes nothing drawn here.
 *
 * @need draw a TV button face with custom or fixed focus state
 * @group tv
 * @replaces a hand-built pill with focus colours
 */
@Composable
fun TvButtonSurface(
    label: String,
    palette: TvButtonColors,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    loading: Boolean = false,
    shape: TvButtonShape = TvButtonShape.Pill,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val outline = shape.outline
    TvButtonFrame(
        contentColor = palette.content,
        loading = loading,
        modifier = modifier
            .height(dimensionResource(TvR.dimen.tv_button_height))
            .clip(outline)
            .background(palette.container)
            .border(dimensionResource(TvR.dimen.tv_button_border_width), palette.border, outline)
            .padding(horizontal = dimensionResource(TvR.dimen.tv_button_padding_horizontal))
            .semantics { if (loading) progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
    ) {
        if (leadingContent != null) {
            CompositionLocalProvider(LocalContentColor provides palette.content, content = leadingContent)
        } else {
            leadingIcon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = palette.content,
                    modifier = Modifier.size(dimensionResource(TvR.dimen.tv_button_icon)),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = palette.content,
            textAlign = TextAlign.Center,
            // The pill is a fixed height, so a label too long for it ends in an ellipsis and does not wrap
            // onto a second line the pill would clip.
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The outline of a [TvButton]: its clip, its border and its focus fill. */
enum class TvButtonShape {
    /** Fully round ends, the default. */
    Pill,

    /** The small TV corner, [BingeTvCorners.Small], for a button in a card or a dialog. */
    Rounded,
}

private val TvButtonShape.outline: Shape
    get() =
        when (this) {
            TvButtonShape.Pill -> BingeShapes.Pill
            TvButtonShape.Rounded -> BingeTvCorners.Small
        }
