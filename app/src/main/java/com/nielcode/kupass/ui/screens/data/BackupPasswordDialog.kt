package com.nielcode.kupass.ui.screens.data

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.data.backup.BackupCodec
import com.nielcode.kupass.ui.components.PasswordVisibilityToggle
import com.nielcode.kupass.ui.components.SecretKeyboardOptions
import com.nielcode.kupass.ui.components.VaultTextField
import com.nielcode.kupass.ui.components.rememberDialogButtonGuard
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiActivityIndicator
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogActionRole.Cancel
import ui.feice.mochi.basic.MochiDialogActionRole.Primary
import ui.feice.mochi.basic.MochiProgressBar
import ui.feice.mochi.basic.Text
import ui.feice.mochi.theme.MochiTheme

/**
 * Asks for a new backup password before export. [onConfirm] receives a fresh [CharArray]; the
 * receiver owns it and must clear it after use.
 */
@Composable
fun ExportPasswordDialog(onConfirm: (CharArray) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val tooShort = password.length < BackupCodec.MIN_PASSWORD_LENGTH
    val mismatch = confirm.isNotEmpty() && confirm != password

    val guard = rememberDialogButtonGuard()
    MochiDialog(
        visible = true,
        // A button closes the dialog through its own action; this is back or a tap outside.
        onDismissRequest = guard.onDismiss(onDismiss),
        title = stringResource(R.string.backup_export_dialog_title),
        message = stringResource(R.string.backup_export_dialog_message),
        actions =
            persistentListOf(
                guard.action(stringResource(R.string.button_cancel), Cancel, onClick = onDismiss),
                guard.action(
                    stringResource(R.string.button_export),
                    Primary,
                    enabled = !tooShort && confirm == password,
                ) {
                    onConfirm(password.toCharArray())
                },
            ),
    ) {
        PasswordField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.backup_password_label),
            error =
                if (password.isNotEmpty() && tooShort) {
                    pluralStringResource(
                        R.plurals.backup_password_too_short,
                        BackupCodec.MIN_PASSWORD_LENGTH,
                        BackupCodec.MIN_PASSWORD_LENGTH,
                    )
                } else {
                    null
                },
        )
        PasswordField(
            value = confirm,
            onValueChange = { confirm = it },
            label = stringResource(R.string.backup_password_confirm_label),
            error = if (mismatch) stringResource(R.string.backup_password_mismatch) else null,
        )
    }
}

/** Asks for the password of an encrypted backup being imported. */
@Composable
fun ImportPasswordDialog(
    wrongPassword: Boolean,
    onConfirm: (CharArray) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by remember { mutableStateOf("") }

    val guard = rememberDialogButtonGuard()
    MochiDialog(
        visible = true,
        onDismissRequest = guard.onDismiss(onDismiss),
        title = stringResource(R.string.backup_import_dialog_title),
        message = stringResource(R.string.backup_import_dialog_message),
        actions =
            persistentListOf(
                guard.action(stringResource(R.string.button_cancel), Cancel, onClick = onDismiss),
                guard.action(
                    stringResource(R.string.button_import),
                    Primary,
                    enabled = password.isNotEmpty(),
                ) {
                    onConfirm(password.toCharArray())
                },
            ),
    ) {
        PasswordField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.backup_password_label),
            error = if (wrongPassword) stringResource(R.string.backup_wrong_password) else null,
        )
    }
}

/** Blocking progress while PBKDF2 and AES run. Can't be dismissed, to avoid double submits. */
@Composable
fun BackupProgressDialog(
    modifier: Modifier = Modifier,
    operation: BackupOperation? = null,
    progress: BackupViewModel.BackupProgress? = null,
) {
    MochiDialog(
        visible = true,
        onDismissRequest = {},
        modifier = modifier,
        title =
            stringResource(
                when (operation) {
                    BackupOperation.Import -> R.string.backup_import_working
                    BackupOperation.Export -> R.string.backup_export_working
                    null -> R.string.backup_working
                }
            ),
        dismissOnBack = false,
        actions = persistentListOf(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            if (progress != null && progress.total > 0) {
                MochiProgressBar(
                    (progress.current.toFloat() / progress.total.toFloat()).coerceIn(0f, 1f),
                    Modifier.fillMaxWidth(),
                )
                Text(
                    text =
                        pluralStringResource(
                            R.plurals.backup_progress,
                            progress.total,
                            progress.current,
                            progress.total,
                        ),
                    style = MochiTheme.textStyles.footnote.copy(textAlign = TextAlign.Center),
                    color = MochiTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                MochiActivityIndicator(size = 28.dp)
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    VaultTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        keyboardOptions = SecretKeyboardOptions,
        visualTransformation =
            if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        isError = error != null,
        supportingText = error,
        trailingIcon = {
            PasswordVisibilityToggle(visible = visible, onToggle = { visible = !visible })
        },
    )
}
