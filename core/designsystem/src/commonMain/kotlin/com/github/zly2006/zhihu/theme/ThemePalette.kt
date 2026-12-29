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

/**
 * 主题配色来源。
 *
 * [CUSTOM] 沿用 Hyperion 的自定义种子色生成方案；其余固定配色移植自 Mihon 的 AppTheme。
 */
enum class ThemePalette(
    val key: String,
    val label: String,
) {
    CUSTOM("custom", "自定义"),
    DEFAULT("default", "默认"),
    CATPPUCCIN("catppuccin", "Catppuccin"),
    GREEN_APPLE("green_apple", "Green Apple"),
    LAVENDER("lavender", "Lavender"),
    MIDNIGHT_DUSK("midnight_dusk", "Midnight Dusk"),
    NORD("nord", "Nord"),
    STRAWBERRY_DAIQUIRI("strawberry_daiquiri", "Strawberry Daiquiri"),
    TAKO("tako", "Tako"),
    TEALTURQUOISE("tealturquoise", "Teal Turquoise"),
    TIDAL_WAVE("tidal_wave", "Tidal Wave"),
    YINYANG("yinyang", "Yin & Yang"),
    YOTSUBA("yotsuba", "Yotsuba"),
    TOKYONIGHT("tokyonight", "Tokyo Night"),
    MONOCHROME("monochrome", "Monochrome"),
    ;

    companion object {
        fun fromKey(value: String?): ThemePalette = entries.firstOrNull { it.key == value } ?: CUSTOM
    }
}

const val THEME_PALETTE_PREFERENCE_KEY = "themePalette"
