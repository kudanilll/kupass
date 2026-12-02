package com.nielcode.kupass.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.oss.licenses.v2.OssLicensesMenuActivity
import com.google.android.material.color.DynamicColors
import com.nielcode.kupass.App
import com.nielcode.kupass.BuildConfig
import com.nielcode.kupass.R
import com.nielcode.kupass.data.local.prefs.PreferenceManager
import com.nielcode.kupass.security.AppLock
import com.nielcode.kupass.ui.components.BottomFade
import com.nielcode.kupass.ui.components.TopFade
import com.nielcode.kupass.ui.components.pageVerticalScroll
import com.nielcode.kupass.ui.screens.pagerPageInsets
import com.nielcode.kupass.ui.theme.AppearanceSettings
import com.nielcode.kupass.ui.theme.Typography
import com.nielcode.kupass.ui.theme.kupassDarkColorScheme
import com.nielcode.kupass.ui.theme.kupassLightColorScheme
import com.nielcode.kupass.ui.theme.kupassMochiTextStyles
import com.nielcode.kupass.ui.theme.toMochi
import com.nielcode.kupass.update.CheckResult
import com.nielcode.kupass.utils.AppConfig
import com.nielcode.kupass.utils.openUrl
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import ui.feice.mochi.theme.MochiTheme

private const val SECONDS_PER_MINUTE = 60

