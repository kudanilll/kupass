package com.nielcode.kupass.autofill

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.autofill.AutofillManager
import androidx.core.net.toUri

/** What the app's Settings screen needs to show and change the autofill service. */
object AutofillSettings {

    /** True when Kupass is the device's active autofill service. Pass an activity. */
    fun isKupassEnabled(context: Context): Boolean =
        autofillManager(context)?.hasEnabledAutofillServices() == true

    /**
     * Turns autofill off for the user. Works only while Kupass is the active service. Pass an
     * activity.
     */
    fun disable(context: Context) {
        autofillManager(context)?.disableAutofillServices()
    }

    /**
     * After Kupass is force-stopped, Android keeps no autofill service for the user until an app
     * connects to autofill, so asking it whether Kupass is on says no, and turning it off does
     * nothing. isEnabled() connects the calling activity, which sets that service up again.
     */
    private fun autofillManager(context: Context): AutofillManager? =
        context.getSystemService(AutofillManager::class.java)?.apply { isEnabled }

    /** Opens the system picker with Kupass preselected. */
    fun enableIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE)
            .setData("package:${context.packageName}".toUri())

    /**
     * The default browser's page for using Kupass there, or null when there is no default browser
     * or it opens no such page to other apps. Chrome and browsers built on Chromium turn on
     * "Autofill using another service" on theirs. Firefox and browsers built on it fill with Kupass
     * already; their Passwords page turns off their own saving and filling.
     */
    fun browserSettings(context: Context): BrowserSettings? {
        val packageManager = context.packageManager
        val browser =
            packageManager
                .resolveActivity(
                    Intent(Intent.ACTION_VIEW, "https://".toUri())
                        .addCategory(Intent.CATEGORY_BROWSABLE),
                    PackageManager.MATCH_DEFAULT_ONLY,
                )
                ?.activityInfo
                ?.applicationInfo ?: return null
        // With no default browser the chooser resolves instead, and it has neither page.
        return browserPages()
            .map { it.setPackage(browser.packageName) }
            .firstOrNull {
                packageManager.resolveActivity(it, PackageManager.MATCH_DEFAULT_ONLY) != null
            }
            ?.let { BrowserSettings(packageManager.getApplicationLabel(browser).toString(), it) }
    }

    private fun browserPages(): List<Intent> =
        listOf(
            // "Deep link to Chrome settings" in
            // developer.android.com/identity/autofill/autofill-services
            Intent(Intent.ACTION_APPLICATION_PREFERENCES)
                .addCategory(Intent.CATEGORY_DEFAULT)
                .addCategory(Intent.CATEGORY_APP_BROWSER)
                .addCategory(Intent.CATEGORY_PREFERENCE)
        ) + FIREFOX_PASSWORDS.map { Intent(Intent.ACTION_VIEW, it.toUri()) }

    /**
     * Firefox › Settings › Passwords in Firefox, Firefox Beta, and Firefox Nightly, each with its
     * own scheme. shortcut: Firefox's own deep link, not a documented API; if Mozilla drops it,
     * Firefox users lose the button until a new page is found.
     */
    private val FIREFOX_PASSWORDS =
        listOf("fenix", "fenix-beta", "fenix-nightly").map { "$it://settings_logins" }
}

/** The default browser's page for using Kupass there, and the browser's name. */
data class BrowserSettings(val browserName: String, val intent: Intent)
