package com.binge.designsystem.tv.template

/**
 * A [TvPaneRow] for a single on/off setting: a multi-select row with the one option, ticked while [checked], which flips it through
 * [onCheckedChange]. The apps each built this by hand and drifted on the option's label and icons, so the one shape lives here.
 *
 * The option carries [label], so the pane reads as the switch it is. [detail] is the value on the row's line in the list, such as
 * "On" or "Off", for the caller to word. [body] and [note] are the pane's description and closing hint, as on [TvPaneRow].
 */
fun tvSwitchPaneRow(
    key: String,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    body: String = "",
    note: String? = null,
    detail: String? = null,
): TvPaneRow =
    TvPaneRow(
        key = key,
        label = label,
        body = body,
        note = note,
        detail = detail,
        multiSelect = true,
        options = listOf(TvPaneOption(label = label, selected = checked, onSelect = { onCheckedChange(!checked) })),
    )
