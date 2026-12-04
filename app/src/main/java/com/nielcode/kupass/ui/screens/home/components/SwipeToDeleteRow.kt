package com.nielcode.kupass.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nielcode.kupass.R
import com.nielcode.kupass.data.local.db.PasswordEntity
import com.nielcode.kupass.data.siteicon.SiteIcons
import com.nielcode.kupass.ui.icons.KupassIcons
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.mochiListDivider
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme

/**
 * The card's corners on its first and last row, so a row's own background stays inside the card.
 */
internal fun sectionRowShape(index: Int, count: Int): Shape {
    val top = if (index == 0) SectionCorner else ZeroCornerSize
    val bottom = if (index == count - 1) SectionCorner else ZeroCornerSize
    return SectionShape.copy(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

private val SectionCorner = CornerSize(MochiListDefaults.SectionCorner)
private val SectionShape = MochiRoundedRectangle(MochiListDefaults.SectionCorner)

/** A vault row. A rightward swipe asks for confirmation (via [onDelete]) and resets. */
@Composable
internal fun SwipeToDeleteRow(
    password: PasswordEntity,
    siteIcons: SiteIcons?,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
    accountList: Boolean = false,
) {
    var offset by remember(password.id) { mutableFloatStateOf(0f) }
    val delete by rememberUpdatedState(onDelete)
    val deleteLabel = stringResource(R.string.button_delete)
    Box(
        modifier =
            modifier
                // The wrapper hides the row's own divider inset from the card; repeat it here.
                .mochiListDivider(
                    MochiListDefaults.RowPadding + AvatarSize + MochiListDefaults.LeadingGap
                )
                .clip(shape)
                .rightwardDeleteGesture(
                    password.id,
                    onOffsetChange = { offset = it },
                    onDelete = { delete() },
                )
    ) {
        if (offset > 0f) {
            Box(
                modifier =
                    Modifier.matchParentSize().background(MochiTheme.colorScheme.errorContainer),
                contentAlignment = AbsoluteAlignment.CenterLeft,
            ) {
                Icon(
                    KupassIcons.Delete,
                    contentDescription = null,
                    tint = MochiTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
        }
        PasswordListItem(
            title =
                if (accountList) password.username.ifBlank { password.siteName }
                else password.siteName,
            subtitle =
                if (accountList) password.url else password.username.ifBlank { password.url },
            fallbackChar = password.siteName.firstOrNull()?.uppercase() ?: "?",
            onClick = onClick,
            icon = rememberSiteIcon(password, siteIcons),
            modifier =
                Modifier.graphicsLayer { translationX = offset }
                    // The card's own color, so the delete color behind shows only where uncovered.
                    .background(MochiListDefaults.colors().container)
                    .semantics {
                        customActions =
                            listOf(
                                CustomAccessibilityAction(deleteLabel) {
                                    delete()
                                    true
                                }
                            )
                    },
        )
    }
}
