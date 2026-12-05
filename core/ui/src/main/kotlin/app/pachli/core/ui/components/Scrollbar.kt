/*
 * Copyright (c) 2026 Pachli Association
 *
 * This file is part of Pachli.
 *
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 3 of the
 * License, or (at your option) any later version.
 *
 * Pachli is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Pachli; if not,
 * see <http://www.gnu.org/licenses>.
 *
 */

package app.pachli.core.ui.components

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.composeunstyled.ScrollbarState
import com.composeunstyled.Thumb
import com.composeunstyled.ThumbVisibility
import com.composeunstyled.UnstyledVerticalScrollbar
import kotlin.time.Duration.Companion.milliseconds

/**
 * Displays a vertical scrollbar and thumb, tracking [scrollbarState].
 *
 * See [UnstyledVerticalScrollbar].
 *
 * ```kotlin
 * val lazyListState = rememberLazyListState()
 * val scrollbarState = rememberScrollbarState(lazyListState)
 *
 * Box {
 *     LazyColumn(state = lazyListState) {
 *         // ...
 *     }
 *
 *     VerticalScrollbar(
 *         scrollbarState = scrollbarState,
 *         modifier = Modifier
 *             .align(Alignment.TopEnd)
 *             .windowInsetsPadding(WindowInsets.navigationBars),
 *     )
 * }
 * ```
 */
@Composable
fun VerticalScrollbar(scrollbarState: ScrollbarState, modifier: Modifier = Modifier) {
    UnstyledVerticalScrollbar(
        scrollbarState = scrollbarState,
        modifier = modifier
            .fillMaxHeight()
            .width(4.dp),
    ) {
        Thumb(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.LightGray),
            thumbVisibility = ThumbVisibility.HideWhileIdle(
                enter = fadeIn(),
                exit = fadeOut(),
                hideDelay = 2500.milliseconds,
            ),
        )
    }
}
