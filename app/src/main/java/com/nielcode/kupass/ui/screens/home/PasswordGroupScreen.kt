package com.nielcode.kupass.ui.screens.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nielcode.kupass.R
import com.nielcode.kupass.data.local.db.PasswordEntity
import com.nielcode.kupass.data.siteicon.SiteIcons
import com.nielcode.kupass.ui.components.DeletePasswordDialog
import com.nielcode.kupass.ui.components.KupassTitleBar
import com.nielcode.kupass.ui.screens.VaultEventToasts
import com.nielcode.kupass.ui.screens.home.components.VaultList
import com.nielcode.kupass.ui.screens.home.components.VaultListSkeleton

/** A public account list; opening any account still goes through the entry authentication gate. */
@Composable
fun PasswordGroupScreen(
    groupId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    siteIcons: SiteIcons? = null,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    // Only a row ID is saved. Site names, URLs and credentials never enter saved state.
    var anchorId by rememberSaveable(groupId) { mutableLongStateOf(groupId) }
    var groupKey by remember(groupId) { mutableStateOf<VaultGroupKey?>(null) }
    val resolvedKey =
        groupKey ?: groups.firstOrNull { g -> g.accounts.any { it.id == anchorId } }?.key
    val accounts =
        remember(groups, resolvedKey) {
            groups.firstOrNull { it.key == resolvedKey }?.accounts.orEmpty()
        }
    SideEffect(resolvedKey, accounts) {
        if (groupKey == null && resolvedKey != null) groupKey = resolvedKey
        if (accounts.isNotEmpty() && accounts.none { it.id == anchorId }) {
            anchorId = accounts.first().id
        }
    }
    var pendingDelete by remember { mutableStateOf<PasswordEntity?>(null) }
    pendingDelete?.let { account ->
        DeletePasswordDialog(
            siteName = account.siteName,
            onConfirm = {
                viewModel.deletePassword(account)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
    VaultEventToasts(viewModel.events)
    Scaffold(
        modifier = modifier,
        topBar = {
            KupassTitleBar(
                title = resolvedKey?.value ?: stringResource(R.string.vault_group_unnamed),
                onBack = onNavigateBack,
            )
        },
    ) { padding ->
        if (groups.isEmpty()) {
            VaultListSkeleton(modifier = Modifier.padding(padding).padding(horizontal = 16.dp))
        } else {
            VaultList(
                passwords = accounts,
                searchActive = false,
                onSearchActiveChange = {},
                onItemClick = { onNavigateToDetail(it.id) },
                onDeleteItem = { pendingDelete = it },
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(bottom = 16.dp),
                siteIcons = siteIcons,
                showHeadline = false,
            )
        }
    }
}
