package com.nielcode.kupass.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.theme.KupassTheme
import kotlinx.collections.immutable.toImmutableList
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiTabBar
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.theme.MochiTheme

/** Spring used by every bottom navigation animation, so they feel consistent and interruptible. */
internal fun <T> navSpring() =
    spring<T>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)

/** Height the floating navigation occupies (tab bar plus vertical padding); pages pad by this. */
val BottomNavHeight = 80.dp

/** The same height as Mochi's tab bar, so the two sit level. */
private val AddButtonSize = 64.dp

private val AddIconSize = 28.dp

/** Mochi's floating tab bar, with an "add" button that only shows on the Home tab. */
@Composable
fun BottomNav(
    currentTab: MainTab,
    onTabClick: (MainTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs =
        MainTab.entries
            .map { tab ->
                // Decorative: the tab label is read instead. Filled marks the selected tab.
                MochiTabItem(
                    label = stringResource(tab.title),
                    icon = { tint -> MochiIonicon(tab.icon, tint = tint) },
                    selectedIcon = { tint ->
                        MochiIonicon(tab.icon, style = MochiIconStyle.Filled, tint = tint)
                    },
                )
            }
            .toImmutableList()
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiTabBar(
            selectedIndex = currentTab.ordinal,
            onSelect = { onTabClick(MainTab.entries[it]) },
            items = tabs,
            modifier = Modifier.weight(1f, fill = false),
            // MainPager already lifts the bar above the navigation bar.
            windowInsets = WindowInsets(0),
            // Mochi's glass needs a recorded backdrop of the page; the solid bar needs none.
            material = null,
        )
        // The button's width (gap included) grows and shrinks with it, so the tab bar glides to
        // the center instead of jumping there once the button is gone.
        AnimatedVisibility(
            visible = currentTab == MainTab.Home,
            enter = expandHorizontally(clip = false) + scaleIn(navSpring()) + fadeIn(navSpring()),
            exit = shrinkHorizontally(clip = false) + scaleOut(navSpring()) + fadeOut(navSpring()),
        ) {
            MochiIconButton(
                onClick = onAddClick,
                modifier = Modifier.padding(start = 12.dp).mergeButtonLabel(),
                style = MochiButtonStyle.Filled,
                size = AddButtonSize,
            ) {
                MochiIonicon(
                    "add",
                    size = AddIconSize,
                    contentDescription = stringResource(R.string.fab_open),
                    // A plus sign keeps its drawn size rather than being optically resized.
                    optical = false,
                )
            }
        }
    }
}

/** Shared scrim for content scrolling behind the floating navigation. */
@Composable
fun BottomFade(modifier: Modifier = Modifier) {
    val page = MochiTheme.colorScheme.background
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(BottomNavHeight)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.6f to page.copy(alpha = 0.7f),
                        1f to page,
                    )
                )
    )
}

@Preview
@Composable
private fun BottomNavPreview() {
    KupassTheme(dynamicColor = false) {
        BottomNav(currentTab = MainTab.Home, onTabClick = {}, onAddClick = {})
    }
}
