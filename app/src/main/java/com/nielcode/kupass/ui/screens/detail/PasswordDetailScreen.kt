package com.nielcode.kupass.ui.screens.detail

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nielcode.kupass.R
import com.nielcode.kupass.data.local.db.PasswordEntity
import com.nielcode.kupass.security.SecureClipboard
import com.nielcode.kupass.ui.components.DeletePasswordDialog
import com.nielcode.kupass.ui.components.KupassTitleBar
import com.nielcode.kupass.ui.components.PasswordVisibilityToggle
import com.nielcode.kupass.ui.components.VaultFieldShape
import com.nielcode.kupass.ui.components.mergeButtonLabel
import com.nielcode.kupass.ui.components.pageVerticalScroll
import com.nielcode.kupass.ui.icons.KupassIcons
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiBarIconDropdown
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiTextFieldDefaults
import ui.feice.mochi.basic.Text
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

private const val MASKED_PASSWORD = "••••••••"
private const val FIELD_MAX_LINES = 3

/** One vault entry: copy any field, reveal the password, edit, or delete. */
@Composable
fun PasswordDetailScreen(
    passwordId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PasswordDetailViewModel = viewModel(factory = PasswordDetailViewModel.Factory),
) {
    val context = LocalContext.current
    DisposableEffect(viewModel) { onDispose { viewModel.clearSensitiveState() } }
    val password by viewModel.password.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    var showDeleteDialog by remember { mutableStateOf(false) }
    val deletedText = stringResource(R.string.toast_success_delete)
    val deleteFailedText = stringResource(R.string.toast_failed_delete)

    SideEffect(passwordId) { viewModel.loadPassword(passwordId) }
    SideEffect(deleteState) {
        when (deleteState) {
            DeleteState.Success -> {
                viewModel.resetDeleteState()
                Toast.makeText(context, deletedText, Toast.LENGTH_SHORT).show()
                currentOnNavigateBack()
            }
            DeleteState.Error -> {
                viewModel.resetDeleteState()
                Toast.makeText(context, deleteFailedText, Toast.LENGTH_LONG).show()
            }
            else -> Unit
        }
    }

    val current = password
    if (showDeleteDialog && current != null) {
        DeletePasswordDialog(
            siteName = current.siteName,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deletePassword()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            KupassTitleBar(
                title = stringResource(R.string.password_detail),
                onBack = onNavigateBack,
                actions = {
                    DetailOverflowMenu(
                        onEdit = { current?.let { onNavigateToEdit(it.id) } },
                        onDelete = { showDeleteDialog = true },
                    )
                },
            )
        },
    ) { innerPadding ->
        if (current != null) {
            DetailContent(password = current, modifier = Modifier.padding(innerPadding))
        }
    }
}

/** Single "more" button holding the entry's actions: edit and (destructive) delete. */
@Composable
private fun DetailOverflowMenu(
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val items =
        persistentListOf(
            MochiItem(
                stringResource(R.string.menu_edit),
                icon = { Icon(KupassIcons.Edit, null, tint = it) },
            ),
            MochiItem(
                stringResource(R.string.menu_delete),
                destructive = true,
                icon = { Icon(KupassIcons.Delete, null, tint = it) },
            ),
        )
    MochiBarIconDropdown(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        items = items,
        onItemClick = { index ->
            expanded = false
            if (index == 0) onEdit() else onDelete()
        },
        modifier = modifier,
    ) {
        Icon(
            KupassIcons.MoreVert,
            contentDescription = stringResource(R.string.more_options),
            tint = LocalContentColor.current,
        )
    }
}

@Composable
private fun DetailContent(password: PasswordEntity, modifier: Modifier = Modifier) {
    val clipboard = rememberClipboardCopier()
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp).pageVerticalScroll(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DetailField(
            label = stringResource(R.string.site_or_app_hint),
            value = password.siteName,
            onCopy = { clipboard.copy("Site", password.siteName) },
        )
        OptionalDetailField(
            R.string.username_hint,
            password.username,
            onCopy = { clipboard.copy("Username", password.username) },
        )
        PasswordField(
            password = password.password,
            onCopy = { clipboard.copy("Password", password.password, sensitive = true) },
        )
        OptionalDetailField(
            R.string.url_label,
            password.url,
            onCopy = { clipboard.copy("URL", password.url) },
        )
        OptionalDetailField(
            R.string.notes_label,
            password.notes,
            onCopy = { clipboard.copy("Notes", password.notes) },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Timestamp(labelRes = R.string.created_at, epochMillis = password.createdAt)
        Timestamp(labelRes = R.string.updated_at, epochMillis = password.updatedAt)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** The password, masked until the user reveals it. */
@Composable
private fun PasswordField(password: String, onCopy: () -> Unit, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    DetailField(
        label = stringResource(R.string.password_hint),
        value = if (visible) password else MASKED_PASSWORD,
        onCopy = onCopy,
        modifier = modifier,
    ) {
        PasswordVisibilityToggle(visible = visible, onToggle = { visible = !visible })
    }
}

/** A [DetailField] that is omitted when [value] is blank. */
@Composable
private fun OptionalDetailField(
    labelRes: Int,
    value: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (value.isNotBlank()) {
        DetailField(
            label = stringResource(labelRes),
            value = value,
            onCopy = onCopy,
            modifier = modifier,
        )
    }
}

@Composable
private fun Timestamp(labelRes: Int, epochMillis: Long, modifier: Modifier = Modifier) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    Text(
        text = "${stringResource(labelRes)}: ${dateFormat.format(Date(epochMillis))}",
        style = MochiTheme.textStyles.footnote,
        color = MochiTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** A labeled value with a copy button and an optional extra action before it. */
@Composable
private fun DetailField(
    label: String,
    value: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val styles = MochiTheme.textStyles
    val colors = MochiTheme.colorScheme
    // The same card as VaultTextField, so the editor looks like this page made editable.
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(MochiTextFieldDefaults.colors().container, VaultFieldShape)
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(start = 16.dp, top = 10.dp, end = 4.dp, bottom = 4.dp)
        ) {
            Text(text = label, style = styles.footnote, color = colors.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = value,
                    style = styles.body,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = FIELD_MAX_LINES,
                    overflow = TextOverflow.Ellipsis,
                )
                trailingAction?.invoke()
                MochiIconButton(
                    onClick = onCopy,
                    modifier = Modifier.mergeButtonLabel(),
                    style = MochiButtonStyle.Text,
                ) {
                    Icon(
                        KupassIcons.ContentCopy,
                        contentDescription = stringResource(R.string.copy_value, label),
                        tint = MochiTextFieldDefaults.colors().icon,
                    )
                }
            }
        }
    }
}

/** Copies vault values and confirms with a toast; sensitive values auto-clear. */
private class ClipboardCopier(private val context: Context, private val copiedText: String) {
    fun copy(label: String, text: String, sensitive: Boolean = false) {
        SecureClipboard.copy(context, label, text, sensitive = sensitive)
        Toast.makeText(context, copiedText, Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun rememberClipboardCopier(): ClipboardCopier {
    val context = LocalContext.current
    val copiedText = stringResource(R.string.copied)
    return remember(context, copiedText) { ClipboardCopier(context, copiedText) }
}
