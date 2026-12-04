package com.nielcode.kupass.ui.screens

import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.nielcode.kupass.App
import com.nielcode.kupass.data.local.db.PasswordEntity
import com.nielcode.kupass.data.siteicon.SiteIcons
import com.nielcode.kupass.security.EntryAuthenticationViewModel
import com.nielcode.kupass.security.EntryAuthenticationViewModel.Action
import com.nielcode.kupass.security.ExportConsent
import com.nielcode.kupass.ui.components.BottomNav
import com.nielcode.kupass.ui.components.BottomNavHeight
import com.nielcode.kupass.ui.components.MainTab
import com.nielcode.kupass.ui.components.navSpring
import com.nielcode.kupass.ui.screens.data.BackupOperation
import com.nielcode.kupass.ui.screens.data.BackupProgressDialog
import com.nielcode.kupass.ui.screens.data.BackupViewModel
import com.nielcode.kupass.ui.screens.data.DataScreen
import com.nielcode.kupass.ui.screens.data.ExportPasswordDialog
import com.nielcode.kupass.ui.screens.data.ImportPasswordDialog
import com.nielcode.kupass.ui.screens.home.HomeScreen
import com.nielcode.kupass.ui.screens.home.HomeViewModel
import com.nielcode.kupass.ui.screens.home.PasswordGroupScreen
import com.nielcode.kupass.ui.screens.home.VaultUiState
import com.nielcode.kupass.ui.screens.lock.SensitiveActionGuidance
import com.nielcode.kupass.ui.screens.settings.SettingsScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/** Back stack keys. Only IDs are saved: never names, URLs, or credentials. */
@Serializable
sealed interface Route : NavKey {
    /**
     * Unique per navigation (see [newEntryId]) and saved with the back stack, so a grant binds to
     * one visit and survives rotation. Process death still starts without grants.
     */
    val entryId: String
}

@Serializable
data object HomeBase : Route {
    override val entryId: String
        get() = "home"
}

/** Creates an entry when [passwordId] is `<= 0`. */
@Serializable data class PasswordEditor(val passwordId: Long, override val entryId: String) : Route

@Serializable data class PasswordDetail(val passwordId: Long, override val entryId: String) : Route

/** [groupId] is the ID of any account in the site's group. */
@Serializable data class PasswordGroup(val groupId: Long, override val entryId: String) : Route

private const val BACKUP_MIME_TYPE = "application/octet-stream"
private const val BACKUP_FILE_NAME = "kupass-backup.kupass"

/** Root navigation: the tabbed home pager plus full-screen detail and editor routes. */
@Composable
// One activity-retained controller owns native requests across destinations and rotation.
@Suppress("ViewModelForwarding")
fun MainAppScreen(
    authentication: EntryAuthenticationViewModel,
    authState: EntryAuthenticationViewModel.State,
    onOpenSecuritySettings: () -> Unit,
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val backStack =
        rememberSerializable(serializer = BackStackSerializer) { NavBackStack<Route>(HomeBase) }
    val navigator = remember(backStack, authentication) { AppNavigator(backStack, authentication) }
    // A restored back stack has no navigation event, so report its top entry once.
    SideEffect(navigator) { navigator.reportDestination() }
    SideEffect(authState.approvedOpen) {
        authState.approvedOpen?.let { request ->
            authentication.openApprovedAccount(request.token) { id ->
                navigator.navigate(PasswordDetail(id, newEntryId()))
            }
        }
    }
    SensitiveActionGuidance(
        visible =
            authState.pending != null &&
                authState.pending.action != Action.UnlockDestination &&
                !authState.deviceSecure,
        onOpenSecuritySettings = onOpenSecuritySettings,
        onDismiss = authentication::cancelPending,
    )
    NavDisplay(
        backStack = backStack,
        onBack = navigator::goBack,
        // The black shows only through a page fading under a push, so it reads as a dim.
        modifier = modifier.background(Color.Black),
        // Each entry gets its own saved state and ViewModels, cleared when it is popped.
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        transitionSpec = { push() },
        popTransitionSpec = { pop() },
        predictivePopTransitionSpec = { pop() },
        entryProvider =
            entryProvider {
                publicEntries(navigator, authentication, homeViewModel)
                accountEntries(navigator, authentication, onOpenSecuritySettings)
            },
    )
}

