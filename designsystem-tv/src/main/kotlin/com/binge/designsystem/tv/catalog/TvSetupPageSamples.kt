@file:CatalogGroup("Setup pages")

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.catalog.CatalogGroup
import com.binge.designsystem.tv.component.TvButton
import com.binge.designsystem.tv.component.TvButtonShape
import com.binge.designsystem.tv.component.TvCheckboxRow
import com.binge.designsystem.tv.component.TvCodePanel
import com.binge.designsystem.tv.component.TvCompactButton
import com.binge.designsystem.tv.component.TvFormNote
import com.binge.designsystem.tv.component.TvFormNoteTone
import com.binge.designsystem.tv.component.TvLinkCode
import com.binge.designsystem.tv.component.TvMethodList
import com.binge.designsystem.tv.component.TvMethodUi
import com.binge.designsystem.tv.component.TvPreviewFrame
import com.binge.designsystem.tv.component.TvQrCode
import com.binge.designsystem.tv.component.TvSkeletonBlock
import com.binge.designsystem.tv.component.TvSpinner
import com.binge.designsystem.tv.component.TvTextField
import com.binge.designsystem.tv.template.TvPageHosting
import com.binge.designsystem.tv.template.TvSetupIdentity
import com.binge.designsystem.tv.template.TvSetupPage
import com.binge.designsystem.tv.template.TvSetupTone
import com.binge.designsystem.tv.theme.TvButtonStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val PHONE = "phone"
private const val TYPE = "type"
private const val DEMO = "demo"
private const val PHONE_SIGN_IN = "phone-sign-in"
private const val MEDIA_SERVER = "media-server"
private const val CODE = "code"
private const val LOCAL = "local"
private const val API_KEY = "api-key"

/** Lines a note that can run long may take, growing up into the card's empty space before it ellipsizes. */
private const val LONG_NOTE_LINES = 8

/** Lines a status under a code always takes, so a longer status never moves what is around it. */
private const val STATUS_LINES = 2

private val addressMethods =
    listOf(
        TvMethodUi(PHONE, "Send from your phone", Icons.Filled.Smartphone, "Scan the code. Your phone does the typing."),
        TvMethodUi(TYPE, "Type the address", Icons.Filled.Keyboard, "With the remote, if the phone can't reach this TV."),
        TvMethodUi(DEMO, "Try the demo", Icons.Filled.PlayCircle, "Look around on sample data. No server needed."),
    )

private val signInMethods =
    listOf(
        TvMethodUi(PHONE_SIGN_IN, "Sign in on your phone", Icons.Filled.Smartphone),
        TvMethodUi(MEDIA_SERVER, "Attic media server", Icons.Filled.VideoLibrary),
        TvMethodUi(CODE, "Sign in with a code", Icons.Filled.Pin),
        TvMethodUi(LOCAL, "Local account", Icons.Filled.Person),
        TvMethodUi(API_KEY, "API key", Icons.Filled.Key),
    )

private val sampleServer = TvSetupIdentity(detail = "Request server 2.7.2 · http://requests.lan:5055")

/** What a sample's card shows beyond the method's resting state: the worst cases each region has to hold. */
private enum class CardCase { Resting, Problem, LongError, ResetSent, Preparing, Busy }

/** The three address methods alone, the first selected and focused, as a list sits beside the card it switches. */
@Composable
fun TvMethodListSample() {
    var selected by remember { mutableStateOf(PHONE) }
    TvMethodList(
        methods = addressMethods,
        selectedKey = selected,
        onSelect = { selected = it },
        initiallyFocused = true,
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)).width(dimensionResource(TvR.dimen.tv_setup_side_width)),
    )
}

/** A sign-in code on its raised panel, at the setup card's inner width. */
@Composable
fun TvCodePanelSample() {
    TvCodePanel(
        code = "R7K2QX",
        codeDescription = "Code R 7 K 2 Q X",
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)).width(dimensionResource(TvR.dimen.tv_setup_side_width)),
    )
}

/** The address step with the phone method selected and focused: a QR code and the steps to follow beside it. */
@Composable
fun TvSetupPageAddressSample() {
    AddressStep(initialKey = PHONE, methodsFocused = true)
}

