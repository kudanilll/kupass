package com.nielcode.kupass.ui.screens

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.core.app.ApplicationProvider
import com.nielcode.kupass.R
import com.nielcode.kupass.security.EntryAuthenticationViewModel
import com.nielcode.kupass.testing.RecordingBiometricPromptShadow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Compose test uses Espresso, whose current SDK support ends at 35.
// Share the native-graphics sandbox with activity tests; two font ZIP mounts fail on Windows.
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xxhdpi",
    shadows = [RecordingBiometricPromptShadow::class],
    instrumentedPackages = ["androidx.biometric"],
)
class EntryDestinationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `restored sensitive destination cannot create its ViewModel or compose secrets before auth`() {
        val auth = EntryAuthenticationViewModel({ 30_000L }, { 1_000L })
        auth.setDestination("restored-entry", 42L)
        auth.onForeground(true)
        var creations = 0
        val factory = viewModelFactory {
            initializer {
                creations++
                SecretProbeViewModel()
            }
        }
        compose.setContent {
            MaterialTheme {
                AccountDestination(
                    entryId = "restored-entry",
                    accountId = 42L,
                    authentication = auth,
                    onOpenSecuritySettings = {},
                    onCancel = {},
                ) {
                    viewModel<SecretProbeViewModel>(factory = factory)
                    Text("synthetic-secret-content")
                }
            }
        }
        compose.onNodeWithText("synthetic-secret-content").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(0, creations)
            val failed = requireNotNull(auth.beginNativePrompt())
            auth.nativeResult(failed.token, false)
        }
        compose.onNodeWithText("synthetic-secret-content").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(0, creations)
            auth.request(
                EntryAuthenticationViewModel.Action.UnlockDestination,
                "restored-entry",
                42L,
            )
            val success = requireNotNull(auth.beginNativePrompt())
            auth.nativeResult(success.token, true)
        }
        compose.onNodeWithText("synthetic-secret-content").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(1, creations)
            auth.revoke()
        }
        compose.onNodeWithText("synthetic-secret-content").assertDoesNotExist()
    }

    @Test
    fun `popped page keeps its content while it slides out, and a locked one stays locked`() {
        val auth = EntryAuthenticationViewModel({ 30_000L }, { 1_000L })
        auth.setDestination("account-entry", 42L)
        auth.onForeground(true)
        var leaving by mutableStateOf(false)
        compose.setContent {
            MaterialTheme {
                AccountDestination(
                    entryId = "account-entry",
                    accountId = 42L,
                    authentication = auth,
                    onOpenSecuritySettings = {},
                    onCancel = {},
                    leaving = leaving,
                ) {
                    Text("synthetic-secret-content")
                }
            }
        }
        compose.runOnIdle {
            auth.request(
                EntryAuthenticationViewModel.Action.UnlockDestination,
                "account-entry",
                42L,
            )
            val success = requireNotNull(auth.beginNativePrompt())
            auth.nativeResult(success.token, true)
        }
        compose.onNodeWithText("synthetic-secret-content").assertIsDisplayed()

        // Going back: the entry leaves the stack and loses its grant in the same step.
        compose.runOnIdle {
            leaving = true
            auth.setDestination("home", null)
        }
        compose.onNodeWithText("synthetic-secret-content").assertIsDisplayed()
        compose.onNodeWithText(unlockLabel()).assertDoesNotExist()

        // Locked before the pop: the outgoing page stays on the lock screen.
        compose.runOnIdle { leaving = false }
        compose.onNodeWithText("synthetic-secret-content").assertDoesNotExist()
        compose.runOnIdle { leaving = true }
        compose.onNodeWithText("synthetic-secret-content").assertDoesNotExist()
    }

    private fun unlockLabel(): String =
        ApplicationProvider.getApplicationContext<Context>().getString(R.string.lock_button_unlock)

    private class SecretProbeViewModel : ViewModel()
}
