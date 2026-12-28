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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.util.smoothGradient
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Lite 主壳顶部栏与底部导航栏共享的显隐状态。
 *
 * 方向反转会清空累计距离，只有朝同一方向连续滑动超过阈值才切换，避免手指轻微回摆就让两条栏反复出现。
 */
@Stable
internal class MainChromeState(
    private val hideThresholdPx: Float,
    private val showThresholdPx: Float,
) {
    var isCollapsed by mutableStateOf(false)
        private set

    private var scrollDirection = 0
    private var accumulatedPx = 0f

    fun onScroll(deltaY: Float) {
        if (deltaY == 0f) return
        val direction = if (deltaY > 0f) 1 else -1
        if (direction != scrollDirection) {
            scrollDirection = direction
            accumulatedPx = 0f
        }
        accumulatedPx += abs(deltaY)
        when {
            direction < 0 && !isCollapsed && accumulatedPx >= hideThresholdPx -> {
                isCollapsed = true
                accumulatedPx = 0f
            }

            direction > 0 && isCollapsed && accumulatedPx >= showThresholdPx -> {
                isCollapsed = false
                accumulatedPx = 0f
            }
        }
    }

    /** 立即恢复顶栏和底栏；切 tab、返回主壳或关闭自动隐藏时调用。 */
    fun reveal() {
        isCollapsed = false
        scrollDirection = 0
        accumulatedPx = 0f
    }
}

/** 仅 Lite 且开启“滚动时自动隐藏”时由主壳提供；为 null 时顶栏始终展开。 */
internal val LocalMainChromeState = staticCompositionLocalOf<MainChromeState?> { null }

/**
 * 主 tab 列表页的顶部栏布局。
 *
 * 顶部栏覆盖在内容之上，高度由自身测量结果加上状态栏高度后交给列表作为首项留白；收起时顶部栏上移并淡出，
 * 列表视口和首项留白不变，因此不会发生布局跳动。正文可以滚到状态栏下方：顶栏可见时状态栏由不透明底色覆盖，
 * 顶栏隐藏后改用与回答/文章页一致的状态栏渐变遮罩，正文从遮罩下透出并逐步淡出。
 */
@Composable
internal fun MainTopBarLayout(
    containerColor: Color,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit,
    content: @Composable (headerHeight: Dp) -> Unit,
) {
    val chromeState = LocalMainChromeState.current
    val collapsed = chromeState?.isCollapsed == true
    val motion = MaterialTheme.motionScheme
    val collapseProgress by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = motion.slowSpatialSpec(),
        label = "main_top_bar_collapse",
    )
    val density = LocalDensity.current
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val statusBarHeightPx = with(density) { statusBarHeight.roundToPx() }

    Box(modifier.fillMaxSize().background(containerColor)) {
        SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
            val headerPlaceable = subcompose("main_top_bar_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = 1f - collapseProgress },
                ) {
                    header()
                }
            }.first().measure(
                constraints.copy(
                    minWidth = constraints.maxWidth,
                    minHeight = 0,
                ),
            )
            val headerHeightPx = headerPlaceable.height
            val headerHeight = with(density) { headerHeightPx.toDp() }
            val contentPlaceable = subcompose("main_top_bar_content") {
                content(statusBarHeight + headerHeight)
            }.first().measure(
                constraints.copy(
                    minWidth = constraints.maxWidth,
                    minHeight = constraints.maxHeight,
                ),
            )
            // 完全收起时顶部栏整体移出屏幕顶部（而不是停在状态栏下沿），无障碍树也不会把淡出的控件当成可见。
            val headerTopPx = statusBarHeightPx - ((statusBarHeightPx + headerHeightPx) * collapseProgress).roundToInt()
            layout(constraints.maxWidth, constraints.maxHeight) {
                contentPlaceable.place(0, 0)
                headerPlaceable.place(0, headerTopPx)
            }
        }
        // 顶栏展开时把状态栏压回不透明底色，收起过程中淡出，避免正文在顶栏还可见时从状态栏下透出。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight)
                .graphicsLayer { alpha = 1f - collapseProgress }
                .background(containerColor),
        )
        // 顶栏隐藏后的状态栏渐变遮罩，与文章页的分段平滑渐变保持一致。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight + 16.dp)
                .graphicsLayer { alpha = collapseProgress }
                .background(Brush.verticalGradient(smoothGradient(containerColor, 0.8f))),
        )
    }
}
