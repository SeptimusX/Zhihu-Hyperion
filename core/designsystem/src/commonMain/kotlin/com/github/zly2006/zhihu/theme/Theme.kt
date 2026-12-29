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

package com.github.zly2006.zhihu.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * 应用的 Material 3 Expressive 主题：弹簧物理的 expressive 动效、Expressive 形状尺度与强调字体样式都来自
 * [MaterialExpressiveTheme] 的默认值。平台提供壁纸取色时优先使用壁纸配色；否则使用用户选中的预设配色，
 * 或沿用自定义主题色按 2025 版配色规范生成配色。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ZhihuTheme(
    content: @Composable () -> Unit,
) {
    val darkTheme = ThemeManager.isDarkTheme()
    val seedColor = ThemeManager.getCustomColor()
    val palette = ThemeManager.getThemePalette()
    val platformColorScheme = if (ThemeManager.getUseDynamicColor()) platformDynamicColorScheme(darkTheme) else null
    val paletteColorScheme = remember(palette, seedColor, darkTheme) {
        resolveThemeColorScheme(palette = palette, isDark = darkTheme, seedColor = seedColor)
    }
    val customBackgroundColor = ThemeManager.getBackgroundColor()
    // 固定预设配色自带完整背景和容器色，不被“自定义背景颜色”覆盖。
    val baseColorScheme = platformColorScheme ?: paletteColorScheme
    val colorScheme = if (platformColorScheme != null || palette == ThemePalette.CUSTOM) {
        baseColorScheme.copy(
            background = customBackgroundColor,
            surface = customBackgroundColor,
        )
    } else {
        baseColorScheme
    }

    PlatformSystemBarEffect(darkTheme)

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = Typography,
        content = content,
    )
}

@Composable
expect fun currentSystemInDarkTheme(): Boolean

/** 系统按壁纸提供 Material You 配色：Android 12 起支持，其他平台只用自定义主题色。 */
expect val isDynamicColorSupported: Boolean

@Composable
expect fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme?

@Composable
expect fun PlatformSystemBarEffect(darkTheme: Boolean)
