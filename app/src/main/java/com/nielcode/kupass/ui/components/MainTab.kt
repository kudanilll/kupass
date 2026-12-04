package com.nielcode.kupass.ui.components

import androidx.annotation.StringRes
import com.nielcode.kupass.R

/** Top-level pages of the home pager, in page order, with their mochi-icons (Ionicons) names. */
enum class MainTab(@StringRes val title: Int, val icon: String) {
    Home(R.string.nav_home, "lock-closed"),
    Data(R.string.nav_data, "server"),
    Settings(R.string.nav_settings, "settings"),
}
