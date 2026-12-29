/*
 * Zhihu-Hyperion - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
 * Co-author: eltavine <me@eltavine.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation (version 3 only).
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.github.zly2006.zhihu.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.icons.AppIcon
import com.github.zly2006.zhihu.icons.Icon

const val CAPSULE_NAV_BAR_TAG = "capsule_nav_bar"

/** 胶囊底栏的首选单项宽度；入口较多或屏幕较窄时所有项等比例收缩，不横向滚动。 */
internal val CapsuleNavigationItemWidth = 86.dp
internal val CapsuleNavigationHeight = 64.dp

/** 胶囊在可用宽度内尽量保持每项 86dp，入口较多时等比例收缩，不超出可用宽度。 */
internal fun capsuleNavigationWidth(availableWidth: Dp, itemCount: Int): Dp =
    minOf(availableWidth.coerceAtLeast(0.dp), CapsuleNavigationItemWidth * itemCount)

/** 胶囊底栏的一项；[isNavigation] 为 false 时是动作按钮，不显示选中指示器。 */
@Immutable
internal data class CapsuleNavigationItem(
    val label: String,
    val testTag: String,
    val icon: AppIcon,
    val selectedIcon: AppIcon = icon,
    val onClick: () -> Unit,
    val isNavigation: Boolean = true,
)

/**
 * Lite 版的居中悬浮胶囊底部导航栏。
 *
 * 外层是一整颗带细边框和轻阴影的胶囊，选中项在内部显示一颗会横向展开的次级色胶囊；文字始终显示，
 * 入口数量变化时整体宽度在可用范围内自适应。布局尺寸与液态玻璃底栏的紧凑模式保持一致。
 */
@Composable
internal fun CapsuleNavigationBar(
    items: List<CapsuleNavigationItem>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val labelDensity = Density(density.density, fontScale = density.fontScale.coerceAtMost(1.3f))

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        val barWidth = capsuleNavigationWidth(maxWidth, items.size)
        CompositionLocalProvider(LocalDensity provides labelDensity) {
            Row(
                modifier = Modifier
                    .width(barWidth)
                    .height(CapsuleNavigationHeight)
                    .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh)
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.55f), CircleShape)
                    .testTag(CAPSULE_NAV_BAR_TAG)
                    .padding(4.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val selected = item.isNavigation && index == selectedIndex
                    CapsuleNavigationItemContent(
                        item = item,
                        selected = selected,
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.CapsuleNavigationItemContent(
    item: CapsuleNavigationItem,
    selected: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "capsule_nav_indicator",
    )
    val contentColor = lerp(colors.onSurfaceVariant, colors.onSecondaryContainer, progress)
    val interactionModifier = if (item.isNavigation) {
        Modifier.selectable(
            selected = selected,
            onClick = item.onClick,
            role = Role.Tab,
        )
    } else {
        Modifier.clickable(role = Role.Button, onClick = item.onClick)
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .testTag(item.testTag)
            .clip(CircleShape)
            .then(interactionModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (item.isNavigation) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 0.5f + 0.5f * progress
                        alpha = progress
                    }.background(colors.secondaryContainer, CircleShape),
            )
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                icon = if (selected) item.selectedIcon else item.icon,
                contentDescription = null,
                tint = contentColor,
            )
            Text(
                text = item.label,
                color = contentColor,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
