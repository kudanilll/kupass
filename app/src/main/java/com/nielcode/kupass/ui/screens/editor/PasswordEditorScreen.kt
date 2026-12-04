package com.nielcode.kupass.ui.screens.editor

import android.widget.Toast
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nielcode.kupass.App
import com.nielcode.kupass.R
import com.nielcode.kupass.data.local.db.PasswordEntity
import com.nielcode.kupass.security.PasswordGenerator
import com.nielcode.kupass.ui.components.FormTextField
import com.nielcode.kupass.ui.components.KupassPage
import com.nielcode.kupass.ui.components.PasswordVisibilityToggle
import com.nielcode.kupass.ui.components.SecretKeyboardOptions
import com.nielcode.kupass.ui.components.mergeButtonLabel
import com.nielcode.kupass.ui.icons.KupassIcons
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.MochiListButton
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

private const val URL_PLACEHOLDER = "https://..."

private val NextFieldKeyboard = KeyboardOptions(imeAction = ImeAction.Next)
private val UsernameKeyboard =
    KeyboardOptions(
        keyboardType = KeyboardType.Email,
        autoCorrectEnabled = false,
        imeAction = ImeAction.Next,
    )
private val UrlKeyboard =
    KeyboardOptions(
        keyboardType = KeyboardType.Uri,
        autoCorrectEnabled = false,
        imeAction = ImeAction.Next,
    )

/**
 * Creates a password entry, or edits one when [passwordId] is positive.
 *
 * The form lives in plain `remember` state on purpose: `rememberSaveable` would put the password
 * into the saved instance state.
 */
@Composable
fun PasswordEditorScreen(
    passwordId: Long,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PasswordEditorViewModel =
        viewModel(factory = PasswordEditorViewModel.factory(passwordId)),
) {
    val isEditMode = passwordId > 0
    val context = LocalContext.current
    val container = remember(context) { (context.applicationContext as? App)?.container }
    val excludeLookalike = container?.preferenceManager?.excludeLookalike ?: false
    val form = remember { EditorFormState() }
    val existingPassword by viewModel.existingPassword.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val loadFailed by viewModel.loadFailed.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) { onDispose { viewModel.clearSensitiveState() } }
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val saveFailedText = stringResource(R.string.toast_failed_save)

    SideEffect(passwordId) { if (isEditMode) viewModel.loadPassword(passwordId) }
    SideEffect(existingPassword) { existingPassword?.let(form::prefillOnce) }
    HandleSaveState(
        saveState = saveState,
        saveFailedText = saveFailedText,
        onSuccess = currentOnNavigateBack,
        onReset = viewModel::resetSaveState,
    )

    KupassPage(
        title =
            stringResource(
                if (isEditMode) R.string.edit_password else R.string.create_new_password
            ),
        onBack = onNavigateBack,
        modifier = modifier,
        actions = {
            SaveButton(
                enabled =
                    form.isValid &&
                        saveState !is SaveState.Saving &&
                        (!isEditMode || existingPassword != null),
                onClick = { viewModel.save(form) },
            )
        },
    ) {
        if (loadFailed) {
            Text(
                text = stringResource(R.string.editor_load_failed),
                style = MochiTheme.textStyles.body,
                color = MochiTheme.colorScheme.onSurface,
            )
        } else {
            EditorForm(form = form, excludeLookalike = excludeLookalike)
        }
    }
}

@Composable
private fun HandleSaveState(
    saveState: SaveState,
    saveFailedText: String,
    onSuccess: () -> Unit,
    onReset: () -> Unit,
) {
    val context = LocalContext.current
    SideEffect(saveState) {
        when (saveState) {
            SaveState.Success -> {
                onReset()
                onSuccess()
            }

            SaveState.Error -> {
                Toast.makeText(context, saveFailedText, Toast.LENGTH_LONG).show()
                onReset()
            }

            else -> Unit
        }
    }
}

/** Editable fields of the password form. */
@Stable
private class EditorFormState {
    var siteName by mutableStateOf("")
    var username by mutableStateOf("")
    var password by mutableStateOf("")
    var url by mutableStateOf("")
    var notes by mutableStateOf("")
    var passwordVisible by mutableStateOf(false)
    var confirmReplace by mutableStateOf(false)
    private var prefilled = false

    val isValid: Boolean
        get() = siteName.isNotBlank() && password.isNotEmpty()