/** Home and the account list of a site. Opening an account goes through [authentication]. */
private fun EntryProviderScope<Route>.publicEntries(
    navigator: AppNavigator,
    authentication: EntryAuthenticationViewModel,
    homeViewModel: HomeViewModel,
) {
    entry<HomeBase>(clazzContentKey = { it.entryId }) { route ->
        MainPagerScreen(
            entryId = route.entryId,
            authentication = authentication,
            onNavigateToEditor = { navigator.navigate(PasswordEditor(-1L, newEntryId())) },
            onNavigateToDetail = { id ->
                authentication.request(Action.OpenAccount, route.entryId, id)
            },
            onNavigateToGroup = { id -> navigator.navigate(PasswordGroup(id, newEntryId())) },
            homeViewModel = homeViewModel,
        )
    }
    entry<PasswordGroup>(clazzContentKey = { it.entryId }) { route ->
        PasswordGroupScreen(
            groupId = route.groupId,
            onNavigateBack = navigator::goBack,
            onNavigateToDetail = { id ->
                authentication.request(Action.OpenAccount, route.entryId, id)
            },
            siteIcons = rememberSiteIcons(),
            viewModel = homeViewModel,
        )
    }
}

/** Home, Data, and Settings pages with the floating bottom navigation and backup flows. */
@Composable
fun MainPagerScreen(
    entryId: String,
    authentication: EntryAuthenticationViewModel,
    onNavigateToEditor: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToGroup: (Long) -> Unit,
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
    backupViewModel: BackupViewModel = viewModel(factory = BackupViewModel.factory(authentication)),
) {
    val authState by authentication.state.collectAsStateWithLifecycle()
    val vault by homeViewModel.uiState.collectAsStateWithLifecycle()
    val importPrompt by backupViewModel.importPrompt.collectAsStateWithLifecycle()
    val backupBusy by backupViewModel.backupBusy.collectAsStateWithLifecycle()
    val backupOperation by backupViewModel.operation.collectAsStateWithLifecycle()
    val backupProgress by backupViewModel.progress.collectAsStateWithLifecycle()
    val siteIcons = rememberSiteIcons()

    val filePickers =
        rememberBackupFilePickers(
            onAllowBackground = authentication::allowNextBackground,
            onExportFilePick = { uri ->
                finishExportPicker(uri, authentication, backupViewModel)
            },
            onImportFilePick = backupViewModel::importPasswords,
        )
    val consent = authState.export?.takeIf { it.entryId == entryId }
    BackupDialogs(
        showExportDialog = consent?.phase == ExportConsent.Phase.Password,
        importWrongPassword = importPrompt?.wrongPassword,
        busy = backupBusy,
        operation = backupOperation,
        progress = backupProgress,
        onExportConfirm = { password ->
            confirmExport(password, consent, authentication, backupViewModel, filePickers)
        },
        onExportDismiss = authentication::cancelPending,
        onImportPassword = backupViewModel::submitImportPassword,
        onImportDismiss = backupViewModel::cancelImport,
    )
    VaultEventToasts(events = homeViewModel.events)
    VaultEventToasts(events = backupViewModel.events)

    val backupAvailable = !backupBusy && importPrompt == null
    val exportPending =
        authState.pending != null || authState.nativeRequest != null || authState.export != null
    MainPagerContent(
        vault = vault,
        searchState = homeViewModel.searchState,
        siteIcons = siteIcons,
        onDeletePassword = homeViewModel::deletePassword,
        onNavigateToDetail = onNavigateToDetail,
        onNavigateToGroup = onNavigateToGroup,
        onAddClick = onNavigateToEditor,
        onExportClick = {
            if (backupAvailable) authentication.request(Action.Export, entryId)
        },
        onImportClick = {
            if (backupAvailable && !exportPending) filePickers.pickImportFile()
        },
        onTabChange = authentication::cancelPending,
        onAllowBackground = authentication::allowNextBackground,
        modifier = modifier,
    )
}

