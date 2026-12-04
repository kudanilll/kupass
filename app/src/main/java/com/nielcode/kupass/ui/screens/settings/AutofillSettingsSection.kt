package com.nielcode.kupass.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.nielcode.kupass.R
import com.nielcode.kupass.autofill.AutofillSettings
import com.nielcode.kupass.autofill.BrowserSettings
import com.nielcode.kupass.ui.components.ListRow
import com.nielcode.kupass.ui.components.ListSection
import com.nielcode.kupass.ui.components.SwitchRow
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.list.MochiListButton

/**
 * Autofill service status (picker or turn off), a button to the default browser's autofill switch
 * while Kupass is the service, and the save offer.
 */
@Composable
internal fun AutofillSection(
    onAllowBackground: () -> Unit,
    offerToSave: Boolean,
    onOfferToSaveChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    // Re-read on resume: the user may have changed the service or default browser meanwhile.
    var serviceEnabled by remember { mutableStateOf(AutofillSettings.isKupassEnabled(context)) }
    var browser by remember { mutableStateOf(AutofillSettings.browserSettings(context)) }
    LifecycleResumeEffect(context) {
        serviceEnabled = AutofillSettings.isKupassEnabled(context)
        browser = AutofillSettings.browserSettings(context)
        onPauseOrDispose {}
    }
    ListSection(title = stringResource(R.string.settings_autofill)) {
        AutofillServiceItem(
            enabled = serviceEnabled,
            onOpenPicker = {
                // The launching activity's bounded allowance covers the system picker.
                onAllowBackground()
                openAutofillPicker(context)
            },
            onDisable = {
                AutofillSettings.disable(context)
                // The system applies it asynchronously, so a re-read now still says "on". The
                // next resume reads the real state again.
                serviceEnabled = false
            },
        )
        browser
            ?.takeIf { serviceEnabled }
            ?.let {
                BrowserSettingsButton(
                    browser = it,
                    onOpen = { intent ->
                        onAllowBackground()
                        openBrowserSettings(context, intent)
                    },
                )
            }
        SwitchRow(
            title = stringResource(R.string.settings_offer_save),
            subtitle = stringResource(R.string.settings_offer_save_desc),
            checked = offerToSave,
            onCheckedChange = onOfferToSaveChange,
        )
    }
}

/**
 * The autofill service row. While Kupass is the service, a tap offers to turn autofill off: on
 * Android 13 and lower the system picker closes at once for the service that is already selected.
 */
@Composable
internal fun AutofillServiceItem(
    enabled: Boolean,
    onOpenPicker: () -> Unit,
    onDisable: () -> Unit,
) {
    var confirmOff by rememberSaveable { mutableStateOf(false) }
    ListRow(
        title = stringResource(R.string.settings_autofill_service),
        subtitle =
            stringResource(
                if (enabled) R.string.settings_autofill_on else R.string.settings_autofill_off
            ),
        onClick = { if (enabled) confirmOff = true else onOpenPicker() },
    )
    MochiDialog(
        visible = confirmOff,
        onDismissRequest = { confirmOff = false },
        title = stringResource(R.string.settings_autofill_disable_title),
        message = stringResource(R.string.settings_autofill_disable_message),
        actions =
            persistentListOf(
                MochiDialogAction(
                    stringResource(R.string.button_cancel),
                    MochiDialogActionRole.Cancel,
                ) {
                    confirmOff = false
                },
                MochiDialogAction(
                    stringResource(R.string.settings_autofill_disable_confirm),
                    MochiDialogActionRole.Destructive,
                ) {
                    confirmOff = false
                    onDisable()
                },
            ),
    )
}

/** Opens the default browser's page for using Kupass there. */
@Composable
private fun BrowserSettingsButton(browser: BrowserSettings, onOpen: (Intent) -> Unit) {
    val label = stringResource(R.string.settings_autofill_browser, browser.browserName)
    MochiListButton(
        text = label,
        onClick = { onOpen(browser.intent) },
        // Mochi's button row has no label of its own; read it as one labeled button.
        modifier =
            Modifier.clearAndSetSemantics {
                role = Role.Button
                text = AnnotatedString(label)
                onClick {
                    onOpen(browser.intent)
                    true
                }
            },
    )
}

private fun openBrowserSettings(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // The browser went away after the last check; the button goes with the next resume.
    }
}

private fun openAutofillPicker(context: Context) {
    try {
        context.startActivity(AutofillSettings.enableIntent(context))
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
