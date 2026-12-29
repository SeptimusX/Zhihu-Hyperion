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
 *
 * Ported from Mihon (https://github.com/mihonapp/mihon), Apache-2.0.
 * Source: app/src/main/java/eu/kanade/presentation/theme/colorscheme/BaseColorScheme.kt
 * Changes: removed the AMOLED override branch not used by Zhihu-Hyperion.
 */

package com.github.zly2006.zhihu.theme.colorscheme

import androidx.compose.material3.ColorScheme

internal abstract class BaseColorScheme {
    abstract val darkScheme: ColorScheme
    abstract val lightScheme: ColorScheme

    fun getColorScheme(isDark: Boolean): ColorScheme = if (isDark) darkScheme else lightScheme
}