/** The address step's phone method before its code arrives: a placeholder where the code will be, and why. */
@Composable
fun TvSetupPageAddressPreparingSample() {
    AddressStep(initialKey = PHONE, methodsFocused = true, case = CardCase.Preparing)
}

/** The phone method with a hand-off that failed: the status line under the code in the error colour. */
@Composable
fun TvSetupPageAddressCodeErrorSample() {
    AddressStep(initialKey = PHONE, methodsFocused = true, case = CardCase.Problem)
}

/** The address step with the demo chosen: a picture of the demo's home, what it is, and Start the demo centred under it. */
@Composable
fun TvSetupPageDemoSample() {
    AddressStep(initialKey = DEMO, methodsFocused = true)
}

/** The address step with the typed method chosen and focus in the card, on a plain-HTTP address that needs consent. */
@Composable
fun TvSetupPageTypedAddressSample() {
    AddressStep(initialKey = TYPE, methodsFocused = false)
}

/** The most the typed address shows at once: the opt-in under the field, then its warning and a failed check below. */
@Composable
fun TvSetupPageTypedAddressProblemSample() {
    AddressStep(initialKey = TYPE, methodsFocused = false, case = CardCase.Problem)
}

/** The typed address while it is checked: Continue reads Checking… and the card keeps its size. */
@Composable
fun TvSetupPageTypedAddressCheckingSample() {
    AddressStep(initialKey = TYPE, methodsFocused = false, case = CardCase.Busy)
}

/** The sign-in step for a named server, with the local account chosen and focus in its form. */
@Composable
fun TvSetupPageSignInSample() {
    SignInStep(initialKey = LOCAL, methodsFocused = false)
}

/** A local account the server turned down, and a long error from the server growing up into the card's empty space. */
@Composable
fun TvSetupPageSignInErrorSample() {
    SignInStep(initialKey = LOCAL, methodsFocused = false, case = CardCase.LongError)
}

/** A local account after Forgot password?: the reset email sent, in the message area. */
@Composable
fun TvSetupPageSignInResetSentSample() {
    SignInStep(initialKey = LOCAL, methodsFocused = false, case = CardCase.ResetSent)
}

/** The local account's form replaced while it signs in: the card keeps its size. */
@Composable
fun TvSetupPageSignInConnectingSample() {
    SignInStep(initialKey = LOCAL, methodsFocused = false, case = CardCase.Busy)
}

/** The API key with its two hints under the field, and an error in the message area. */
@Composable
fun TvSetupPageApiKeyErrorSample() {
    SignInStep(initialKey = API_KEY, methodsFocused = false, case = CardCase.Problem)
}

/** The sign-in step with the code method selected and focused: a code to type in another app, and what happens next. */
@Composable
fun TvSetupPageCodeSample() {
    SignInStep(initialKey = CODE, methodsFocused = true)
}

/** A saved sign-in the server refused: the attention eyebrow, why, the sign-in methods, and a Sign out beside Change server. */
@Composable
fun TvSetupPageReconnectSample() {
    SignInStep(initialKey = PHONE_SIGN_IN, methodsFocused = true, reconnect = true)
}

@Composable
private fun AddressStep(
    initialKey: String,
    methodsFocused: Boolean,
    case: CardCase = CardCase.Resting,
) {
    var selected by remember { mutableStateOf(initialKey) }
    var plain by remember { mutableStateOf(false) }
    val entry = remember { FocusRequester() }
    val cardEntry = remember { FocusRequester() }
    val checking = case == CardCase.Busy && selected == TYPE
    TvSetupPage(
        eyebrow = "Set up · Step 1 of 2",
        headline = "Connect to your server",
        body = "Pick how you want to give this TV the address.",
        methodsLabel = "Choose how to add your server",
        hosting = TvPageHosting.PreShell,
        entry = entry,
        cardEntry = cardEntry,
        methods = {
            TvMethodList(
                methods = addressMethods,
                selectedKey = selected,
                onSelect = { selected = it },
                initiallyFocused = methodsFocused,
                entryFocusRequester = entry,
            )
        },
        actions = addressActions(selected, plain, checking),
        centered = selected == PHONE || selected == DEMO,
        messages = addressMessages(selected, failed = case == CardCase.Problem),
    ) {
        when (selected) {
            PHONE -> PhoneBody(payload = "http://192.168.1.53:41234/a/k7m2pqx4", case = case)
            TYPE -> TypedAddressBody(focused = !methodsFocused, plain = plain, onPlain = { plain = it }, checking = checking, cardEntry)
            else -> DemoBody()
        }
    }
}

