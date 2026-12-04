package com.nielcode.kupass.ui.screens.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.data.local.db.PasswordEntity
import com.nielcode.kupass.data.repository.filterByQuery
import com.nielcode.kupass.data.siteicon.SiteIcons
import com.nielcode.kupass.data.siteicon.siteDomainOf
import com.nielcode.kupass.ui.components.BottomFade
import com.nielcode.kupass.ui.components.EmptyState
import com.nielcode.kupass.ui.components.KupassSearchField
import com.nielcode.kupass.ui.components.mergeButtonLabel
import com.nielcode.kupass.ui.components.stretchWhenContentFits
import com.nielcode.kupass.ui.icons.KupassIcons
import com.nielcode.kupass.ui.screens.home.VaultGroup
import com.nielcode.kupass.ui.screens.home.groupVault
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.mochiListSection
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

private const val EMPTY_STATE_HEIGHT_FRACTION = 0.7f

/**
 * A shared list for site rows on Home and individual accounts on a site's page.
 *
 * @param search the search field's state, or null for a list without a search bar.
 * @param siteIcons icon loader, or null when site icons are turned off.
 * @param loading true while the vault is still being read; shows placeholder rows, not the empty
 *   state.
 */
@Composable
fun VaultList(
    passwords: List<PasswordEntity>,
    searchActive: Boolean,
    onSearchActiveChange: (Boolean) -> Unit,
    onItemClick: (PasswordEntity) -> Unit,
    onDeleteItem: (PasswordEntity) -> Unit,
    modifier: Modifier = Modifier,
    search: TextFieldState? = null,
    loading: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    siteIcons: SiteIcons? = null,
    onGroupClick: ((Long) -> Unit)? = null,
    showHeadline: Boolean = true,
    visibleGroups: List<VaultGroup> = emptyList(),
    filteredPasswords: List<PasswordEntity> = passwords,
) {
    val query = search?.text?.toString().orEmpty()
    val matching =
        remember(passwords, query, filteredPasswords) {
            if (filteredPasswords !== passwords || query.isEmpty()) filteredPasswords
            else passwords.filterByQuery(query)
        }
    val activeGroups =
        remember(passwords, visibleGroups) {
            if (visibleGroups.isNotEmpty() || passwords.isEmpty()) visibleGroups
            else groupVault(passwords)
        }
    val listState = rememberLazyListState()
    val scrolls = listState.canScrollForward || listState.canScrollBackward
    val overscroll = rememberOverscrollEffect()
    LaunchedEffect(searchActive) {
        if (searchActive) listState.animateScrollToItem(0)
    }
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().stretchWhenContentFits(scrolls),
            state = listState,
            userScrollEnabled = scrolls,
            overscrollEffect = if (scrolls) overscroll else null,
            // Sides for the Mochi card; the headline and search bar line up with it.
            contentPadding =
                PaddingValues(16.dp, 0.dp, 16.dp, contentPadding.calculateBottomPadding()),
        ) {
            item(key = "headline", contentType = "headline") {
                VaultHeadline(showHeadline && !searchActive)
            }
            if (search != null)
                stickyHeader(key = "search", contentType = "search") {
                    VaultSearchBar(
                        state = search,
                        active = searchActive,
                        onActiveChange = onSearchActiveChange,
                    )
                }
            if (loading) {
                item(key = "loading", contentType = "loading") { VaultListSkeleton() }
            } else if (matching.isEmpty()) {
                item(key = "empty", contentType = "empty") {
                    VaultEmptyState(
                        query = query,
                        accountList = !showHeadline,
                        modifier = Modifier.fillParentMaxHeight(EMPTY_STATE_HEIGHT_FRACTION),
                    )
                }
            } else if (onGroupClick != null) {
                groupRows(activeGroups, onGroupClick, onItemClick, onDeleteItem, siteIcons)
            } else {
                accountRows(matching, onItemClick, onDeleteItem, siteIcons, !showHeadline)
            }
        }
        if (showHeadline) BottomFade(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun VaultHeadline(visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(tween(220)) + fadeIn(tween(220)),
        exit = shrinkVertically(tween(220)) + fadeOut(tween(220)),
    ) {
        Text(
            text = stringResource(R.string.headline),
            style = MochiTheme.textStyles.displaySmall,
            color = MochiTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(0.8f).padding(top = 32.dp),
        )
    }
}

