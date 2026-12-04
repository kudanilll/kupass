package com.nielcode.kupass.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nielcode.kupass.R
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole

/** Confirmation before a vault entry is deleted, so a swipe or tap can't destroy it by accident. */
@Composable
fun DeletePasswordDialog(
    siteName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MochiDialog(
        visible = true,
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = stringResource(R.string.dialog_title_delete),
        message = "${stringResource(R.string.dialog_message_delete)} \"$siteName\"?",
        actions =
            persistentListOf(
                MochiDialogAction(
                    stringResource(R.string.button_cancel),
                    MochiDialogActionRole.Cancel,
                    onClick = onDismiss,
                ),
                MochiDialogAction(
                    stringResource(R.string.button_delete),
                    MochiDialogActionRole.Destructive,
                    onClick = onConfirm,
                ),
            ),
    )
}
