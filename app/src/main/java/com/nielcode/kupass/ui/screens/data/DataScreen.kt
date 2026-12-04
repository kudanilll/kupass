package com.nielcode.kupass.ui.screens.data

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.components.ListRow
import com.nielcode.kupass.ui.components.ListSection
import com.nielcode.kupass.ui.components.TopFade
import com.nielcode.kupass.ui.components.pageVerticalScroll
import com.nielcode.kupass.ui.screens.pagerPageInsets

@Composable
fun DataScreen(
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    Scaffold(modifier = modifier.fillMaxSize(), contentWindowInsets = pagerPageInsets()) {
        innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val statusBar = innerPadding.calculateTopPadding()
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .padding(
                        start = innerPadding.calculateStartPadding(layoutDirection),
                        end = innerPadding.calculateEndPadding(layoutDirection),
                    )
        ) {
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .pageVerticalScroll()
                        // Inside the scroll, as on Settings: the content scrolls under the status
                        // bar.
                        .padding(
                            top = statusBar + 16.dp,
                            bottom = 16.dp + contentPadding.calculateBottomPadding(),
                        )
            ) {
                ListSection(title = stringResource(R.string.data_export_title)) {
                    ListRow(
                        title = stringResource(R.string.nav_export),
                        subtitle = stringResource(R.string.data_export_subtitle),
                        chevron = true,
                        onClick = onExportClick,
                    )
                }
                ListSection(title = stringResource(R.string.data_import_title)) {
                    ListRow(
                        title = stringResource(R.string.nav_import),
                        subtitle = stringResource(R.string.data_import_subtitle),
                        chevron = true,
                        onClick = onImportClick,
                    )
                }
            }
            TopFade(statusBar = statusBar, modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}