@Composable
private fun MainPagerContent(
    vault: VaultUiState,
    searchState: TextFieldState,
    siteIcons: SiteIcons,
    onDeletePassword: (PasswordEntity) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToGroup: (Long) -> Unit,
    onAddClick: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onTabChange: () -> Unit,
    onAllowBackground: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MainPager(
        onAddClick = onAddClick,
        onTabChange = onTabChange,
        modifier = modifier,
    ) { tab, contentPadding ->
        when (tab) {
            MainTab.Home -> {
                val ready = vault as? VaultUiState.Ready
                HomeScreen(
                    passwords = ready?.all.orEmpty(),
                    searchState = searchState,
                    onDeletePassword = onDeletePassword,
                    onNavigateToDetail = onNavigateToDetail,
                    loading = ready == null,
                    contentPadding = contentPadding,
                    siteIcons = siteIcons,
                    onNavigateToGroup = onNavigateToGroup,
                    visibleGroups = ready?.visibleGroups.orEmpty(),
                    filteredPasswords = ready?.matching.orEmpty(),
                )
            }
            MainTab.Data ->
                DataScreen(
                    onExportClick = onExportClick,
                    onImportClick = onImportClick,
                    contentPadding = contentPadding,
                )
            MainTab.Settings ->
                SettingsScreen(
                    contentPadding = contentPadding,
                    onAllowBackground = onAllowBackground,
                )
        }
    }
}

private fun finishExportPicker(
    uri: Uri?,
    authentication: EntryAuthenticationViewModel,
    backupViewModel: BackupViewModel,
) {
    if (authentication.completeExportPicker(uri != null) && uri != null) {
        backupViewModel.exportPasswords(uri)
    } else {
        backupViewModel.cancelExport()
    }
}

private fun confirmExport(
    password: CharArray,
    consent: ExportConsent?,
    authentication: EntryAuthenticationViewModel,
    backupViewModel: BackupViewModel,
    filePickers: BackupFilePickers,
) {
    if (consent != null && authentication.startExportPicker(consent.token)) {
        backupViewModel.prepareExport(password)
        if (!filePickers.pickExportFile()) {
            authentication.completeExportPicker(false)
            backupViewModel.cancelExport()
        }
    } else {
        password.fill('\u0000')
        authentication.cancelPending()
        backupViewModel.cancelExport()
    }
}

/** The process-wide site icon loader. */
@Composable
private fun rememberSiteIcons(): SiteIcons {
    val appContext = LocalContext.current.applicationContext
    return remember(appContext) { (appContext as App).container.siteIcons }
}

/** Storage Access Framework pickers; trips have the existing bounded background grace. */
private class BackupFilePickers(
    private val onAllowBackground: () -> Unit,
    private val exportLauncher: ManagedActivityResultLauncher<String, Uri?>,
    private val importLauncher: ManagedActivityResultLauncher<Array<String>, Uri?>,
) {
    fun pickExportFile(): Boolean {
        onAllowBackground()
        return try {
            exportLauncher.launch(BACKUP_FILE_NAME)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun pickImportFile() {
        onAllowBackground()
        // Providers may mislabel .kupass, JSON, or CSV. The content is validated after selection.
        importLauncher.launch(arrayOf("*/*"))
    }
}

/**
 * @param onExportFilePick receives null when the user backs out of the picker.
 * @param onImportFilePick only called when a file was chosen.
 */
@Composable
private fun rememberBackupFilePickers(
    onAllowBackground: () -> Unit,
    onExportFilePick: (Uri?) -> Unit,
    onImportFilePick: (Uri) -> Unit,
): BackupFilePickers {
    val exportLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE),
            onExportFilePick,
        )
    val importLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let(onImportFilePick)
        }
    return remember(onAllowBackground, exportLauncher, importLauncher) {
        BackupFilePickers(onAllowBackground, exportLauncher, importLauncher)
    }
}

