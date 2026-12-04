package com.nielcode.kupass.ui.components

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.ui.icons.KupassIcons
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.basic.Text
import ui.feice.mochi.effect.glass.mochiBackdropSource
import ui.feice.mochi.effect.glass.rememberMochiBarBackdrop
import ui.feice.mochi.effect.mask.mochiScrollEdgeBlur
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.effect.overscroll.rememberMochiOverscrollEffect
import ui.feice.mochi.list.LocalMochiListItemSpacing
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.withMochiItemAnimation
import ui.feice.mochi.navigation.MochiTabScaffoldDefaults
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

/** Taller than Mochi's 50dp, so the bar's buttons sit lower under the status bar. */
private val TitleBarHeight = 72.dp

/** The page title sits this far right of the cards' edge. */
private val TitleIndent = 8.dp

/** Scroll distance over which the bar's background and the edge blur fade in. */
private val BarFade = 8.dp

private val PageSide = 16.dp

private const val TITLE_MIN_FONT_SCALE = 0.5f

/**
 * A pushed page with a large title, like iOS: the title starts big on the page, in the vault
 * headline's style on one line, and fades into the bar (back button, optional [actions]) as
 * [content] scrolls under it. [content] holds the page's cards directly; the page scrolls and pads
 * them, with Mochi's bounce and section spacing.
 */
@Composable
fun KupassPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    var titlePx by remember { mutableIntStateOf(0) }
    PageFrame(title, onBack, actions, { scroll.value.toFloat() }, { titlePx }, modifier) {
        body,
        overscroll,
        padding ->
        var viewport by remember { mutableIntStateOf(0) }
        Column(
            body
                .onSizeChanged { viewport = it.height }
                .verticalScroll(
                    scroll,
                    overscrollEffect = overscroll,
                    flingBehavior = MochiScrollDefaults.flingBehavior(),
                )
                // One pixel taller than the page, so a short page still bounces.
                .layout { measurable, constraints ->
                    val min =
                        if (viewport > 0) maxOf(constraints.minHeight, viewport + 1)
                        else constraints.minHeight
                    val placeable =
                        measurable.measure(
                            constraints.copy(minHeight = min.coerceAtMost(constraints.maxHeight))
                        )
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(MochiListDefaults.SectionSpacing),
        ) {
            PageTitle(title, { scroll.value.toFloat() }) { titlePx = it }
            content()
        }
    }
}

/** [KupassPage] for a long list: [content] adds one item per card. */
@Composable
fun KupassLazyPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    val list = rememberLazyListState()
    var titlePx by remember { mutableIntStateOf(0) }
    // Past the title item, count the page as scrolled all the way.
    val scrolled = {
        if (list.firstVisibleItemIndex > 0) Float.MAX_VALUE / 4
        else list.firstVisibleItemScrollOffset.toFloat()
    }
    PageFrame(title, onBack, null, scrolled, { titlePx }, modifier) { body, overscroll, padding ->
        // Mochi's list sections bridge this gap to join their rows into one card.
        CompositionLocalProvider(
            LocalMochiListItemSpacing provides MochiListDefaults.SectionSpacing
        ) {
            LazyColumn(
                body,
                state = list,
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(MochiListDefaults.SectionSpacing),
                flingBehavior = MochiScrollDefaults.flingBehavior(),
                overscrollEffect = overscroll,
            ) {
                item(key = "page-title") { PageTitle(title, scrolled) { titlePx = it } }
                withMochiItemAnimation().content()
            }
        }
    }
}

/**
 * The page behind the bar: [body] scrolls under the bar with [padding], and the bar's small title
 * fades in while the page title scrolls out ([scrolled] px, title [titlePx] tall). The page color
 * fills the screen; the content stays clear of side cutouts and the keyboard, so the focused field
 * scrolls into view above it.
 */
@Composable
private fun PageFrame(
    title: String,
    onBack: () -> Unit,
    actions: (@Composable RowScope.() -> Unit)?,
    scrolled: () -> Float,
    titlePx: () -> Int,
    modifier: Modifier = Modifier,
    body:
        @Composable
        (body: Modifier, overscroll: OverscrollEffect, padding: PaddingValues) -> Unit,
) {
    val background = MochiTheme.colorScheme.background
    val backdrop = rememberMochiBarBackdrop(background)
    val barBottom = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + TitleBarHeight
    val fade = with(LocalDensity.current) { BarFade.toPx() }
    val barShown = { (scrolled() / fade).coerceIn(0f, 1f) }
    Box(
        modifier
            .fillMaxSize()
            .background(background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .imePadding()
    ) {
        body(
            Modifier.fillMaxSize()
                .mochiBackdropSource(backdrop)
                .mochiScrollEdgeBlur(barBottom, barShown),
            rememberMochiOverscrollEffect(),
            PaddingValues(
                start = PageSide,
                top = barBottom,
                end = PageSide,
                bottom = MochiTabScaffoldDefaults.contentBottomPadding(),
            ),
        )
        MochiTitleBar(
            title = title,
            navigationIcon = { BackButton(onBack) },
            actions = actions,
            background = background,
            barHeight = TitleBarHeight,
            // From half the page title scrolled away until all of it, like Mochi's own handoff.
            titleProgress = {
                val half = titlePx() / 2f
                if (half <= 0f) 0f else ((scrolled() - half) / half).coerceIn(0f, 1f)
            },
            backgroundProgress = barShown,
            backdrop = backdrop,
        )
    }
}

/**
 * The vault headline's style on one line: a long title shrinks to fit, down to half size, before it
 * is cut short. It fades out as it scrolls away.
 */
@Composable
private fun PageTitle(title: String, scrolled: () -> Float, onHeight: (Int) -> Unit) {
    var height by remember { mutableIntStateOf(0) }
    Text(
        text = title,
        style = MochiTheme.textStyles.displaySmall,
        color = MochiTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        minFontScale = TITLE_MIN_FONT_SCALE,
        modifier =
            Modifier.padding(start = TitleIndent)
                .onSizeChanged {
                    height = it.height
                    onHeight(it.height)
                }
                .graphicsLayer {
                    alpha = if (height <= 0) 1f else 1f - (scrolled() / height).coerceIn(0f, 1f)
                }
                .semantics { heading() },
    )
}

/** Mochi's bar button with an arrow; MochiBackButton's own TalkBack label is fixed in Chinese. */
@Composable
private fun BackButton(onClick: () -> Unit) {
    MochiBarIconButton(onClick = onClick, modifier = Modifier.mergeButtonLabel()) {
        Icon(
            KupassIcons.ArrowBack,
            contentDescription = stringResource(R.string.navigate_back),
            tint = LocalContentColor.current,
        )
    }
}
