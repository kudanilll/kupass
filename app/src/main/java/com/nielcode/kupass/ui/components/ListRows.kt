package com.nielcode.kupass.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import kotlinx.collections.immutable.ImmutableList
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.LocalMochiListSupportingTextGap
import ui.feice.mochi.list.MochiListColors
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListLeadingStyle
import ui.feice.mochi.list.MochiListPickerRow
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.theme.MochiTheme

/** Space Mochi puts between a row's title and its title-trailing slot. */
private val TitleTrailingGap = 8.dp

/** A Mochi card of rows under a Kupass section title. */
@Composable
internal fun ListSection(title: String, content: @Composable () -> Unit) {
    SectionHeader(title = title)
    MochiListSection(modifier = Modifier.padding(horizontal = 16.dp), content = content)
}

/**
 * A Mochi row whose title and subtitle wrap at large font sizes. Mochi's own row cuts its title at
 * one line and its subtitle at two, so the text goes in the title-trailing slot after an empty
 * title; Mochi still draws the press highlight and divider and reads it as one button.
 */
@Composable
internal fun ListRow(
    title: String,
    onClick: (() -> Unit)?,
    subtitle: String? = null,
    enabled: Boolean = true,
    chevron: Boolean = false,
    loading: Boolean = false,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MochiListDefaults.colors()
    MochiListRow(
        title = "",
        onClick = onClick,
        enabled = enabled,
        chevron = chevron,
        loading = loading,
        colors = colors,
        leading =
            icon?.let {
                {
                    // Decorative: the title is read instead.
                    Icon(it, contentDescription = null, tint = colors.accent)
                }
            },
        leadingStyle = MochiListLeadingStyle.Symbol,
        trailing = trailing,
        titleTrailing = { RowText(title = title, subtitle = subtitle, colors = colors) },
    )
}

/** A row with a switch; a tap anywhere on the row flips it. */
@Composable
internal fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    ListRow(
        title = title,
        subtitle = subtitle,
        onClick = { onCheckedChange(!checked) },
        enabled = enabled,
        trailing = { MochiSwitch(checked = checked, onCheckedChange = null, enabled = enabled) },
    )
}

/** Mochi's menu picker row, with the title wrapping like [ListRow]'s. */
@Composable
internal fun PickerRow(
    title: String,
    options: ImmutableList<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = MochiListDefaults.colors()
    MochiListPickerRow(
        title = "",
        options = options,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        colors = colors,
        titleTrailing = { RowText(title = title, subtitle = null, colors = colors) },
    )
}

@Composable
private fun RowText(title: String, subtitle: String?, colors: MochiListColors) {
    val styles = MochiTheme.textStyles
    Column(
        // Takes back the gap after the empty title, so the text starts where Mochi's title does.
        modifier =
            Modifier.layout { measurable, constraints ->
                val gap = TitleTrailingGap.roundToPx()
                val placeable = measurable.measure(constraints.offset(horizontal = gap))
                layout((placeable.width - gap).coerceAtLeast(0), placeable.height) {
                    placeable.place(-gap, 0)
                }
            },
        verticalArrangement = Arrangement.spacedBy(LocalMochiListSupportingTextGap.current),
    ) {
        val hasSubtitle = subtitle != null
        Text(
            text = title,
            color = colors.content,
            style = if (hasSubtitle) styles.body.rowTextStyle() else styles.body,
        )
        if (subtitle != null) {
            Text(text = subtitle, color = colors.secondary, style = styles.subhead.rowTextStyle())
        }
    }
}

/** Mochi's own style for a row's title over a subtitle, and for the subtitle. */
private fun TextStyle.rowTextStyle(): TextStyle =
    copy(
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle =
            LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
    )
