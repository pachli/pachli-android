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
 */

package app.pachli.feature.about

import android.os.Build
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import app.pachli.core.data.repository.Loadable
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class AboutScreenTest {
    @get:Rule
    private val composeTestRule = createComposeRule()

    private val screen = object {
        val copyToClipboardButton = hasTestTag("CopyToClipboard")
    }

    /**
     * Clicking the copy-to-clipboard button should call the correct callback
     * with the correct data.
     */
    @Test
    fun clickCopyToClipboard() = runComposeUiTest {
        // Given: Initial content
        var clipboard = ""

        setContent {
            AboutScreen(
                uiState = {
                    AboutFragmentViewModel.UiState(
                        versionName = "3.11.0",
                        underlineLinks = true,
                        customInstance = "",
                        accountInfo = Loadable.Loaded(
                            AboutFragmentViewModel.AccountInfo(
                                username = "pachli",
                                domain = "mastodon.social",
                                serverVersion = "5.0.0",
                            ),
                        ),
                    )
                },
                onCopyToClipboard = { text -> clipboard = text },
            )
        }

        // When: Clicking button
        onNode(screen.copyToClipboardButton).performClick()

        // Then: Expected content returned for clipboard.
        assertThat(clipboard).isEqualTo(
            """
    Pachli Current 3.11.0

    Device: ${Build.MANUFACTURER} ${Build.MODEL}
    Android version: ${Build.VERSION.RELEASE}
    SDK level: ${Build.VERSION.SDK_INT}

    Account:

    @pachli@mastodon.social
    Version: 5.0.0
            """.trimIndent(),
        )
    }
}
