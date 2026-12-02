package com.nielcode.kupass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val TopFadeLength = 32.dp

/**
 * Scrim for content scrolling under the transparent status bar, the top twin of [BottomFade]:
 * nearly solid behind the status bar icons, clear just below them.
 */
@Composable
fun TopFade(statusBar: Dp, modifier: Modifier = Modifier) {
    val surface = MaterialTheme.colorScheme.surface
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(statusBar + TopFadeLength)
                .background(
                    Brush.verticalGradient(
                        0f to surface,
                        0.5f to surface.copy(alpha = 0.8f),
                        1f to Color.Transparent,
                    )
                )
    )
}