private fun LazyListScope.groupRows(
    groups: List<VaultGroup>,
    onGroupClick: (Long) -> Unit,
    onItemClick: (PasswordEntity) -> Unit,
    onDelete: (PasswordEntity) -> Unit,
    siteIcons: SiteIcons?,
) {
    mochiListSection(key = "vault") {
        // The interface method: Mochi's inline rows(items) is built for JVM 17, Kupass for 11.
        rows(groups.size, key = { groups[it].key.lazyKey }, contentType = { "entry" }) {
            GroupRow(
                groups[it],
                onGroupClick,
                onItemClick,
                onDelete,
                siteIcons,
                sectionRowShape(it, groups.size),
            )
        }
    }
}

@Composable
private fun GroupRow(
    group: VaultGroup,
    onGroupClick: (Long) -> Unit,
    onItemClick: (PasswordEntity) -> Unit,
    onDelete: (PasswordEntity) -> Unit,
    siteIcons: SiteIcons?,
    shape: Shape,
) {
    val account = group.accounts.first()
    if (group.accounts.size > 1) {
        PasswordListItem(
            title = account.siteName,
            subtitle = group.key.value,
            fallbackChar = account.siteName.firstOrNull()?.uppercase() ?: "?",
            onClick = { onGroupClick(group.accounts.minOf { it.id }) },
            icon = rememberSiteIcon(account, siteIcons),
            accountCount = group.accounts.size,
        )
    } else {
        SwipeToDeleteRow(
            password = account,
            siteIcons = siteIcons,
            onClick = { onItemClick(account) },
            onDelete = { onDelete(account) },
            shape = shape,
        )
    }
}

private fun LazyListScope.accountRows(
    accounts: List<PasswordEntity>,
    onItemClick: (PasswordEntity) -> Unit,
    onDelete: (PasswordEntity) -> Unit,
    siteIcons: SiteIcons?,
    accountList: Boolean,
) {
    mochiListSection(key = "accounts") {
        rows(accounts.size, key = { "account:${accounts[it].id}" }, contentType = { "entry" }) {
            val account = accounts[it]
            SwipeToDeleteRow(
                password = account,
                siteIcons = siteIcons,
                onClick = { onItemClick(account) },
                onDelete = { onDelete(account) },
                shape = sectionRowShape(it, accounts.size),
                accountList = accountList,
            )
        }
    }
}

@Composable
private fun VaultSearchBar(
    state: TextFieldState,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val surface = MochiTheme.colorScheme.background
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(surface, surface.copy(alpha = 0.7f), Color.Transparent)
                    )
                )
    ) {
        VaultSearchInput(state, active, onActiveChange)
    }
}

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

/** Empty vault or a search without results. */
@Composable
private fun VaultEmptyState(
    query: String,
    modifier: Modifier = Modifier,
    accountList: Boolean = false,
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (query.isBlank()) {
            EmptyState(
                icon = KupassIcons.Key,
                title =
                    stringResource(
                        if (accountList) R.string.empty_group_title else R.string.empty_vault_title
                    ),
                body =
                    stringResource(
                        if (accountList) R.string.empty_group_body else R.string.empty_vault_body
                    ),
            )
        } else {
            EmptyState(
                icon = KupassIcons.SearchOff,
                title = stringResource(R.string.empty_search_title),
                body = stringResource(R.string.empty_search_body, query.trim()),
            )
        }
    }
}

/** The row's site icon: from memory right away, otherwise loaded in the background. */
@Composable
internal fun rememberSiteIcon(password: PasswordEntity, siteIcons: SiteIcons?): ImageBitmap? {
    val domain =
        remember(password.url, password.siteName) { siteDomainOf(password.url, password.siteName) }
    val icon by
        produceState(domain?.let { siteIcons?.peek(it) }, domain, siteIcons) {
            // produceState keeps the old value when its keys change, so reset it first.
            value = domain?.let { siteIcons?.peek(it) }
            if (value == null && domain != null && siteIcons != null) {
                value = siteIcons.load(domain)
            }
        }
    return icon
}
