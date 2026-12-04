package com.nielcode.kupass.ui.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import ui.feice.mochi.basic.MochiBadge
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.theme.MochiTheme

internal val AvatarSize = 40.dp

/** The size SiteIconRepository decodes site icons for. */
private val SiteIconSize = 28.dp

/**
 * A vault row in a Mochi list card: the site icon (or the site's initial), title, and subtitle. A
 * site with several accounts shows their count and opens its own page.
 */
@Composable
fun PasswordListItem(
    title: String,
    subtitle: String,
    fallbackChar: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageBitmap? = null,
    accountCount: Int? = null,
) {
    MochiListRow(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        modifier = modifier,
        leading = { SiteAvatar(icon, fallbackChar) },
        leadingSize = AvatarSize,
        chevron = accountCount != null,
        trailing =
            accountCount?.let { count ->
                {
                    val countDescription =
                        pluralStringResource(R.plurals.vault_group_accounts, count, count)
                    MochiBadge(
                        text = count.toString(),
                        // A count, not an alert: Mochi's default badge is red.
                        color = MochiTheme.colorScheme.secondaryContainer,
                        contentColor = MochiTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.semantics { contentDescription = countDescription },
                    )
                }
            },
    )
}

/** The site icon as it is, or the site's initial in a circle when there is no icon. */
@Composable
private fun SiteAvatar(icon: ImageBitmap?, fallbackChar: String) {
    val colors = MochiTheme.colorScheme
    Box(
        modifier =
            if (icon != null) Modifier.fillMaxSize()
            else Modifier.fillMaxSize().clip(CircleShape).background(colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            // Decorative: the title next to it names the site.
            Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(SiteIconSize))
        } else {
            Text(
                text = fallbackChar.uppercase(),
                style = MochiTheme.textStyles.titleMedium,
                color = colors.onPrimaryContainer,
            )
        }
    }
}
