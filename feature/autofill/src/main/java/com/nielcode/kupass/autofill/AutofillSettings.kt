package com.nielcode.kupass.autofill

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.autofill.AutofillManager
import androidx.core.net.toUri

/** What the app's Settings screen needs to show and change the autofill service. */
object AutofillSettings {

    /** True when Kupass is the device's active autofill service. */
    fun isKupassEnabled(context: Context): Boolean =
        context.getSystemService(AutofillManager::class.java)?.hasEnabledAutofillServices() == true

    /** Turns autofill off for the user. Works only while Kupass is the active service. */
    fun disable(context: Context) {
        context.getSystemService(AutofillManager::class.java)?.disableAutofillServices()
    }

    /** Opens the system picker with Kupass preselected. */
    fun enableIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE)
            .setData("package:${context.packageName}".toUri())

    /**
     * The default browser's autofill settings, where Chrome and browsers built on it turn on
     * "Autofill using another service". Null when there is no default browser or it has no such
     * page: Firefox, for one, uses the Android autofill service without a switch.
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
        // "Deep link to Chrome settings" in
        // developer.android.com/identity/autofill/autofill-services
        val intent =
            Intent(Intent.ACTION_APPLICATION_PREFERENCES)
                .addCategory(Intent.CATEGORY_DEFAULT)
                .addCategory(Intent.CATEGORY_APP_BROWSER)
                .addCategory(Intent.CATEGORY_PREFERENCE)
                .setPackage(browser.packageName)
        // With no default browser the chooser resolves instead, and it has no such page.
        return packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.let {
            BrowserSettings(packageManager.getApplicationLabel(browser).toString(), intent)
        }
    }
}

/** A browser's autofill settings page and the browser's name. */
data class BrowserSettings(val browserName: String, val intent: Intent)
