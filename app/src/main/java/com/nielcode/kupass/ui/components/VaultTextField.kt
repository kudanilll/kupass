package com.nielcode.kupass.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.icons.KupassIcons
import com.nielcode.kupass.ui.theme.KupassTheme
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiTextFieldDefaults
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme

/** Corner radius shared by vault field cards (detail view and editable fields). */
val VaultFieldCorner = 16.dp

private const val FORM_FIELD_MAX_LINES = 5

/** Shape of vault field cards. */
val VaultFieldShape = MochiRoundedRectangle(VaultFieldCorner)

/**
 * Editable vault field in the Mochi look (filled card, no outline, primary cursor), with the label
 * above the value so the field keeps its name once it holds text. Kupass draws it instead of using
 * MochiTextField, whose clear and show-password buttons have fixed Chinese TalkBack labels.
 */
@Composable
fun VaultTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
    supportingText: String? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = MochiTextFieldDefaults.colors()
    val styles = MochiTheme.textStyles
    val container by
        animateColorAsState(
            targetValue = if (isError) colors.errorContainer else colors.container,
            label = "field_container",
        )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            textStyle = styles.body.copy(color = colors.content),
            cursorBrush = SolidColor(if (isError) colors.error else colors.cursor),
            decorationBox = { innerTextField ->
                Row(
                    modifier =
                        Modifier.clip(VaultFieldShape)
                            .background(container)
                            .padding(start = 16.dp, top = 10.dp, end = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = label,
                            style = styles.footnote,
                            color = if (isError) colors.error else MochiTheme.colorScheme.primary,
                        )
                        Box(
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = styles.body,
                                    color = colors.placeholder,
                                )
                            }
                            innerTextField()
                        }
                    }
                    trailingIcon?.invoke()
                }
            },
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                style = styles.footnote,
                color = if (isError) colors.error else colors.supporting,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
}

/**
 * A text field row for a Mochi list card, drawn like MochiListTextFieldRow (same text, padding, and
 * height). Kupass draws it because that row's clear button has a fixed Chinese TalkBack label and
 * its placeholder sits outside the field. [label] names the field for TalkBack; the card's header
 * shows it on screen.
 */
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MochiListDefaults.colors()
    val style = MochiTheme.textStyles.body
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else FORM_FIELD_MAX_LINES,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        textStyle = style.copy(color = colors.content),
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { innerTextField ->
            Row(
                modifier =
                    Modifier.heightIn(min = MochiListDefaults.RowMinHeight)
                        .padding(
                            start = MochiListDefaults.RowPadding,
                            // A trailing button brings its own touch padding.
                            end = if (trailing != null) 4.dp else MochiListDefaults.RowPadding,
                        ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier.weight(1f)
                            .padding(vertical = MochiListDefaults.RowVerticalPadding),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    // Inside the field, so TalkBack reads it as the field's hint.
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = style,
                            color = MochiTextFieldDefaults.colors().placeholder,
                        )
                    }
                    innerTextField()
                }
                trailing?.invoke()
            }
        },
    )
}

@Preview
@Composable
private fun VaultTextFieldPreview() {
    KupassTheme(dynamicColor = false) {
        Column(
            modifier = Modifier.background(MochiTheme.colorScheme.background).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VaultTextField(
                value = "",
                onValueChange = {},
                label = "Site",
                placeholder = "e.g. GitHub",
            )
            VaultTextField(value = "kudanilll", onValueChange = {}, label = "Username")
            VaultTextField(
                value = "short",
                onValueChange = {},
                label = "Backup password",
                isError = true,
                supportingText = "Use at least 8 characters",
            )
        }
    }
}

/** Keyboard for passwords: no suggestions or autocorrect that could learn the secret. */
val SecretKeyboardOptions =
    KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)

/** Eye icon that shows or hides a password field; TalkBack names what a tap does. */
@Composable
fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MochiIconButton(
        onClick = onToggle,
        modifier = modifier.mergeButtonLabel(),
        style = MochiButtonStyle.Text,
    ) {
        Icon(
            imageVector = if (visible) KupassIcons.Visibility else KupassIcons.VisibilityOff,
            contentDescription =
                stringResource(if (visible) R.string.hide_password else R.string.show_password),
            tint = MochiTextFieldDefaults.colors().icon,
        )
    }
}
