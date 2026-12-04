package com.nielcode.kupass.ui.screens.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.components.KupassSearchField
import com.nielcode.kupass.ui.components.TopFadeLength
import com.nielcode.kupass.ui.components.mergeButtonLabel
import com.nielcode.kupass.ui.components.topFadeBrush
import com.nielcode.kupass.ui.icons.KupassIcons
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

private const val SEARCH_KEY = "search"

/**
 * The vault's search bar as a sticky header: it scrolls up with the headline, then stays just below
 * [statusBar] while the rows scroll under it.
 */
internal fun LazyListScope.vaultSearchBar(
    state: TextFieldState,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    listState: LazyListState,
    statusBar: Dp,
) {
    stickyHeader(key = SEARCH_KEY, contentType = "search") {
        VaultSearchBar(state, active, onActiveChange, listState, statusBar)
    }
}

@Composable
private fun VaultSearchBar(
    state: TextFieldState,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    listState: LazyListState,
    statusBar: Dp,
    modifier: Modifier = Modifier,
) {
    val surface = MochiTheme.colorScheme.background
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                // Over the rows in every phase: Compose draws a sticky header on top only once it
                // sticks, but the shift below starts a status bar's height earlier.
                .zIndex(1f)
                // A sticky header sticks at the very top of the list, under the status bar; this
                // moves it down to stop just below. Read at layout and draw time: no recomposition.
                .offset { IntOffset(0, listState.searchBarShift(statusBar.roundToPx())) }
                // The status bar fade, drawn here so it covers the headline and rows but not the
                // search field above it.
                .drawWithCache {
                    val side = ListSide.toPx()
                    val fadeHeight = statusBar.toPx() + TopFadeLength.toPx()
                    val brush = topFadeBrush(surface, fadeHeight)
                    onDrawBehind {
                        val top = listState.searchBarTop(statusBar.roundToPx())
                        translate(left = -side, top = -top) {
                            drawRect(brush, size = Size(size.width + 2 * side, fadeHeight))
                        }
                    }
                }
    ) {
        VaultSearchInput(state, active, onActiveChange)
    }
}

/** The search bar's position in the list as placed: below the status bar once stuck. */
private fun LazyListState.searchBarOffset(): Int? =
    layoutInfo.visibleItemsInfo.firstOrNull { it.key == SEARCH_KEY }?.offset

/** How far the stuck search bar moves down, from the very top to just below the status bar. */
private fun LazyListState.searchBarShift(statusBar: Int): Int =
    (-(searchBarOffset() ?: 0)).coerceIn(0, statusBar)

/** The shifted search bar's top, measured from the top of the screen. */
private fun LazyListState.searchBarTop(statusBar: Int): Float =
    ((searchBarOffset() ?: 0) + statusBar + searchBarShift(statusBar)).toFloat()

@Composable
private fun VaultSearchInput(
    state: TextFieldState,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val closeSearch: () -> Unit = {
        focusManager.clearFocus()
        keyboard?.hide()
    }
    // VaultSearchAction is the clear button: Mochi's own has a fixed Chinese TalkBack label.
    KupassSearchField(
        value = state.text.toString(),
        onValueChange = { state.setTextAndPlaceCursorAtEnd(it) },
        placeholder = stringResource(R.string.search_hint),
        leading = {
            Icon(KupassIcons.Search, contentDescription = null, tint = LocalContentColor.current)
        },
        trailing =
            if (active || state.text.isNotEmpty()) {
                { VaultSearchAction(state = state, onClose = closeSearch) }
            } else null,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { closeSearch() }),
        modifier =
            modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp).onFocusChanged {
                onActiveChange(it.hasFocus)
            },
    )
}

@Composable
private fun VaultSearchAction(
    state: TextFieldState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasText = state.text.isNotEmpty()
    MochiIconButton(
        onClick = { if (hasText) state.clearText() else onClose() },
        modifier = modifier.mergeButtonLabel(),
        style = MochiButtonStyle.Text,
    ) {
        Icon(
            KupassIcons.Close,
            contentDescription =
                stringResource(if (hasText) R.string.search_clear else R.string.search_close),
            tint = LocalContentColor.current,
        )
    }
}
