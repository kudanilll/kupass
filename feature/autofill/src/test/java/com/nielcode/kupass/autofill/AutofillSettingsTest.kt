package com.nielcode.kupass.autofill

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.provider.Settings
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class AutofillSettingsTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `enable intent asks the system to pick Kupass`() {
        val intent = AutofillSettings.enableIntent(context)

        assertEquals(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE, intent.action)
        assertEquals("package:${context.packageName}", intent.dataString)
    }

    @Test
    fun `browser settings open the default browser's own autofill page`() {
        defaultBrowser(CHROME)
        settingsPage(CHROME)

        val settings = requireNotNull(AutofillSettings.browserSettings(context))

        assertEquals("Chrome", settings.browserName)
        assertEquals(Intent.ACTION_APPLICATION_PREFERENCES, settings.intent.action)
        assertEquals(CHROME, settings.intent.`package`)
    }

    @Test
    fun `Firefox opens its Passwords page`() {
        defaultBrowser(FIREFOX)
        passwordsPage(FIREFOX)

        val settings = requireNotNull(AutofillSettings.browserSettings(context))

        assertEquals("Firefox", settings.browserName)
        assertEquals(Intent.ACTION_VIEW, settings.intent.action)
        assertEquals("fenix://settings_logins", settings.intent.dataString)
        assertEquals(FIREFOX, settings.intent.`package`)
    }

    @Test
    fun `Firefox Beta opens its Passwords page under its own scheme`() {
        defaultBrowser(FIREFOX_BETA)
        passwordsPage(FIREFOX_BETA, "fenix-beta://settings_logins")

        val settings = requireNotNull(AutofillSettings.browserSettings(context))

        assertEquals("fenix-beta://settings_logins", settings.intent.dataString)
        assertEquals(FIREFOX_BETA, settings.intent.`package`)
    }

    @Test
    fun `a browser with both pages opens its autofill page`() {
        defaultBrowser(CHROME)
        passwordsPage(CHROME)
        settingsPage(CHROME)

        val settings = requireNotNull(AutofillSettings.browserSettings(context))

        assertEquals(Intent.ACTION_APPLICATION_PREFERENCES, settings.intent.action)
    }

    @Test
    fun `no button for a browser that opens neither page`() {
        defaultBrowser(OTHER)

        assertNull(AutofillSettings.browserSettings(context))
    }

    @Test
    fun `another browser's page does not count`() {
        defaultBrowser(OTHER)
        settingsPage(CHROME)
        passwordsPage(FIREFOX)

        assertNull(AutofillSettings.browserSettings(context))
    }

    @Test
    fun `no button without a browser`() {
        assertNull(AutofillSettings.browserSettings(context))
    }

    private fun defaultBrowser(packageName: String) {
        shadowOf(context.packageManager)
            .addResolveInfoForIntent(
                Intent(Intent.ACTION_VIEW, "https://".toUri())
                    .addCategory(Intent.CATEGORY_BROWSABLE),
                resolveInfo(packageName),
            )
    }

    private fun settingsPage(packageName: String) {
        shadowOf(context.packageManager)
            .addResolveInfoForIntent(
                Intent(Intent.ACTION_APPLICATION_PREFERENCES)
                    .addCategory(Intent.CATEGORY_DEFAULT)
                    .addCategory(Intent.CATEGORY_APP_BROWSER)
                    .addCategory(Intent.CATEGORY_PREFERENCE)
                    .setPackage(packageName),
                resolveInfo(packageName),
            )
    }

    private fun passwordsPage(packageName: String, page: String = "fenix://settings_logins") {
        shadowOf(context.packageManager)
            .addResolveInfoForIntent(
                Intent(Intent.ACTION_VIEW, page.toUri()).setPackage(packageName),
                resolveInfo(packageName),
            )
    }

    private fun resolveInfo(packageName: String) =
        ResolveInfo().apply {
            activityInfo =
                ActivityInfo().apply {
                    this.packageName = packageName
                    name = "$packageName.Main"
                    applicationInfo =
                        ApplicationInfo().apply {
                            this.packageName = packageName
                            nonLocalizedLabel = LABELS.getValue(packageName)
                        }
                }
        }

    private companion object {
        const val CHROME = "com.android.chrome"
        const val FIREFOX = "org.mozilla.firefox"
        const val FIREFOX_BETA = "org.mozilla.firefox_beta"
        const val OTHER = "com.example.browser"
        val LABELS =
            mapOf(
                CHROME to "Chrome",
                FIREFOX to "Firefox",
                FIREFOX_BETA to "Firefox Beta",
                OTHER to "Other",
            )
    }
}
