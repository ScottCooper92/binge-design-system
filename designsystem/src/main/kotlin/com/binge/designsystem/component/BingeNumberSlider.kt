package com.binge.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import com.binge.designsystem.R
import kotlin.math.roundToInt

/**
 * A whole number from [range] on a one-thumb slider, for a value where a list of a hundred choices is the wrong shape.
 * The value reads large above the track, the bounds sit under its ends, and − and + step it by one, since a hundred
 * steps across a phone's width are too fine to land on by dragging.
 *
 * [openEndLabel] gives the slider one stop past [range]'s last, which means "no limit" or "or more" and is [value]
 * `null`: drag to the end, or + from the top, and the readout says [openEndLabel], with ∞ marking that end of the track.
 * A consumer that stores "no limit" some other way (a 0, say) maps it to and from `null`. [onValueChange] fires on
 * every step. [onValueChangeFinished] fires when a drag or keyboard change finishes, and after each stepper tap, so a
 * caller can show a draft as it moves and save once when it lands. [step] sets the spacing between values and the
 * steppers' increment; the range must divide into whole steps. A stored value outside the range or between steps still
 * reads as stored until the user moves the control; the thumb sits at its nearest available position. The first step from such a
 * value lands on the nearest stop in the direction of travel: from between two stops, the stop on that side; from above the
 * range, down to the range's last stop; from below it, up to the range's first.
 *
 * @need pick a whole number from a range
 * @group inputs
 * @replaces a raw Slider with a value label and step buttons
 */
@Composable
fun BingeNumberSlider(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    range: IntRange,
    format: (Int) -> String,
    description: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    openEndLabel: String? = null,
    onValueChangeFinished: () -> Unit = {},
    step: Int = 1,
) {
    require(step > 0 && (range.last - range.first) % step == 0) { "The range must contain whole positive steps" }
    val finish = onValueChangeFinished
    val open = openEndLabel != null
    // The slider's own scale: the range, and with an open end, one more stop past its last.
    val top = if (open) range.last + step else range.last
    val position = if (value == null && open) top else (value ?: range.first).coerceIn(range)
    val readout = if (position == top && open) openEndLabel.orEmpty() else format(value ?: range.first)
    val pick = { at: Int ->
        val snapped = range.first + ((at - range.first).toFloat() / step).roundToInt() * step
        onValueChange(if (open && at == top) null else snapped.coerceIn(range))
    }
    // The first step from a stored value off the scale lands on the nearest stop in the direction of travel, which for a value
    // beyond an end of the range is that end: the thumb sits there, so a step down from above the range goes to its last stop,
    // not to the one below it.
    val aboveRange = value != null && value > range.last
    val belowRange = value != null && value < range.first
    val next = if (belowRange) range.first else range.first + ((position - range.first) / step + 1) * step
    val previous = if (aboveRange) range.last else range.first + ((position - range.first + step - 1) / step - 1) * step
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s))) {
        Text(
            readout,
            style = MaterialTheme.typography.displaySmall,
            color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            val decreaseLabel = stringResource(R.string.number_slider_decrease, description)
            BingeTooltip(text = decreaseLabel) {
                IconButton(onClick = {
                    pick(previous)
                    finish()
                }, enabled = enabled && position > range.first) {
                    Icon(Icons.Filled.Remove, contentDescription = decreaseLabel)
                }
            }
            // The state follows the position below, and every drag or key step is handed to the caller rather than kept,
            // as it was with the value-and-callback overload: the position stays the one truth.
            val sliderState =
                remember(range.first, top, step) {
                    SliderState(
                        position.toFloat(),
                        ((top - range.first) / step - 1).coerceAtLeast(0),
                        range.first.toFloat()..top.toFloat(),
                    )
                }
            SideEffect { sliderState.value = position.toFloat() }
            Slider(
                state = sliderState,
                onValueChange = { picked ->
                    picked.roundToInt().let { if (it != position || value != null && value !in range) pick(it) }
                },
                onValueChangeFinished = finish,
                enabled = enabled,
                // A hundred stops' tick marks blur into a dotted texture; the steppers are what land on one.
                colors =
                    SliderDefaults.colors(
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent,
                        disabledActiveTickColor = Color.Transparent,
                        disabledInactiveTickColor = Color.Transparent,
                    ),
                modifier =
                    Modifier.weight(1f).semantics {
                        contentDescription = description
                        stateDescription = readout
                    },
            )
            val increaseLabel = stringResource(R.string.number_slider_increase, description)
            BingeTooltip(text = increaseLabel) {
                IconButton(onClick = {
                    pick(next)
                    finish()
                }, enabled = enabled && position < top) {
                    Icon(Icons.Filled.Add, contentDescription = increaseLabel)
                }
            }
        }
        // The track's two ends named, inset by the steppers so each label sits under its end.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.min_touch_target)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SliderBound(format(range.first), Modifier.weight(1f))
            if (open) {
                Icon(Icons.Filled.AllInclusive, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                SliderBound(format(range.last))
            }
        }
    }
}

