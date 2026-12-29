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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.toArgb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ThemePaletteTest {
    @Test
    fun everyFixedPresetResolvesLightAndDarkSchemes() {
        for (palette in ThemePalette.entries) {
            val light = fixedThemeColorScheme(palette, isDark = false)
            val dark = fixedThemeColorScheme(palette, isDark = true)
            if (palette == ThemePalette.CUSTOM) {
                assertNull(light)
                assertNull(dark)
            } else {
                assertNotNull(light, "$palette light scheme")
                assertNotNull(dark, "$palette dark scheme")
                assertNotEquals(light, dark, "$palette should differ between light and dark")
            }
        }
    }

    @Test
    fun defaultPresetMatchesMihonKeyColors() {
        val light = fixedThemeColorScheme(ThemePalette.DEFAULT, isDark = false)
        val dark = fixedThemeColorScheme(ThemePalette.DEFAULT, isDark = true)
        assertEquals(0xFF0058CA.toInt(), light?.primary?.toArgb())
        assertEquals(0xFFFEFBFF.toInt(), light?.background?.toArgb())
        assertEquals(0xFFB0C6FF.toInt(), dark?.primary?.toArgb())
        assertEquals(0xFF1B1B1F.toInt(), dark?.background?.toArgb())
    }

    @Test
    fun customPaletteUsesSeedColorInsteadOfFixedScheme() {
        val scheme = resolveThemeColorScheme(ThemePalette.CUSTOM, isDark = false, seedColor = Color(0xFF2196F3))
        assertTrue(scheme.primary.isSpecified)
        assertEquals(
            fixedThemeColorScheme(ThemePalette.NORD, isDark = false),
            resolveThemeColorScheme(ThemePalette.NORD, isDark = false, seedColor = Color(0xFF2196F3)),
        )
    }

    @Test
    fun paletteKeyRoundTripsAndUnknownFallsBackToCustom() {
        for (palette in ThemePalette.entries) {
            assertEquals(palette, ThemePalette.fromKey(palette.key))
        }
        assertEquals(ThemePalette.CUSTOM, ThemePalette.fromKey(null))
        assertEquals(ThemePalette.CUSTOM, ThemePalette.fromKey("not-a-palette"))
    }

    @Test
    fun snapshotKeepsSelectedPaletteAndDefaultsToCustom() {
        assertEquals(ThemePalette.CUSTOM, ThemeSnapshot().palette)

        ThemeManager.load(
            ThemeSnapshot(
                useDynamicColor = false,
                palette = ThemePalette.NORD,
            ),
        )
        assertEquals(ThemePalette.NORD, ThemeManager.snapshot().palette)

        ThemeManager.load(ThemeSnapshot())
        assertEquals(ThemePalette.CUSTOM, ThemeManager.snapshot().palette)
    }
}
