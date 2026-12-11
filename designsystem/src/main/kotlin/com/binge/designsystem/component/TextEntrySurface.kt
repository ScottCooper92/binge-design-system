package com.binge.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import com.binge.designsystem.R
import com.binge.designsystem.theme.BingeShapes

private const val TEXT_ENTRY_MIN_LINES = 3

/**
 * Caps the field height so a long entry scrolls internally instead of pushing the submit row
 * off-screen — the surface backs a content-height sheet with no bounded height to weight against.
 * Dropped when [expanded] gives the column a bounded height.
 */
private const val TEXT_ENTRY_MAX_LINES = 6

/**
 * A reusable, host-agnostic text-entry surface: a title, an optional [header] slot (e.g. a type
 * picker), a multi-line field with inline error / character-count support, and a cancel + submit
 * button row. Stateless — the caller owns the value, validation and submit behaviour — so it drops
 * equally into a [BingeBottomSheet] or a full-screen route. The host is responsible for window
 * insets (ime / navigation bars).
 *
 * Pass [onExpandToggle] (and drive [expanded]) to surface an expand/collapse affordance in the
 * title row. When [expanded] the column fills the available height and the field grows to fill it,
 * scrolling internally — so a long entry isn't edited through the 6-line window. The host is meant
 * to pair this with a locked [BingeBottomSheet] (`gesturesEnabled = false`) so field-scroll never
 * fights the sheet's drag; a host that never offers expansion leaves [onExpandToggle] null.
 *
 * @param submitEnabled whether submit is allowed; callers gate on "non-blank" (default) and, for
 *   edits, "changed". @param maxLength when set, caps input and shows an `n / max` counter.
 * @param keyboardOptions the keyboard the field asks for: a number pad for a count, `Uri` for an
 *   address, autocorrect off for a username or a key. The default is a plain text keyboard. For a
 *   secret, set [secret] instead of choosing the keyboard type yourself.
 * @param visualTransformation how the value is drawn: `PasswordVisualTransformation()` masks an API
 *   key or a password, which the keyboard type alone does not; [secret] does this for you. The default
 *   draws it as typed.
 * @param singleLine one line for a single value (a count, a name, a short list), not a paragraph: the
 *   field has no line floor, a long value scrolls sideways rather than wrapping, the keyboard's Done
 *   action submits while [submitEnabled], and the expand toggle is not offered. [minLines], [maxLines],
 *   [expanded] and [onExpandToggle] are ignored.
 * @param supportingText a line under the title for the unit or the format ("In milliseconds").
 * @param secret masks the value, asks for a password keyboard and gives the field a reveal toggle, so a pasted key can be checked
 *   before it is saved. Replaces [visualTransformation] and [keyboardOptions]' keyboard type while on.
 *
 * @need collect a block of text with cancel and submit buttons
 * @group inputs
 * @replaces a hand-built dialog with a multi-line field and two buttons
 */
