package com.nielcode.kupass.ui.components

import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.core.view.children

/**
 * Mochi's buttons keep their label on a child node. Merging gives TalkBack and tests one button
 * node with its label and enabled state.
 */
internal fun Modifier.mergeButtonLabel(): Modifier = semantics(mergeDescendants = true) {}

// shortcut: Mochi's private overlay class, matched by name; MochiOverlayAccessibilityTest fails if
// a Mochi update renames it, and then TalkBack can reach the page behind its overlays again.
internal const val MOCHI_OVERLAY_CLASS = "ui.feice.mochi.overlay.OverlayFrame"

/**
 * True while a Mochi dialog, menu, popover, or sheet is attached to this decor view. Mochi draws
 * them as views added to the decor view instead of in their own window, so TalkBack can still
 * reach, and press, the page behind them; the app hides the page's semantics while this is true, as
 * a dialog window would. MochiToast uses the same overlay but is not modal: Kupass shows platform
 * toasts instead.
 */
internal fun ViewGroup.mochiOverlayOpen(): State<Boolean> {
    val open = mutableStateOf(hasMochiOverlay(except = null))
    setOnHierarchyChangeListener(
        object : ViewGroup.OnHierarchyChangeListener {
            override fun onChildViewAdded(parent: View, child: View) {
                open.value = hasMochiOverlay(except = null)
            }

            override fun onChildViewRemoved(parent: View, child: View) {
                open.value = hasMochiOverlay(except = child)
            }
        }
    )
    return open
}

private fun ViewGroup.hasMochiOverlay(except: View?): Boolean = children.any {
    it !== except && it.javaClass.name == MOCHI_OVERLAY_CLASS
}
