/*
 * Zhihu-Hyperion - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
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

package com.github.zly2006.zhihu.ui.subscreens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.icons.AppIcons
import com.github.zly2006.zhihu.icons.Icon
import com.github.zly2006.zhihu.theme.ThemePalette
import com.github.zly2006.zhihu.theme.resolveThemeColorScheme

const val THEME_PALETTE_CARD_TAG_PREFIX = "themePalette_card_"

/**
 * 横向配色预览选择器，交互和卡片比例参考 Mihon 的 AppThemePreferenceWidget。
 *
 * 每张卡片用自身配色渲染一个通用手机界面骨架，而不是具体业务页面；亮暗跟随应用当前解析结果。
 */
@Composable
internal fun ThemePaletteSelector(
    selectedPalette: ThemePalette,
    darkTheme: Boolean,
    customSeedColor: Color,
    onSelect: (ThemePalette) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(
            items = ThemePalette.entries,
            key = { it.key },
        ) { palette ->
            val scheme = remember(palette, darkTheme, customSeedColor) {
                resolveThemeColorScheme(
                    palette = palette,
                    isDark = darkTheme,
                    seedColor = customSeedColor,
                )
            }
            val selected = palette == selectedPalette
            Column(
                modifier = Modifier
                    .width(114.dp)
                    .padding(top = 4.dp),
            ) {
                MaterialTheme(colorScheme = scheme) {
                    ThemePalettePreviewCard(
                        selected = selected,
                        onClick = { onSelect(palette) },
                        modifier = Modifier.testTag(THEME_PALETTE_CARD_TAG_PREFIX + palette.key),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = palette.label,
                    modifier = Modifier.fillMaxWidth(),
                    color = if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ThemePalettePreviewCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes
    Column(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f)
            .border(
                width = 4.dp,
                color = if (selected) colors.primary else colors.outlineVariant,
                shape = RoundedCornerShape(17.dp),
            ).padding(4.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(colors.background)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        // 顶栏：标题占位与选中标记。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight(0.8f)
                    .weight(0.7f)
                    .padding(end = 4.dp)
                    .background(colors.onSurface, shapes.small),
            )
            Box(
                modifier = Modifier.weight(0.3f),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (selected) {
                    Icon(
                        icon = AppIcons.CheckCircle,
                        contentDescription = "已选中",
                        modifier = Modifier.size(18.dp),
                        tint = colors.primary,
                    )
                }
            }
        }

        // 内容区：容器色卡片、文字占位和三个强调色圆点。
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colors.primaryContainer, shapes.medium),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colors.secondaryContainer, shapes.medium),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(7.dp)
                    .background(colors.onSurface.copy(alpha = 0.75f), shapes.small),
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(7.dp)
                    .background(colors.onSurfaceVariant.copy(alpha = 0.55f), shapes.small),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(colors.tertiary, CircleShape),
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(colors.primary, CircleShape),
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(colors.secondary, CircleShape),
                )
            }
        }

        // 底部导航条。
        Surface(color = colors.surfaceContainer) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(17.dp)
                        .background(colors.primary, CircleShape),
                )
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .alpha(0.6f)
                        .height(17.dp)
                        .weight(1f)
                        .background(colors.onSurface, shapes.small),
                )
            }
        }
    }
}
