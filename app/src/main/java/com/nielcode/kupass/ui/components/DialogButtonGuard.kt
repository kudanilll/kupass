package com.nielcode.kupass.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole

/**
 * MochiDialog runs its onDismissRequest after every button as well, so a button that moves the
 * dialog to its next step would also close it. Buttons made by [action] mark the press, and
 * [onDismiss] then runs the dismiss only for back or a tap outside.
 */
internal class DialogButtonGuard {
    private var pressed = false

    fun action(
        label: String,
        role: MochiDialogActionRole = MochiDialogActionRole.Default,
        enabled: Boolean = true,
        onClick: () -> Unit,
    ): MochiDialogAction =
        MochiDialogAction(label, role, enabled) {
            pressed = true
            onClick()
        }

    fun onDismiss(dismiss: () -> Unit): () -> Unit = {
        if (pressed) pressed = false else dismiss()
    }
}

@Composable
internal fun rememberDialogButtonGuard(): DialogButtonGuard = remember { DialogButtonGuard() }