    /** Fills a new password and shows it, so the user sees what was generated. */
    fun generatePassword(excludeLookalike: Boolean) {
        password = PasswordGenerator.generate(excludeLookalike = excludeLookalike)
        passwordVisible = true
    }

    /** Copies [entry] into the form once, so later reloads never overwrite the user's edits. */
    fun prefillOnce(entry: PasswordEntity) {
        if (prefilled) return
        siteName = entry.siteName
        username = entry.username
        password = entry.password
        url = entry.url
        notes = entry.notes
        prefilled = true
    }
}

private fun PasswordEditorViewModel.save(form: EditorFormState) =
    savePassword(
        siteName = form.siteName,
        username = form.username,
        password = form.password,
        url = form.url,
        notes = form.notes,
    )

@Composable
private fun SaveButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MochiBarIconButton(
        onClick = onClick,
        modifier = modifier.mergeButtonLabel(),
        enabled = enabled,
    ) {
        Icon(
            KupassIcons.Check,
            contentDescription = stringResource(R.string.button_save),
            tint = LocalContentColor.current,
        )
    }
}

/** One Mochi card per field, under the field's name, like the detail page. */
@Composable
private fun ColumnScope.EditorForm(form: EditorFormState, excludeLookalike: Boolean) {
    MochiListSection(header = stringResource(R.string.site_or_app_hint)) {
        FormTextField(
            value = form.siteName,
            onValueChange = { form.siteName = it },
            label = stringResource(R.string.site_or_app_hint),
            placeholder = stringResource(R.string.site_placeholder),
            keyboardOptions = NextFieldKeyboard,
        )
    }
    MochiListSection(header = stringResource(R.string.username_hint)) {
        FormTextField(
            value = form.username,
            onValueChange = { form.username = it },
            label = stringResource(R.string.username_hint),
            keyboardOptions = UsernameKeyboard,
        )
    }
    PasswordSection(form = form, excludeLookalike = excludeLookalike)
    MochiListSection(header = stringResource(R.string.url_label)) {
        FormTextField(
            value = form.url,
            onValueChange = { form.url = it },
            label = stringResource(R.string.url_label),
            placeholder = URL_PLACEHOLDER,
            keyboardOptions = UrlKeyboard,
        )
    }
    MochiListSection(header = stringResource(R.string.note_hint)) {
        FormTextField(
            value = form.notes,
            onValueChange = { form.notes = it },
            label = stringResource(R.string.note_hint),
            singleLine = false,
        )
    }
    // Mochi shows the dialog in a view of its own; it adds nothing to this column.
    ReplacePasswordConfirmDialog(
        visible = form.confirmReplace,
        onDismiss = { form.confirmReplace = false },
        onConfirm = { form.generatePassword(excludeLookalike) },
    )
}

/** The password with an eye button that reveals it, and the generator. */
@Composable
private fun PasswordSection(
    form: EditorFormState,
    excludeLookalike: Boolean,
    modifier: Modifier = Modifier,
) {
    MochiListSection(modifier = modifier, header = stringResource(R.string.password_hint)) {
        FormTextField(
            value = form.password,
            onValueChange = { form.password = it },
            label = stringResource(R.string.password_hint),
            visualTransformation =
                if (form.passwordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
            keyboardOptions = SecretKeyboardOptions,
            trailing = {
                PasswordVisibilityToggle(
                    visible = form.passwordVisible,
                    onToggle = { form.passwordVisible = !form.passwordVisible },
                )
            },
        )
        MochiListButton(
            text = stringResource(R.string.generate_password),
            onClick = {
                if (form.password.isBlank()) form.generatePassword(excludeLookalike)
                else form.confirmReplace = true
            },
        )
    }
}

/** Mochi runs [onDismiss] after either button, so [onConfirm] only has to replace the password. */
@Composable
private fun ReplacePasswordConfirmDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MochiDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.dialog_replace_password_title),
        message = stringResource(R.string.dialog_replace_password_message),
        modifier = modifier,
        actions =
            persistentListOf(
                MochiDialogAction(
                    stringResource(R.string.button_cancel),
                    MochiDialogActionRole.Cancel,
                    onClick = {},
                ),
                MochiDialogAction(
                    stringResource(R.string.button_replace),
                    MochiDialogActionRole.Primary,
                    onClick = onConfirm,
                ),
            ),
    )
}
