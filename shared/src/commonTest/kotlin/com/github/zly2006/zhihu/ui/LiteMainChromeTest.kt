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

package com.github.zly2006.zhihu.ui

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiteMainChromeTest {
    @Test
    fun chromeHidesAndRevealsAfterAccumulatedTravel() {
        val state = MainChromeState(hideThresholdPx = 28f, showThresholdPx = 12f)

        state.onScroll(-20f)
        assertFalse(state.isCollapsed)
        state.onScroll(-8f)
        assertTrue(state.isCollapsed)

        state.onScroll(6f)
        assertTrue(state.isCollapsed)
        state.onScroll(-40f)
        state.onScroll(5f)
        assertTrue(state.isCollapsed)
        state.onScroll(7f)
        assertFalse(state.isCollapsed)
    }

    @Test
    fun directionReversalRestartsAccumulation() {
        val state = MainChromeState(hideThresholdPx = 28f, showThresholdPx = 12f)

        state.onScroll(-20f)
        state.onScroll(6f)
        state.onScroll(-20f)
        assertFalse(state.isCollapsed)
        state.onScroll(-8f)
        assertTrue(state.isCollapsed)
    }

    @Test
    fun revealClearsPartialTravelAndShowsChrome() {
        val state = MainChromeState(hideThresholdPx = 28f, showThresholdPx = 12f)

        state.onScroll(-27f)
        state.reveal()
        state.onScroll(-5f)
        assertFalse(state.isCollapsed)

        state.onScroll(-23f)
        assertTrue(state.isCollapsed)
        state.reveal()
        assertFalse(state.isCollapsed)
        state.onScroll(30f)
        state.onScroll(-28f)
        assertTrue(state.isCollapsed)
    }

    @Test
    fun capsuleWidthPrefersItemWidthAndShrinksToAvailableSpace() {
        assertEquals(172f, capsuleNavigationWidth(344.dp, 2).value)
        assertEquals(344.dp, capsuleNavigationWidth(344.dp, 4))
        assertEquals(344.dp, capsuleNavigationWidth(344.dp, 5))
        assertEquals(328.dp, capsuleNavigationWidth(328.dp, 6))
        assertEquals(0.dp, capsuleNavigationWidth((-10).dp, 3))
    }
}
