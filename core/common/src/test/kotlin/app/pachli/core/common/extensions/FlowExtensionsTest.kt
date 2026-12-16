/*
 * Copyright 2023 Pachli Association
 *
 * This file is a part of Pachli.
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
 */

package app.pachli.core.common.extensions

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test

class FlowExtensionsTest {
    @Test
    fun `throttleFirst throttles first`() = runTest {
        flow {
            emit(1) // t = 0, emitted
            delay(90.milliseconds)
            emit(2) // throttled, t = 90
            delay(90.milliseconds)
            emit(3) // throttled, t == 180
            delay(1010.milliseconds)
            emit(4) // t = 1190, emitted
            delay(1010.milliseconds)
            emit(5) // t = 2200, emitted
        }
            .throttleFirst(1000.milliseconds, timeSource = testScheduler.timeSource)
            .test {
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo(1)
                assertThat(awaitItem()).isEqualTo(4)
                assertThat(awaitItem()).isEqualTo(5)
                awaitComplete()
            }
    }

    @Test
    fun `throttleFirstBy throttles first by selector`() = runTest {
        flow {
            emit("A") // t = 0, emitted
            delay(90.milliseconds)
            emit("A") // Throttled, too soon
            delay(90.milliseconds)
            emit("B") // Different value to previous, emitted
            delay(90.milliseconds)
            emit("A") // Different value to previous, emitted
            delay(90.milliseconds)
            emit("A") // Throttled, too soon
            delay(1010.milliseconds)
            emit("A") // Emitted, > 1000.milliseconds since previous
        }.throttleFirstBy(timeout = 1000.milliseconds, timeSource = testScheduler.timeSource)
            .test {
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo("A")
                assertThat(awaitItem()).isEqualTo("B")
                assertThat(awaitItem()).isEqualTo("A")
                assertThat(awaitItem()).isEqualTo("A")
                awaitComplete()
            }
    }
}
