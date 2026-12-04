package com.nielcode.kupass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ui.feice.mochi.theme.MochiTheme

private const val MIDPOINT = 0.5f
private const val MIDPOINT_ALPHA = 0.8f

/** How far [TopFade] reaches below the status bar. */
internal val TopFadeLength = 32.dp

/**
 * Scrim for content scrolling under the transparent status bar, the top twin of [BottomFade]:
 * nearly solid behind the status bar icons, clear just below them.
 */
@Composable
fun TopFade(statusBar: Dp, modifier: Modifier = Modifier) {
    val page = MochiTheme.colorScheme.background
    Box(
        modifier =
            modifier.fillMaxWidth().height(statusBar + TopFadeLength).background(topFadeBrush(page))
    )
}

/** [TopFade]'s gradient, from [page] at y = 0 to clear at [height] (the whole area by default). */
internal fun topFadeBrush(page: Color, height: Float = Float.POSITIVE_INFINITY): Brush =
    Brush.verticalGradient(
        0f to page,
        MIDPOINT to page.copy(alpha = MIDPOINT_ALPHA),
        1f to Color.Transparent,
        startY = 0f,
        endY = height,
    )
