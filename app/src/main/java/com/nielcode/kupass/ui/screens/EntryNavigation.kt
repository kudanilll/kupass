package com.nielcode.kupass.ui.screens

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import com.nielcode.kupass.security.EntryAuthenticationViewModel
import com.nielcode.kupass.security.EntryAuthenticationViewModel.Action
import com.nielcode.kupass.ui.screens.detail.PasswordDetailScreen
import com.nielcode.kupass.ui.screens.editor.PasswordEditorScreen
import com.nielcode.kupass.ui.screens.lock.LockScreen
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.serialization.serializer

internal const val SCREEN_TRANSITION_MILLIS = 400

/** Saves routes with their entry IDs, so rotation keeps each entry and its grant. */
internal val BackStackSerializer = NavBackStackSerializer(serializer<Route>())

/** A new identity for every navigation, so a grant never carries over to a later visit. */
internal fun newEntryId(): String = UUID.randomUUID().toString()

/**
 * The only writer of the back stack. Each change reports the new top entry to [authentication]
 * before returning, as Navigation 2's destination listener did, so a grant can bind to the entry
 * that was just created.
 */
internal class AppNavigator(
    private val backStack: MutableList<Route>,
    private val authentication: EntryAuthenticationViewModel,
) {
    val current: Route
        get() = backStack.last()

    /** @return the new entry's ID. */
    fun navigate(route: Route): String {
        backStack.add(route)
        reportDestination()
        return route.entryId
    }

    /** Never pops the start destination; leaving the app from it is the activity's job. */
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        reportDestination()
    }

    /** False once [route] is popped, while its page still slides out. */
    fun contains(route: Route): Boolean = route in backStack

    /** Also called once for a restored back stack. */
    fun reportDestination() {
        authentication.setDestination(current.entryId, current.protectedAccountId())
    }
}

internal fun Route.protectedAccountId(): Long? =
    when (this) {
        is PasswordDetail -> passwordId
        is PasswordEditor -> passwordId.takeIf { it > 0 }
        HomeBase,
        is PasswordGroup -> null
    }

internal fun EntryProviderScope<Route>.accountEntries(
    navigator: AppNavigator,
    authentication: EntryAuthenticationViewModel,
    onOpenSecuritySettings: () -> Unit,
) {
    val cancel = {
        authentication.cancelPending()
        navigator.goBack()
    }
    entry<PasswordDetail>(clazzContentKey = { it.entryId }) { route ->
        AccountDestination(
            entryId = route.entryId,
            accountId = route.passwordId,
            authentication = authentication,
            onOpenSecuritySettings = onOpenSecuritySettings,
            onCancel = cancel,
            leaving = !navigator.contains(route),
        ) {
            PasswordDetailScreen(
                passwordId = route.passwordId,
                onNavigateBack = navigator::goBack,
                onNavigateToEdit = { accountId ->
                    authentication.openEditor(route.entryId, accountId) {
                        navigator.navigate(PasswordEditor(accountId, newEntryId()))
                    }
                },
            )
        }
    }
    entry<PasswordEditor>(clazzContentKey = { it.entryId }) { route ->
        if (route.passwordId <= 0) {
            PasswordEditorScreen(passwordId = route.passwordId, onNavigateBack = navigator::goBack)
        } else {
            AccountDestination(
                entryId = route.entryId,
                accountId = route.passwordId,
                authentication = authentication,
                onOpenSecuritySettings = onOpenSecuritySettings,
                onCancel = cancel,
                leaving = !navigator.contains(route),
            ) {
                PasswordEditorScreen(
                    passwordId = route.passwordId,
                    onNavigateBack = navigator::goBack,
                )
            }
        }
    }
}

/**
 * Invoke protected screen content, including its default ViewModel, only inside a valid grant.
 *
 * Leaving the entry ends its grant at once, but a popped page still slides out for a moment. While
 * [leaving], it keeps what it showed when it was popped, so going back never flashes the lock
 * screen; a page that was already locked stays locked.
 */
@Composable
internal fun AccountDestination(
    entryId: String,
    accountId: Long,
    authentication: EntryAuthenticationViewModel,
    onOpenSecuritySettings: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    leaving: Boolean = false,
    content: @Composable () -> Unit,
) {
    val state by authentication.state.collectAsStateWithLifecycle()
    val granted = state.grants[entryId] == accountId && authentication.canRead(entryId, accountId)
    val shownBeforePop = remember { ShownBeforePop() }
    SideEffect { if (!leaving) shownBeforePop.granted = granted }
    Box(modifier = modifier.fillMaxSize()) {
        if (granted || (leaving && shownBeforePop.granted)) {
            content()
        } else {
            LockScreen(
                deviceSecure = state.deviceSecure,
                onUnlock = { authentication.request(Action.UnlockDestination, entryId, accountId) },
                onOpenSecuritySettings = onOpenSecuritySettings,
                onCancel = onCancel,
            )
        }
    }
}

/** Not state: it only records what the last composition before the pop showed. */
private class ShownBeforePop(var granted: Boolean = false)

// Every page change is an iOS push, like UINavigationController: the new page slides in from the
// right edge while the page under it drifts a third of the way left and dims; popping, by button or
// back gesture, reverses it. One critically damped spring, the one Mochi's own push uses.

private const val UNDER_SHIFT = 0.3f

/** The page underneath fades toward NavDisplay's black backdrop, which dims it. */
private const val UNDER_ALPHA = 0.85f

/** Mochi's page spring: critically damped, a 0.42 s response. */
private const val PAGE_STIFFNESS = 224f

private val SlideSpring =
    spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = PAGE_STIFFNESS,
        visibilityThreshold = IntOffset.VisibilityThreshold,
    )
private val DimSpring = spring<Float>(Spring.DampingRatioNoBouncy, PAGE_STIFFNESS)

private fun underOffset(width: Int): Int = -(width * UNDER_SHIFT).roundToInt()

internal fun push(): ContentTransform =
    slideInHorizontally(SlideSpring) { it } togetherWith
        (slideOutHorizontally(SlideSpring, ::underOffset) + fadeOut(DimSpring, UNDER_ALPHA))

internal fun pop(): ContentTransform =
    (slideInHorizontally(SlideSpring, ::underOffset) + fadeIn(DimSpring, UNDER_ALPHA)) togetherWith
        slideOutHorizontally(SlideSpring) { it }
