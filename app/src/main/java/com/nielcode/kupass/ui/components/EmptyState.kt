package com.nielcode.kupass.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.nielcode.kupass.ui.icons.KupassIcons
import com.nielcode.kupass.ui.theme.KupassTheme
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.theme.MochiTheme

/** Centered placeholder for screens with nothing to show: an icon, a title, and an explanation. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    MochiEmptyState(
        title = title,
        message = body,
        modifier = modifier,
        icon = {
            Icon(
                icon,
                contentDescription = null,
                tint = MochiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    KupassTheme(dynamicColor = false) {
        EmptyState(
            icon = KupassIcons.Key,
            title = "Your vault is empty",
            body = "Save your first password. Everything stays encrypted on this device.",
        )
    }
}