@Composable
internal fun SliderBound(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)

/**
 * A switch above a number slider for a value that is not a number, such as the server choosing for itself: [label] names it, [on] says it
 * is set, and [onChange] is called as the switch is flipped, which saves at once. While it is on the slider is dimmed and keeps the
 * last number it showed. Turning it on hands [onChange] `null`; turning it off hands it that number, which the caller saves. A sheet opened with it already on, and no number to keep, hands the range's first.
 * [onDetail] is what the row says while it is on.
 */
@Immutable
class NumberAuto(
    val label: String,
    val on: Boolean,
    val onChange: (on: Boolean, number: Int?) -> Unit,
    val onDetail: String = label,
)

/**
 * A number setting in a sheet's body, drawn without its window: the [title] over a [BingeNumberSlider], and over that the [auto] switch where
 * there is one. [onChange] fires as the slider moves, and [onValueChangeFinished] once with the value it landed on, so a setting that saves
 * as it is made saves there. Use it to frame the sheet in a `@PreviewTest`, where a modal window does not capture, or inside a sheet of
 * the caller's own.
 *
 * @need frame a number setting's sheet in a preview or inside your own sheet
 * @group sheets
 */
@Composable
fun BingeNumberSheetContent(
    title: String,
    value: Int?,
    onChange: (Int?) -> Unit,
    range: IntRange,
    format: (Int) -> String,
    modifier: Modifier = Modifier,
    openEndLabel: String? = null,
    onValueChangeFinished: (Int?) -> Unit = {},
    auto: NumberAuto? = null,
    step: Int = 1,
) {
    // The last value the control picked, which a stepper tap finishes on before the caller's own value has recomposed.
    var landed by remember { mutableStateOf(value) }
    SideEffect { landed = value }
    // The last number the slider showed, kept while auto is on (the caller's value is none then) so turning auto off restores it.
    // A sheet that opens with auto on has no number from the caller, so it starts on the range's first.
    var kept by rememberSaveable { mutableStateOf(value ?: if (auto?.on == true) range.first else null) }
    var isAuto by rememberSaveable(auto?.on) { mutableStateOf(auto?.on == true) }
    // While auto is off the caller's value is the one to restore, wherever it was changed.
    SideEffect { if (!isAuto) kept = value }
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_m))
                .padding(bottom = dimensionResource(R.dimen.padding_l)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_m)),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        auto?.let { option ->
            SwitchRow(
                label = option.label,
                checked = isAuto,
                onCheckedChange = { on ->
                    isAuto = on
                    option.onChange(on, if (on) null else kept)
                },
            )
        }
        BingeNumberSlider(
            value = if (isAuto) kept else value,
            onValueChange = {
                landed = it
                kept = it
                onChange(it)
            },
            range = range,
            format = format,
            description = title,
            openEndLabel = openEndLabel,
            onValueChangeFinished = { onValueChangeFinished(landed) },
            enabled = !isAuto,
            step = step,
        )
    }
}

/**
 * A number setting as a [ListItem] for an [ItemGroup]: its [title], and its value ([format] of it, or [openEndLabel]) as
 * the detail. A tap opens a sheet holding a [BingeNumberSlider] under the title; each change is handed to [onChange]
 * as it happens. [onValueChangeFinished] is called once with the value the control landed on, when a drag or keyboard change
 * finishes and after each stepper tap, so a setting that saves as it is made can save there, not on every step of a drag.
 * The default does nothing. A row that is not [enabled] dims, and closes its sheet if open.
 *
 * [auto] adds a switch above the slider for a value the app chooses for itself, and the row says its [NumberAuto.onDetail] while it is on.
 * [step] spaces the values, as on [BingeNumberSlider].
 */
@Composable
fun bingeNumberItem(
    icon: ImageVector,
    title: String,
    value: Int?,
    range: IntRange,
    format: (Int) -> String,
    onChange: (Int?) -> Unit,
    enabled: Boolean = true,
    openEndLabel: String? = null,
    onValueChangeFinished: (Int?) -> Unit = {},
    auto: NumberAuto? = null,
    step: Int = 1,
): ListItem {
    var open by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(enabled) { if (!enabled) open = false }
    if (open) {
        BingeBottomSheet(onDismissRequest = { open = false }) {
            BingeNumberSheetContent(
                title = title,
                value = value,
                onChange = onChange,
                range = range,
                format = format,
                openEndLabel = openEndLabel,
                onValueChangeFinished = onValueChangeFinished,
                auto = auto,
                step = step,
            )
        }
    }
    return ListItem(
        icon = icon,
        label = title,
        detail =
            when {
                auto?.on == true -> auto.onDetail
                value == null && openEndLabel != null -> openEndLabel
                else -> format(value ?: range.first)
            },
        enabled = enabled,
        onClick = { open = true },
    )
}
