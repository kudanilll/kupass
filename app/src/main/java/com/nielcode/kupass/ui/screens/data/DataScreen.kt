package com.nielcode.kupass.ui.screens.data

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.components.ListRow
import com.nielcode.kupass.ui.components.ListSection
import com.nielcode.kupass.ui.components.pageVerticalScroll
import com.nielcode.kupass.ui.icons.KupassIcons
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
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(innerPadding)
                    .pageVerticalScroll()
                    .padding(top = 16.dp, bottom = 16.dp + contentPadding.calculateBottomPadding())
        ) {
            ListSection(title = stringResource(R.string.data_export_import_title)) {
                ListRow(
                    icon = KupassIcons.FileUpload,
                    title = stringResource(R.string.nav_export),
                    subtitle = stringResource(R.string.data_export_subtitle),
                    chevron = true,
                    onClick = onExportClick,
                )
                ListRow(
                    icon = KupassIcons.FileDownload,
                    title = stringResource(R.string.nav_import),
                    subtitle = stringResource(R.string.data_import_subtitle),
                    chevron = true,
                    onClick = onImportClick,
                )
            }
        }
    }
}
