package com.nielcode.kupass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiTextFieldDefaults
import ui.feice.mochi.basic.Text
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

private const val SELECTION_ALPHA = 0.3f

/**
 * Single-line search field in the MochiTextField look. Kupass draws it itself because
 * MochiTextField puts its placeholder outside the text field, so TalkBack announced an unnamed edit
 * box. Here the placeholder sits in the decoration box and names the field.
 */
@Composable
fun KupassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MochiTextFieldDefaults.colors()
    // Mochi's fill is translucent; flattened onto the page so rows scrolling under it stay hidden.
    val container = colors.container.compositeOver(MochiTheme.colorScheme.background)
    CompositionLocalProvider(
        LocalTextSelectionColors provides rememberSelectionColors(colors.cursor)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            singleLine = true,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            textStyle = MochiTheme.textStyles.body.copy(color = colors.content),
            cursorBrush = SolidColor(colors.cursor),
            decorationBox = { innerTextField ->
                Row(
                    modifier =
                        Modifier.background(container, MochiTextFieldDefaults.Shape)
                            .heightIn(min = MochiTextFieldDefaults.Height)
                            .padding(
                                start =
                                    if (leading != null) MochiTextFieldDefaults.LeadingIconInset
                                    else MochiTextFieldDefaults.HorizontalPadding,
                                end =
                                    if (trailing != null) MochiTextFieldDefaults.TrailingInset
                                    else MochiTextFieldDefaults.HorizontalPadding,
                            ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leading != null) {
                        CompositionLocalProvider(LocalContentColor provides colors.icon) {
                            leading()
                        }
                        Spacer(Modifier.width(10.dp))
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MochiTheme.textStyles.body,
                                color = colors.placeholder,
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                    if (trailing != null) {
                        CompositionLocalProvider(LocalContentColor provides colors.icon) {
                            trailing()
                        }
                    }
                }
            },
        )
    }
}

/** Selection highlight and handles in the field's cursor color, as MochiTextField draws them. */
@Composable
private fun rememberSelectionColors(color: Color): TextSelectionColors =
    remember(color) {
        TextSelectionColors(
            handleColor = color,
            backgroundColor = color.copy(alpha = SELECTION_ALPHA),
        )
    }
