package com.nielcode.kupass.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.icons.KupassIcons
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

/**
 * Mochi's compact title bar for a pushed page, with a back button and optional actions. It reserves
 * the status bar itself. The page's content starts below it, so it draws no background or scroll
 * fade of its own.
 */
@Composable
fun KupassTitleBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    MochiTitleBar(
        title = title,
        modifier = modifier,
        navigationIcon = { BackButton(onBack) },
        actions = actions,
        background = MochiTheme.colorScheme.background,
        backgroundProgress = { 0f },
    )
}

/** Mochi's bar button with an arrow; MochiBackButton's own TalkBack label is fixed in Chinese. */
@Composable
private fun BackButton(onClick: () -> Unit) {
    MochiBarIconButton(onClick = onClick, modifier = Modifier.mergeButtonLabel()) {
        Icon(
            KupassIcons.ArrowBack,
            contentDescription = stringResource(R.string.navigate_back),
            tint = LocalContentColor.current,
        )
    }
}