/**
 * Pager over [MainTab] with a bottom navigation that hides while scrolling down.
 *
 * @param page content for each tab.
 */
@Composable
internal fun MainPager(
    onAddClick: () -> Unit,
    onTabChange: () -> Unit,
    modifier: Modifier = Modifier,
    page: @Composable (tab: MainTab, contentPadding: PaddingValues) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { MainTab.entries.size })
    var bottomBarVisible by remember { mutableStateOf(true) }
    val currentOnTabChange by androidx.compose.runtime.rememberUpdatedState(onTabChange)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .drop(1)
            .collect {
                bottomBarVisible = true
                currentOnTabChange()
            }
    }
    val coroutineScope = rememberCoroutineScope()
    val hideOnScroll = remember { HideOnScrollConnection { bottomBarVisible = it } }

    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val pageContentPadding = PaddingValues(bottom = BottomNavHeight + navigationBar)

    // currentPage flips halfway, so a tap two tabs away highlighted the middle tab and moved the
    // add button (and so the bar) mid-transition. targetPage flips after a short drag that may
    // still snap back, so it is only followed once the finger is up (tap, fling, or snap back).
    val dragged by pagerState.interactionSource.collectIsDraggedAsState()
    val targetTab = MainTab.entries[if (dragged) pagerState.currentPage else pagerState.targetPage]

    Box(modifier = modifier.fillMaxSize().nestedScroll(hideOnScroll)) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { index ->
            Box(modifier = Modifier.fillMaxSize()) {
                page(MainTab.entries[index], pageContentPadding)
            }
        }
        AnimatedVisibility(
            visible = bottomBarVisible || targetTab == MainTab.Data,
            enter = slideInVertically(navSpring()) { it } + fadeIn(navSpring()),
            exit = slideOutVertically(navSpring()) { it } + fadeOut(navSpring()),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BottomNav(
                currentTab = targetTab,
                onTabClick = { tab ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(
                            page = tab.ordinal,
                            animationSpec =
                                tween(SCREEN_TRANSITION_MILLIS, easing = FastOutSlowInEasing),
                        )
                    }
                },
                onAddClick = onAddClick,
                modifier =
                    Modifier.padding(
                        bottom =
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    ),
            )
        }
    }
}

/** Reports scroll direction: hides the bottom bar on scroll down, shows it on scroll up. */
private class HideOnScrollConnection(private val onVisibilityChange: (Boolean) -> Unit) :
    NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput) return Offset.Zero
        if (available.y < -SCROLL_THRESHOLD_PX) onVisibilityChange(false)
        if (available.y > SCROLL_THRESHOLD_PX) onVisibilityChange(true)
        return Offset.Zero
    }

    private companion object {
        const val SCROLL_THRESHOLD_PX = 5f
    }
}

/**
 * Export password, import password, and progress dialogs.
 *
 * @param importWrongPassword null when no encrypted import is pending; otherwise whether the last
 *   attempt used a wrong password.
 */
@Composable
private fun BackupDialogs(
    showExportDialog: Boolean,
    importWrongPassword: Boolean?,
    busy: Boolean,
    operation: BackupOperation?,
    progress: BackupViewModel.BackupProgress?,
    onExportConfirm: (CharArray) -> Unit,
    onExportDismiss: () -> Unit,
    onImportPassword: (CharArray) -> Unit,
    onImportDismiss: () -> Unit,
) {
    if (showExportDialog) {
        ExportPasswordDialog(onConfirm = onExportConfirm, onDismiss = onExportDismiss)
    }
    if (importWrongPassword != null && !busy) {
        ImportPasswordDialog(
            wrongPassword = importWrongPassword,
            onConfirm = onImportPassword,
            onDismiss = onImportDismiss,
        )
    }
    if (busy) BackupProgressDialog(operation = operation, progress = progress)
}

/** Shows each export/import result once, only while the screen is at least started. */
@Composable
internal fun VaultEventToasts(events: Flow<VaultEvent>) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(events, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            events.collect { event ->
                Toast.makeText(context, event.message(context), Toast.LENGTH_LONG).show()
            }
        }
    }
}
