package com.nielcode.kupass.ui.components

import android.view.ViewGroup
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.v2.createComposeRule
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole

/** Fails when a Mochi update renames the overlay class [mochiOverlayOpen] looks for. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MochiOverlayAccessibilityTest {

    @get:Rule val compose = createComposeRule()

    @Test
    fun `a Mochi dialog counts as an open overlay until it is gone`() {
        var visible by mutableStateOf(false)
        lateinit var open: State<Boolean>
        compose.setContent {
            val decor = LocalView.current.rootView as ViewGroup
            open = remember { decor.mochiOverlayOpen() }
            MochiDialog(
                visible = visible,
                onDismissRequest = { visible = false },
                title = "Title",
                actions =
                    persistentListOf(MochiDialogAction("OK", MochiDialogActionRole.Cancel) {}),
            )
        }
        compose.waitForIdle()
        assertFalse(open.value)

        visible = true
        compose.waitForIdle()
        assertTrue(open.value)

        visible = false
        compose.waitForIdle()
        assertFalse(open.value)
    }
}