@Composable
fun TextEntrySurface(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    submitLabel: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    submitEnabled: Boolean = value.isNotBlank(),
    isSubmitting: Boolean = false,
    error: String? = null,
    maxLength: Int? = null,
    minLines: Int = TEXT_ENTRY_MIN_LINES,
    maxLines: Int = TEXT_ENTRY_MAX_LINES,
    expanded: Boolean = false,
    onExpandToggle: (() -> Unit)? = null,
    cancelLabel: String = stringResource(R.string.text_entry_cancel),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    header: @Composable ColumnScope.() -> Unit = {},
    singleLine: Boolean = false,
    supportingText: String? = null,
    secret: Boolean = false,
) {
    var revealed by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    // The String overload of OutlinedTextField starts its selection at 0, so a field opened on an existing value would put the caret
    // before it. Own the selection as BingeTextField does: it goes to the end when the field gains focus (a tap that follows still places
    // it), follows the user, and goes back to the end when the value is changed from outside while focused. A value the caller rewrites from
    // what was typed keeps the caret where it was (as BingeTextField does). Unfocused it stays at 0, so a long value shows
    // its start while nobody is editing it.
    val caret = rememberFieldCaret(value, TextFieldValue(value))
    val fieldValue = if (focused) caret.shown(value) else TextFieldValue(value)
    val expanded = expanded && !singleLine
    val submit = submitEnabled && !isSubmitting
    val fieldMaxLines = when {
        singleLine -> 1
        expanded -> Int.MAX_VALUE
        else -> maxLines
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (expanded) Modifier.fillMaxHeight() else Modifier)
            .padding(dimensionResource(R.dimen.padding_m)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_m)),
    ) {
        TextEntryTitleRow(
            title = title,
            supportingText = supportingText,
            expanded = expanded,
            onExpandToggle = onExpandToggle.takeUnless { singleLine },
        )
        header()
        OutlinedTextField(
            value = fieldValue,
            // A change over maxLength is dropped whole, so the field keeps what it showed. A caret move leaves the text as it was and always
            // goes through, even where the caller's own value is already over the cap.
            onValueChange = { updated ->
                // A dropped edit never reaches the caret, so it is not left pending as an edit the caller has yet to answer.
                if ((updated.text == value || maxLength == null || updated.text.length <= maxLength) && caret.edit(updated, value)) {
                    onValueChange(updated.text)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) caret.reset(TextFieldValue(value, TextRange(value.length)))
                }
                // Expanded has a bounded column height to weight against, so the field fills the
                // space and scrolls internally; collapsed it wraps to its capped line count.
                .then(if (expanded) Modifier.weight(1f) else Modifier),
            enabled = !isSubmitting,
            isError = error != null,
            placeholder = hint?.let { { Text(it) } },
            shape = BingeShapes.Medium,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            maxLines = fieldMaxLines,
            supportingText = textEntrySupport(error, value.length, maxLength),
            keyboardOptions = (
                if (secret) {
                    keyboardOptions.copy(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false,
                    )
                } else {
                    keyboardOptions
                }
            ).let { if (singleLine) it.copy(imeAction = ImeAction.Done) else it },
            keyboardActions = if (singleLine) KeyboardActions(onDone = { if (submit) onSubmit() }) else KeyboardActions.Default,
            visualTransformation = if (secret && !revealed) PasswordVisualTransformation() else visualTransformation,
            trailingIcon = if (secret) ({ RevealToggle(revealed = revealed, enabled = !isSubmitting) { revealed = !revealed } }) else null,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
        ) {
            BingeOutlinedButton(
                label = cancelLabel,
                onClick = onCancel,
                enabled = !isSubmitting,
                modifier = Modifier.weight(1f),
            )
            BingeFilledButton(
                label = submitLabel,
                onClick = onSubmit,
                enabled = submit,
                loading = isSubmitting,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Title, its optional supporting line and, when the host opts in, the expand/collapse affordance that drives full-screen mode. */
@Composable
private fun TextEntryTitleRow(
    title: String,
    supportingText: String?,
    expanded: Boolean,
    onExpandToggle: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (onExpandToggle != null) {
            val expandLabel = stringResource(if (expanded) R.string.text_entry_collapse else R.string.text_entry_expand)
            BingeTooltip(text = expandLabel) {
                IconButton(onClick = onExpandToggle) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.CloseFullscreen else Icons.Filled.OpenInFull,
                        contentDescription = expandLabel,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** The field's support slot: the error message takes precedence over the optional character counter. */
private fun textEntrySupport(
    error: String?,
    length: Int,
    maxLength: Int?,
): (@Composable () -> Unit)? =
    when {
        error != null -> {
            { Text(text = error, color = MaterialTheme.colorScheme.error) }
        }
        maxLength != null -> {
            {
                Text(
                    text = stringResource(R.string.text_entry_character_count, length, maxLength),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        else -> null
    }