/**
 * App settings: language, security, autofill, appearance, and about.
 *
 * Spike (UX-21): drawn with mochi-compose list components in the Kupass palette, to judge the
 * library before moving other screens.
 */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    onAllowBackground: () -> Unit = {},
) {
    val context = LocalContext.current
    val settings = rememberSettingsController(context)

    Scaffold(modifier = modifier.fillMaxSize(), contentWindowInsets = pagerPageInsets()) {
        innerPadding ->
        val textStyles = remember { kupassMochiTextStyles() }
        val layoutDirection = LocalLayoutDirection.current
        val statusBar = innerPadding.calculateTopPadding()
        // Kupass sets the system bars itself; Mochi only draws this page.
        MochiTheme(
            colors = MaterialTheme.colorScheme.toMochi(),
            textStyles = textStyles,
            systemBarAppearance = false,
        ) {
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .padding(
                            start = innerPadding.calculateStartPadding(layoutDirection),
                            end = innerPadding.calculateEndPadding(layoutDirection),
                        )
            ) {
                Column(
                    modifier =
                        Modifier.fillMaxSize()
                            .pageVerticalScroll()
                            // Inside the scroll: the content can scroll under the status bar at
                            // the top and above the floating navigation at the bottom.
                            .padding(
                                top = statusBar + 16.dp,
                                bottom = 16.dp + contentPadding.calculateBottomPadding(),
                            )
                ) {
                    GeneralSection(settings)
                    SecuritySection(settings)
                    AutofillSection(
                        onAllowBackground = onAllowBackground,
                        offerToSave = settings.offerToSaveLogins,
                        onOfferToSaveChange = settings::selectOfferToSaveLogins,
                    )
                    AppearanceSection(settings)
                    AboutSection(
                        settings = settings,
                        onOpen = { launch ->
                            // Use the launching activity's bounded allowance for external screens.
                            onAllowBackground()
                            launch(context)
                        },
                    )
                }
                TopFade(statusBar = statusBar, modifier = Modifier.align(Alignment.TopCenter))
                BottomFade(modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

@Composable
private fun rememberSettingsController(context: Context): SettingsController {
    val container = remember(context) { (context.applicationContext as App).container }
    return remember(container) {
        SettingsController(
            context,
            container.preferenceManager,
            container.dynamicColor,
            container.updates::checkNow,
        )
    }
}

/** Current settings values, persisted and applied as soon as they change. */
@Stable
internal class SettingsController(
    private val context: Context,
    private val prefs: PreferenceManager,
    private val appDynamicColor: MutableState<Boolean>,
    private val checkNow: suspend () -> CheckResult,
) {
    var language by mutableIntStateOf(prefs.language)
        private set

    var theme by mutableIntStateOf(prefs.theme)
        private set

    /** Read by the app theme too, so a change recolors the open screens at once. */
    val dynamicColor: Boolean
        get() = appDynamicColor.value

    var autoLockSeconds by mutableIntStateOf(prefs.autoLockSeconds)
        private set

    var excludeLookalike by mutableStateOf(prefs.excludeLookalike)
        private set

    var offerToSaveLogins by mutableStateOf(prefs.offerToSaveLogins)
        private set

    fun selectLanguage(index: Int) {
        if (index == language) return
        prefs.language = index
        language = index
        AppearanceSettings.applyLanguage(context, index)
    }

    fun selectTheme(code: Int) {
        if (code == theme) return
        prefs.theme = code
        theme = code
        AppearanceSettings.applyTheme(context, code)
    }

    fun selectDynamicColor(enabled: Boolean) {
        if (enabled == dynamicColor) return
        prefs.dynamicColor =
            if (enabled) AppConfig.DynamicColors.Code.ENABLE
            else AppConfig.DynamicColors.Code.DISABLE
        appDynamicColor.value = enabled
    }

    fun selectAutoLockSeconds(seconds: Int) {
        prefs.autoLockSeconds = seconds
        autoLockSeconds = seconds
    }

    fun selectExcludeLookalike(enabled: Boolean) {
        if (enabled == excludeLookalike) return
        prefs.excludeLookalike = enabled
        excludeLookalike = enabled
    }

    fun selectOfferToSaveLogins(enabled: Boolean) {
        if (enabled == offerToSaveLogins) return
        prefs.offerToSaveLogins = enabled
        offerToSaveLogins = enabled
    }

    var checkingForUpdates by mutableStateOf(false)
        private set

    /**
     * Asks GitHub for a newer release now. A release it finds opens the update dialog.
     *
     * @return the message to show instead; null when the dialog opens or a check is running.
     */
    suspend fun checkForUpdates(): Int? {
        if (checkingForUpdates) return null
        checkingForUpdates = true
        return try {
            when (checkNow()) {
                is CheckResult.Found -> null
                CheckResult.UpToDate -> R.string.update_check_latest
                CheckResult.Failed -> R.string.update_check_failed
                CheckResult.Unavailable -> R.string.update_check_release_only
            }
        } finally {
            checkingForUpdates = false
        }
    }
}

@Composable
private fun GeneralSection(settings: SettingsController) {
    SettingsSection(title = stringResource(R.string.settings)) {
        SettingsPickerRow(
            title = stringResource(R.string.settings_language_title),
            options = stringArrayResource(R.array.language_list).toList().toImmutableList(),
            selectedIndex = settings.language,
            onSelect = settings::selectLanguage,
        )
    }
}

@Composable
private fun SecuritySection(settings: SettingsController) {
    val options = AppLock.TIMEOUT_OPTIONS_SECONDS
    SettingsSection(title = stringResource(R.string.settings_category_security)) {
        SettingsPickerRow(
            title = stringResource(R.string.settings_auto_lock_title),
            options = options.map { autoLockLabel(it) }.toImmutableList(),
            selectedIndex = options.indexOf(settings.autoLockSeconds).coerceAtLeast(0),
            onSelect = { settings.selectAutoLockSeconds(options[it]) },
        )
        SwitchRow(
            title = stringResource(R.string.settings_exclude_lookalike_title),
            subtitle = stringResource(R.string.settings_exclude_lookalike_summary),
            checked = settings.excludeLookalike,
            onCheckedChange = settings::selectExcludeLookalike,
        )
    }
}

@Composable
private fun AppearanceSection(settings: SettingsController) {
    val dynamicColorSupported = DynamicColors.isDynamicColorAvailable()
    SettingsSection(title = stringResource(R.string.settings_category_appearance)) {
        SettingsPickerRow(
            title = stringResource(R.string.settings_theme_title),
            options = stringArrayResource(R.array.theme_list).toList().toImmutableList(),
            selectedIndex = settings.theme,
            onSelect = settings::selectTheme,
        )
        SwitchRow(
            title = stringResource(R.string.settings_dynamic_colors_title),
            subtitle =
                stringResource(
                    if (dynamicColorSupported) R.string.settings_dynamic_colors_summary
                    else R.string.not_supported
                ),
            checked = dynamicColorSupported && settings.dynamicColor,
            onCheckedChange = settings::selectDynamicColor,
            enabled = dynamicColorSupported,
        )
    }
}

/** @param onOpen starts an external screen; receives the launch action to run. */
@Composable
private fun AboutSection(settings: SettingsController, onOpen: ((Context) -> Unit) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    SettingsSection(title = stringResource(R.string.settings_category_developer)) {
        SettingsRow(
            title = stringResource(R.string.settings_license_title),
            subtitle = stringResource(R.string.settings_license_summary),
            chevron = true,
            onClick = {
                onOpen {
                    OssLicensesMenuActivity.setTheme(
                        kupassLightColorScheme(it, settings.dynamicColor),
                        kupassDarkColorScheme(it, settings.dynamicColor),
                        Typography,
                    )
                    it.startActivity(Intent(it, OssLicensesMenuActivity::class.java))
                }
            },
        )
        SettingsRow(
            title = stringResource(R.string.settings_check_updates),
            subtitle =
                stringResource(
                    if (settings.checkingForUpdates) R.string.settings_check_updates_checking
                    else R.string.settings_check_updates_summary
                ),
            loading = settings.checkingForUpdates,
            onClick = {
                scope.launch {
                    settings.checkForUpdates()?.let {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    }
                }
            },
        )
        SettingsRow(
            title = stringResource(R.string.app_name),
            subtitle = "${installedVersionLabel()} - ${BuildConfig.BUILD_TYPE}",
            chevron = true,
            onClick = { onOpen { openUrl(it, BuildConfig.WEBSITE_URL) } },
        )
    }
}

/** `3.1.0`, or `3.1.0-beta.2` for a beta build, so testers can tell builds apart. */
private fun installedVersionLabel(): String =
    if (BuildConfig.BETA_NUMBER > 0) "${BuildConfig.VERSION_NAME}-beta.${BuildConfig.BETA_NUMBER}"
    else BuildConfig.VERSION_NAME

@Composable
@ReadOnlyComposable
private fun autoLockLabel(seconds: Int): String =
    when {
        seconds == 0 -> stringResource(R.string.auto_lock_immediately)
        seconds < SECONDS_PER_MINUTE ->
            pluralStringResource(R.plurals.auto_lock_seconds, seconds, seconds)
        else -> {
            val minutes = seconds / SECONDS_PER_MINUTE
            pluralStringResource(R.plurals.auto_lock_minutes, minutes, minutes)
        }
    }
