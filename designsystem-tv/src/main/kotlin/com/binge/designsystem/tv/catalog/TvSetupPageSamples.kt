@file:CatalogGroup("Setup pages")

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Dns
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.catalog.CatalogGroup
import com.binge.designsystem.tv.component.TvButton
import com.binge.designsystem.tv.component.TvCheckboxRow
import com.binge.designsystem.tv.component.TvFormNote
import com.binge.designsystem.tv.component.TvFormNoteTone
import com.binge.designsystem.tv.component.TvLinkCode
import com.binge.designsystem.tv.component.TvMethodList
import com.binge.designsystem.tv.component.TvMethodUi
import com.binge.designsystem.tv.component.TvQrCode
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

private val sampleServer = TvSetupIdentity(icon = Icons.Filled.Dns, detail = "Request server 2.7.2 · http://requests.lan:5055")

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

/** The address step with the phone method selected and focused: a QR code and the steps to follow beside it. */
@Composable
fun TvSetupPageAddressSample() {
    AddressStep(initialKey = PHONE, methodsFocused = true)
}

/** The address step with the typed method chosen and focus in the card, on a plain-HTTP address that needs consent. */
@Composable
fun TvSetupPageTypedAddressSample() {
    AddressStep(initialKey = TYPE, methodsFocused = false)
}

/** The sign-in step for a named server, with the local account chosen and focus in its form. */
@Composable
fun TvSetupPageSignInSample() {
    SignInStep(initialKey = LOCAL, methodsFocused = false)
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
private fun AddressStep(initialKey: String, methodsFocused: Boolean) {
    var selected by remember { mutableStateOf(initialKey) }
    val entry = remember { FocusRequester() }
    TvSetupPage(
        eyebrow = "Set up · Step 1 of 2",
        headline = "Connect to your server",
        body = "Pick how you want to give this TV the address.",
        hosting = TvPageHosting.PreShell,
        entry = entry,
        methods = {
            TvMethodList(
                methods = addressMethods,
                selectedKey = selected,
                onSelect = { selected = it },
                initiallyFocused = methodsFocused,
                entryFocusRequester = entry,
            )
        },
    ) {
        when (selected) {
            PHONE -> PhoneCard(payload = "http://192.168.1.53:41234/a/k7m2pqx4")
            TYPE -> TypedAddressCard(focused = !methodsFocused)
            else -> DemoCard()
        }
    }
}

@Composable
private fun SignInStep(
    initialKey: String,
    methodsFocused: Boolean,
    reconnect: Boolean = false,
) {
    var selected by remember { mutableStateOf(initialKey) }
    val entry = remember { FocusRequester() }
    TvSetupPage(
        eyebrow = if (reconnect) "Reconnect needed" else "Sign in · Step 2 of 2",
        tone = if (reconnect) TvSetupTone.Attention else TvSetupTone.Step,
        headline = "Living room server",
        identity = sampleServer,
        body = if (reconnect) "The server turned down the saved sign-in." else null,
        hosting = TvPageHosting.PreShell,
        entry = entry,
        footer = {
            TvButton(label = "Change server", onClick = {}, style = TvButtonStyle.Text, leadingIcon = Icons.AutoMirrored.Filled.ArrowBack)
            if (reconnect) TvButton(label = "Sign out", onClick = {}, style = TvButtonStyle.TextDestructive)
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
    ) {
        val method = signInMethods.first { it.key == selected }
        when (selected) {
            PHONE_SIGN_IN -> PhoneSignInCard()
            CODE -> CodeCard()
            LOCAL -> LocalAccountCard(focused = !methodsFocused)
            API_KEY -> ApiKeyCard()
            else -> CardHeading(method.label, "Signs in with your account on that server.")
        }
    }
}

@Composable
private fun CardHeading(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs))) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PhoneCard(payload: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_l)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
        ) {
            TvQrCode(
                content = payload,
                contentDescription = "QR code. Scan it to send the address from your phone.",
                modifier = Modifier.size(dimensionResource(TvR.dimen.tv_setup_sample_qr_size)),
            )
            TvLinkCode(code = "4821", label = "PIN")
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
        ) {
            Steps("Open the app on your phone, or its camera", "Scan the code", "Enter the PIN, then the address and sign-in")
            TvFormNote(text = "No camera? On the same network, open $payload", maxLines = 3)
            TvFormNote(text = "Waiting for your phone")
        }
    }
}

@Composable
private fun Steps(vararg steps: String) {
    steps.forEachIndexed { index, step ->
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s))) {
            Text(text = "${index + 1}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(text = step, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun TypedAddressCard(focused: Boolean) {
    var address by remember { mutableStateOf("http://192.168.1.20:5055") }
    var plain by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s))) {
        TvTextField(
            value = address,
            onValueChange = { address = it },
            label = "Server address",
            keyboardType = KeyboardType.Uri,
            autoCorrect = false,
            fillWidth = true,
            initiallyFocused = focused,
        )
        TvFormNote(text = "The address you open the server at in a browser, with its port.")
    }
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs))) {
        TvFormNote(
            text = "Not encrypted. This address is plain HTTP, so your sign-in would cross the network unencrypted.",
            tone = TvFormNoteTone.Error,
        )
        TvCheckboxRow(label = "Connect without encryption", checked = plain, onCheckedChange = { plain = it })
    }
    TvButton(label = "Continue", onClick = {}, style = TvButtonStyle.Primary, enabled = plain)
}

@Composable
private fun DemoCard() {
    CardHeading("Try the demo", "Browse and request on sample data. Nothing is sent anywhere, and you can connect a server later.")
    TvButton(label = "Start the demo", onClick = {}, style = TvButtonStyle.Primary)
}

@Composable
private fun PhoneSignInCard() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_l)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
        ) {
            TvQrCode(
                content = "http://192.168.1.53:41234/s/r8q2",
                contentDescription = "QR code. Scan it to sign in on your phone.",
                modifier = Modifier.size(dimensionResource(TvR.dimen.tv_setup_sample_qr_size)),
            )
            TvLinkCode(code = "4821", label = "PIN")
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
        ) {
            CardHeading("Sign in on your phone", "Scan the code, enter the PIN and sign in there. Your phone seals the password first.")
            TvFormNote(text = "Waiting for your phone")
        }
    }
}

@Composable
private fun CodeCard() {
    CardHeading("Sign in with a code", "In an app you're already signed into, open its sign-in with a code and enter this.")
    TvLinkCode(code = "R7K2QX", modifier = Modifier.fillMaxWidth())
    TvFormNote(text = "Waiting for approval. Choosing another way cancels this code.")
}

@Composable
private fun LocalAccountCard(focused: Boolean) {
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
    )
    TvTextField(
        value = password,
        onValueChange = { password = it },
        label = "Password",
        secret = true,
        keyboardType = KeyboardType.Password,
        fillWidth = true,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_sm))) {
        TvButton(label = "Sign in", onClick = {}, style = TvButtonStyle.Primary)
        TvButton(label = "Forgot password?", onClick = {})
    }
}

@Composable
private fun ApiKeyCard() {
    var key by remember { mutableStateOf("") }
    CardHeading("API key", "A key from the server's settings. It signs this TV in as the server's owner.")
    TvTextField(value = key, onValueChange = { key = it }, label = "API key", autoCorrect = false, fillWidth = true)
    TvButton(label = "Sign in", onClick = {}, style = TvButtonStyle.Primary, enabled = key.isNotBlank())
}