private fun addressActions(
    selected: String,
    plain: Boolean,
    checking: Boolean,
): (@Composable RowScope.() -> Unit)? =
    when (selected) {
        TYPE -> {
            {
                TvButton(
                    label = if (checking) "Checking…" else "Continue",
                    onClick = {},
                    style = TvButtonStyle.Primary,
                    enabled = plain && !checking,
                    shape = TvButtonShape.Rounded,
                )
            }
        }
        DEMO -> {
            { TvButton(label = "Start the demo", onClick = {}, style = TvButtonStyle.Primary, shape = TvButtonShape.Rounded) }
        }
        else -> null
    }

private fun addressMessages(selected: String, failed: Boolean): (@Composable ColumnScope.() -> Unit)? =
    if (selected == TYPE) {
        {
            TvFormNote(
                text = "This address is plain HTTP, so your sign-in would cross the network unencrypted.",
                tone = TvFormNoteTone.Error,
            )
            if (failed) {
                TvFormNote(text = "Nothing answered at that address. Check it, and that the server is on.", tone = TvFormNoteTone.Error)
            }
        }
    } else {
        null
    }

@Composable
private fun SignInStep(
    initialKey: String,
    methodsFocused: Boolean,
    reconnect: Boolean = false,
    case: CardCase = CardCase.Resting,
) {
    var selected by remember { mutableStateOf(initialKey) }
    val entry = remember { FocusRequester() }
    val cardEntry = remember { FocusRequester() }
    val primary = remember { FocusRequester() }
    val formCase = if (selected == initialKey) case else CardCase.Resting
    TvSetupPage(
        eyebrow = if (reconnect) "Reconnect needed" else "Sign in · Step 2 of 2",
        tone = if (reconnect) TvSetupTone.Attention else TvSetupTone.Step,
        headline = "Living room server",
        identity = sampleServer,
        body = if (reconnect) "The server turned down the saved sign-in." else null,
        methodsLabel = "Choose how to sign in",
        hosting = TvPageHosting.PreShell,
        entry = entry,
        cardEntry = cardEntry,
        footer = {
            TvCompactButton(
                label = "Change server",
                onClick = {},
                style = TvButtonStyle.Text,
                leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
            )
            if (reconnect) TvCompactButton(label = "Sign out", onClick = {}, style = TvButtonStyle.TextDestructive)
        },
        methods = {
            TvMethodList(
                methods = signInMethods,
                selectedKey = selected,
                onSelect = { selected = it },
                initiallyFocused = methodsFocused,
                entryFocusRequester = entry,
            )
        },
        actions = signInActions(selected, formCase, primary),
        actionsEntry = primary,
        // A code, or a state that replaces the form, is centred in the card.
        centered = selected == PHONE_SIGN_IN || selected == CODE || formCase == CardCase.Busy,
        messages = signInMessages(selected, formCase),
    ) {
        val method = signInMethods.first { it.key == selected }
        when {
            formCase == CardCase.Busy -> Connecting(method.label)
            selected == PHONE_SIGN_IN -> PhoneSignInBody()
            selected == CODE -> CodeBody()
            selected == LOCAL -> LocalAccountBody(focused = !methodsFocused, cardEntry)
            selected == API_KEY -> ApiKeyBody(focused = !methodsFocused, cardEntry)
            else -> CardHeading(method.label, "Signs in with your account on that server.")
        }
    }
}

