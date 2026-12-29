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

package com.github.zly2006.zhihu.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.github.zly2006.zhihu.theme.colorscheme.BaseColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.CatppuccinColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.GreenAppleColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.LavenderColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.MidnightDuskColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.MonochromeColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.NordColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.StrawberryColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.TachiyomiColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.TakoColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.TealTurqoiseColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.TidalWaveColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.TokyoNightColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.YinYangColorScheme
import com.github.zly2006.zhihu.theme.colorscheme.YotsubaColorScheme
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec

private val fixedColorSchemes: Map<ThemePalette, BaseColorScheme> = mapOf(
    ThemePalette.DEFAULT to TachiyomiColorScheme,
    ThemePalette.CATPPUCCIN to CatppuccinColorScheme,
    ThemePalette.GREEN_APPLE to GreenAppleColorScheme,
    ThemePalette.LAVENDER to LavenderColorScheme,
    ThemePalette.MIDNIGHT_DUSK to MidnightDuskColorScheme,
    ThemePalette.NORD to NordColorScheme,
    ThemePalette.STRAWBERRY_DAIQUIRI to StrawberryColorScheme,
    ThemePalette.TAKO to TakoColorScheme,
    ThemePalette.TEALTURQUOISE to TealTurqoiseColorScheme,
    ThemePalette.TIDAL_WAVE to TidalWaveColorScheme,
    ThemePalette.YINYANG to YinYangColorScheme,
    ThemePalette.YOTSUBA to YotsubaColorScheme,
    ThemePalette.TOKYONIGHT to TokyoNightColorScheme,
    ThemePalette.MONOCHROME to MonochromeColorScheme,
)

/** 固定预设的亮暗方案；[ThemePalette.CUSTOM] 返回 null，由自定义种子色生成。 */
fun fixedThemeColorScheme(palette: ThemePalette, isDark: Boolean): ColorScheme? =
    fixedColorSchemes[palette]?.getColorScheme(isDark)

/** 解析非动态取色模式下的配色：固定预设直接取用，自定义模式沿用 MaterialKolor 2025 规范生成。 */
fun resolveThemeColorScheme(
    palette: ThemePalette,
    isDark: Boolean,
    seedColor: Color,
): ColorScheme = fixedThemeColorScheme(palette, isDark) ?: dynamicColorScheme(
    seedColor = seedColor,
    isDark = isDark,
    specVersion = ColorSpec.SpecVersion.SPEC_2025,
)
