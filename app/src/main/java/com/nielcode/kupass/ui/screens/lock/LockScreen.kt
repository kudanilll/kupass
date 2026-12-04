package com.nielcode.kupass.ui.screens.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.components.mergeButtonLabel
import com.nielcode.kupass.ui.components.rememberDialogButtonGuard
import com.nielcode.kupass.ui.components.stretchWhenContentFits
import com.nielcode.kupass.ui.icons.KupassIcons
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.Text
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

/**
 * Shown only instead of a protected destination. No entry data is composed here.
 *
 * @param deviceSecure whether the device has a screen lock. Without one the vault can't be
 *   protected, so the user is guided to set one up.
 */
@Composable
fun LockScreen(
    deviceSecure: Boolean,
    onUnlock: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnUnlock by rememberUpdatedState(onUnlock)
    // Prompt automatically once each time the lock screen appears. This stays a LaunchedEffect on
    // purpose: BiometricPrompt commits a fragment, which must not run in the composition apply
    // phase
    // that a keyed SideEffect would use.
    @Suppress("UnnecessaryLaunchedEffect")
    LaunchedEffect(deviceSecure) { if (deviceSecure) currentOnUnlock() }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(innerPadding)
                    .stretchWhenContentFits(false)
                    .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = KupassIcons.Lock,
                contentDescription = null,
                tint = MochiTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp),
            )
            Text(
                text =
                    stringResource(
                        if (deviceSecure) R.string.lock_title else R.string.lock_no_credential_title
                    ),
                style = MochiTheme.textStyles.headlineSmall.copy(textAlign = TextAlign.Center),
            )
            Text(
                text =
                    stringResource(
                        if (deviceSecure) R.string.lock_message
                        else R.string.lock_no_credential_message
                    ),
                style = MochiTheme.textStyles.subhead.copy(textAlign = TextAlign.Center),
                color = MochiTheme.colorScheme.onSurfaceVariant,
            )
            LockActions(deviceSecure, onUnlock, onOpenSecuritySettings, onCancel)
        }
    }
}

/** Unlock (or open the device's security settings) and cancel, spaced like the rest of the page. */
@Composable
private fun LockActions(
    deviceSecure: Boolean,
    onUnlock: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (deviceSecure) {
            MochiButton(onClick = onUnlock, modifier = Modifier.mergeButtonLabel()) {
                Icon(
                    KupassIcons.LockOpen,
                    contentDescription = null,
                    tint = LocalContentColor.current,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(R.string.lock_button_unlock))
            }
        } else {
            MochiButton(
                onClick = onOpenSecuritySettings,
                modifier = Modifier.mergeButtonLabel(),
            ) {
                Text(stringResource(R.string.lock_open_settings))
            }
        }
        MochiButton(
            onClick = onCancel,
            modifier = Modifier.mergeButtonLabel(),
            style = MochiButtonStyle.Text,
        ) {
            Text(stringResource(R.string.button_cancel))
        }
    }
}

/**
 * Public pages remain usable without credentials; guidance is shown only for a sensitive action.
 */
@Composable
fun SensitiveActionGuidance(
    visible: Boolean,
    onOpenSecuritySettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val guard = rememberDialogButtonGuard()
    MochiDialog(
        visible = visible,
        onDismissRequest = guard.onDismiss(onDismiss),
        title = stringResource(R.string.lock_no_credential_title),
        message = stringResource(R.string.lock_no_credential_message),
        actions =
            persistentListOf(
                guard.action(
                    stringResource(R.string.button_cancel),
                    MochiDialogActionRole.Cancel,
                    onClick = onDismiss,
                ),
                guard.action(
                    stringResource(R.string.lock_open_settings),
                    MochiDialogActionRole.Primary,
                    onClick = onOpenSecuritySettings,
                ),
            ),
    )
}