private fun signInActions(
    selected: String,
    case: CardCase,
    primary: FocusRequester,
): (@Composable RowScope.() -> Unit)? =
    when {
        case == CardCase.Busy -> null
        selected == LOCAL -> {
            {
                TvButton(label = "Forgot password?", onClick = {}, shape = TvButtonShape.Rounded)
                TvButton(
                    label = "Sign in",
                    onClick = {},
                    style = TvButtonStyle.Primary,
                    shape = TvButtonShape.Rounded,
                    modifier = Modifier.focusRequester(primary),
                )
            }
        }
        selected == API_KEY || selected == MEDIA_SERVER -> {
            { TvButton(label = "Sign in", onClick = {}, style = TvButtonStyle.Primary, shape = TvButtonShape.Rounded) }
        }
        else -> null
    }

private fun signInMessages(selected: String, case: CardCase): (@Composable ColumnScope.() -> Unit)? =
    when {
        selected == LOCAL && case == CardCase.LongError -> {
            {
                TvFormNote(text = "That email and password didn't sign in.", tone = TvFormNoteTone.Error)
                TvFormNote(
                    text =
                        "The server said: local sign-in is turned off for this account. An administrator turned it off, and it " +
                            "stays off until they turn it on again in Users, under the account's settings. Sign in with the media " +
                            "server instead, or ask an administrator to turn local sign-in back on for you.",
                    tone = TvFormNoteTone.Error,
                    maxLines = LONG_NOTE_LINES,
                )
            }
        }
        selected == LOCAL && case == CardCase.ResetSent -> {
            { TvFormNote(text = "If that email has an account here, a reset link is on its way.") }
        }
        selected == API_KEY && case == CardCase.Problem -> {
            { TvFormNote(text = "The server didn't accept that key.", tone = TvFormNoteTone.Error) }
        }
        else -> null
    }

@Composable
private fun CardHeading(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs))) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * A code for the phone, centred in the card: one line on what to do, the QR code as large as the card allows, the PIN under
 * it, the status in lines it always keeps, and the address for a phone without a camera.
 */
@Composable
private fun PhoneBody(payload: String, case: CardCase) {
    val (status, tone) =
        when (case) {
            CardCase.Preparing -> "Getting a code ready…" to TvFormNoteTone.Neutral
            CardCase.Problem -> "Your phone couldn't reach this TV. Check both are on one network." to TvFormNoteTone.Error
            else -> "Waiting for your phone" to TvFormNoteTone.Neutral
        }
    PhoneCodeStack(
        instruction = "Scan with your phone's camera or the app, then enter the PIN.",
        payload = payload.takeUnless { case == CardCase.Preparing },
        pin = if (case == CardCase.Preparing) null else "4821",
        status = status,
        tone = tone,
        address = payload.takeUnless { case == CardCase.Preparing },
    )
}

@Composable
private fun PhoneCodeStack(
    instruction: String,
    payload: String?,
    pin: String?,
    status: String,
    tone: TvFormNoteTone,
    address: String?,
) {
    CenteredLine(instruction, MaterialTheme.typography.bodyLarge, MaterialTheme.colorScheme.onSurfaceVariant)
    val qrSize = Modifier.size(dimensionResource(TvR.dimen.tv_setup_sample_qr_size))
    if (payload == null) {
        TvSkeletonBlock(modifier = qrSize)
    } else {
        TvQrCode(content = payload, contentDescription = "QR code. Scan it with your phone.", modifier = qrSize)
    }
    TvLinkCode(code = pin?.let { "PIN $it" } ?: "PIN ····", codeDescription = pin?.let { "PIN $it" })
    CenteredLine(
        status,
        MaterialTheme.typography.bodyMedium,
        if (tone == TvFormNoteTone.Error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    address?.let { CenteredLine("No camera? Open $it", MaterialTheme.typography.labelMedium, MaterialTheme.colorScheme.onSurfaceVariant) }
}

@Composable
private fun CenteredLine(
    text: String,
    style: TextStyle,
    color: Color,
) {
    Text(text = text, style = style, color = color, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}

/** The demo's picture, what it is, and its Start button centred under them. The picture is drawn, so it holds no one's art. */
@Composable
private fun DemoBody() {
    TvPreviewFrame(contentDescription = "The demo's home screen") { DrawnScreen() }
    CenteredLine(
        "Browse and request on sample data. Nothing is sent anywhere, and you can connect a server later.",
        MaterialTheme.typography.bodyLarge,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A picture of where an action leads, at the setup card's inner width: a drawn stand-in for the demo's home. */
@Composable
fun TvPreviewFrameSample() {
    TvPreviewFrame(
        contentDescription = "The demo's home screen",
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)).width(dimensionResource(TvR.dimen.tv_setup_side_width)),
    ) { DrawnScreen() }
}

/** A drawn stand-in for a screen, so the samples hold no one's art. */
@Composable
private fun DrawnScreen() {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(scheme.primaryContainer, scheme.surfaceVariant))))
}

