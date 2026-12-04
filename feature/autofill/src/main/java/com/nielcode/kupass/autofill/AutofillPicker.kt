package com.nielcode.kupass.autofill

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.data.local.db.PasswordEntity
import com.nielcode.kupass.data.repository.filterByQuery
import com.nielcode.kupass.feature.autofill.R
import com.nielcode.kupass.ui.components.KupassSearchField
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.mochiListSection
import ui.feice.mochi.theme.MochiTheme

/** Account list for autofill: username and site only, never a password. */
@Composable
internal fun AutofillPicker(
    entries: List<PasswordEntity>,
    searchable: Boolean,
    onPick: (PasswordEntity) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    // Filters the already-decrypted list for the next frame. A database flow per keystroke showed
    // the whole vault until each new result arrived.
    val shown by
        remember(entries, searchable) {
            derivedStateOf { if (searchable) entries.filterByQuery(query) else entries }
        }
    Column(
        modifier
            .fillMaxSize()
            .background(MochiTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        if (searchable) {
            KupassSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.autofill_search_placeholder),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
        }
        if (shown.isEmpty()) {
            Text(
                text = stringResource(R.string.autofill_empty),
                modifier = Modifier.padding(vertical = 24.dp),
                style = MochiTheme.textStyles.body,
                color = MochiTheme.colorScheme.onSurfaceVariant,
            )
        }
        LazyColumn(Modifier.weight(1f)) {
            mochiListSection(key = "accounts") {
                rows(shown.size, key = { shown[it].id }, contentType = { "account" }) {
                    val entry = shown[it]
                    MochiListRow(
                        title =
                            entry.username.ifBlank {
                                stringResource(R.string.autofill_no_username)
                            },
                        subtitle = entry.siteName,
                        onClick = { onPick(entry) },
                    )
                }
            }
        }
        MochiButton(
            onClick = onDismiss,
            // Mochi's button keeps its text on a child node; merge it into the button for TalkBack.
            modifier = Modifier.semantics(mergeDescendants = true) {},
            style = MochiButtonStyle.Text,
        ) {
            Text(stringResource(android.R.string.cancel))
        }
    }
}