/** The field, its hint, and the opt-in that qualifies it, directly under it. */
@Composable
private fun TypedAddressBody(
    focused: Boolean,
    plain: Boolean,
    onPlain: (Boolean) -> Unit,
    checking: Boolean,
    entry: FocusRequester,
) {
    var address by remember { mutableStateOf("http://192.168.1.20:5055") }
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s))) {
        TvTextField(
            value = address,
            onValueChange = { address = it },
            label = "Server address",
            enabled = !checking,
            // An empty field offers this TV's own network as a start, without typing it in.
            placeholder = "http://192.168.1.",
            keyboardType = KeyboardType.Uri,
            autoCorrect = false,
            fillWidth = true,
            initiallyFocused = focused,
            modifier = Modifier.focusRequester(entry),
        )
        TvFormNote(text = "The address you open the server at in a browser, with its port.")
    }
    TvCheckboxRow(label = "Connect without encryption", checked = plain, onCheckedChange = onPlain, enabled = !checking)
}

@Composable
private fun PhoneSignInBody() {
    PhoneCodeStack(
        instruction = "Scan the code, enter the PIN and sign in on your phone.",
        payload = "http://192.168.1.53:41234/s/r8q2",
        pin = "4821",
        status = "Waiting for your phone",
        tone = TvFormNoteTone.Neutral,
        address = null,
    )
}

/** A code to type in another app, centred in the card: what to do, the code on its panel, and the wait. */
@Composable
private fun CodeBody() {
    CenteredLine(
        "In an app you're already signed into, open its sign-in with a code and enter this.",
        MaterialTheme.typography.bodyLarge,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )
    TvCodePanel(code = "R7K2QX")
    CenteredLine(
        "Waiting for approval. Choosing another way cancels this code.",
        MaterialTheme.typography.bodyMedium,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The form's place while a sign-in is in flight, centred in the card: a spinner, what is happening, and nothing to press. */
@Composable
private fun Connecting(method: String) {
    TvSpinner(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        diameter = dimensionResource(TvR.dimen.tv_setup_sample_spinner),
        stroke = dimensionResource(TvR.dimen.tv_list_pane_row_spinner_stroke),
    )
    CenteredLine(
        "$method: signing in to Living room server…",
        MaterialTheme.typography.bodyLarge,
        MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun LocalAccountBody(focused: Boolean, entry: FocusRequester) {
    var email by remember { mutableStateOf("viewer@example.com") }
    var password by remember { mutableStateOf("password") }
    CardHeading("Local account", "The email and password you made on this server.")
    TvTextField(
        value = email,
        onValueChange = { email = it },
        label = "Email",
        keyboardType = KeyboardType.Email,
        autoCorrect = false,
        fillWidth = true,
        initiallyFocused = focused,
        modifier = Modifier.focusRequester(entry),
    )
    TvTextField(
        value = password,
        onValueChange = { password = it },
        label = "Password",
        secret = true,
        keyboardType = KeyboardType.Password,
        fillWidth = true,
    )
}

@Composable
private fun ApiKeyBody(focused: Boolean, entry: FocusRequester) {
    var key by remember { mutableStateOf("c2VlcnI6c2FtcGxlLWtleQ") }
    TvTextField(
        value = key,
        onValueChange = { key = it },
        label = "API key",
        secret = true,
        keyboardType = KeyboardType.Password,
        fillWidth = true,
        initiallyFocused = focused,
        modifier = Modifier.focusRequester(entry),
    )
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs))) {
        TvFormNote(text = "In the server's web page, open Settings, then General, and copy the API key.")
        TvFormNote(text = "A key signs this TV in as the server's owner, with every permission they have.")
    }
}
