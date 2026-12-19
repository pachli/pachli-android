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

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.unit.dp
import app.pachli.core.designsystem.theme.ThemePreviews
import app.pachli.core.designsystem.theme.androidAttrTextColorTertiary
import app.pachli.core.ui.components.PreviewPachliTheme
import app.pachli.core.ui.components.VerticalScrollbar
import com.composeunstyled.rememberScrollbarState
import com.mikepenz.markdown.compose.LocalMarkdownTypography
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownTable
import com.mikepenz.markdown.compose.elements.MarkdownTableRow
import com.mikepenz.markdown.compose.extendedspans.ExtendedSpans
import com.mikepenz.markdown.compose.extendedspans.RoundedCornerSpanPainter
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownExtendedSpans
import com.mikepenz.markdown.model.parseMarkdown

/**
 * Shows the "Privacy Policy" screen, with content obtained from calling
 * [markdownState].
 *
 * @param markdownState Returns the current Markdown parsing
 * [State][com.mikepenz.markdown.model.State].
 * @param modifier
 * @param scrollState Hoisted [Column] scroll state to set scroll position in
 * tests and previews.
 */
@Composable
internal fun PrivacyPolicyScreen(
    markdownState: () -> com.mikepenz.markdown.model.State,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.androidAttrTextColorTertiary,
    ) {
        SelectionContainer {
            PrivacyPolicyContent(markdownState, scrollState = scrollState)
        }
    }
}

/**
 * Shows the "Privacy Policy" screen, content obtained from calling [markdownState].
 *
 * @param markdownState Returns the current Markdown parsing
 * [State][com.mikepenz.markdown.model.State].
 * @param modifier
 * @param scrollState Hoisted [Column] scroll state to set scroll position in
 * tests and previews.
 */
@Composable
internal fun PrivacyPolicyContent(
    markdownState: () -> com.mikepenz.markdown.model.State,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val scrollbarState = rememberScrollbarState(scrollState)
    val markdownState = markdownState()

    Box(modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(
                    start = dimensionResource(app.pachli.core.designsystem.R.dimen.text_content_margin),
                    end = dimensionResource(app.pachli.core.designsystem.R.dimen.text_content_margin),
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                )
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Markdown(
                state = markdownState,
                typography = LocalMarkdownTypography.current,
                modifier = Modifier.padding(top = 16.dp),
                components = markdownComponents(
                    table = { model ->
                        MarkdownTable(
                            content = model.content,
                            node = model.node,
                            style = model.typography.table,
                            rowBlock = { content, row, tableWidth, style ->
                                // Default MarkdownTableRow configuration only
                                // uses one line and ellipsises the rest. Show
                                // all lines, and align text in table cells to
                                // the top.
                                MarkdownTableRow(
                                    content = content,
                                    header = row,
                                    tableWidth = tableWidth,
                                    style = style,
                                    verticalAlignment = Alignment.Top,
                                    maxLines = Int.MAX_VALUE,
                                )
                            },
                        )
                    },
                ),
                extendedSpans = markdownExtendedSpans {
                    remember {
                        ExtendedSpans(
                            RoundedCornerSpanPainter(),
                        )
                    }
                },
            )

            // TODO: Hack to ensure the text clears the navigation bars.
            // Necessary while the "About" code is a mix of Fragments and Compose.
            // When it's all Compose then Compose edge-to-edge support can be used.
            Spacer(Modifier.requiredHeight(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() * 2))
        }

        VerticalScrollbar(
            scrollbarState = scrollbarState,
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }
}

/**
 * Returns the contents of [filename] from assets, as a [String], for use in
 * composable previews.
 */
@Composable
private fun rememberAssetText(fileName: String): String {
    val context = LocalContext.current
    return remember(fileName) {
        runCatching {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        }.getOrElse { "Failed to load asset: $fileName" }
    }
}

@ThemePreviews
@Composable
internal fun PreviewPrivacyPolicyScreen() {
    val privacyPolicyMarkdown = rememberAssetText("PRIVACY.md")

    PreviewPachliTheme {
        // TODO: When the Markdown library is a dependency
        // in core.ui this can be moved into PreviewPachliTheme.
        val markdownTypography = markdownTypography(
            h1 = MaterialTheme.typography.titleLarge,
            h2 = MaterialTheme.typography.titleMedium,
            h3 = MaterialTheme.typography.titleSmall,
            text = MaterialTheme.typography.bodyMedium,
            paragraph = MaterialTheme.typography.bodyMedium,
            ordered = MaterialTheme.typography.bodyMedium,
            bullet = MaterialTheme.typography.bodyMedium,
            list = MaterialTheme.typography.bodyMedium,
            textLink = TextLinkStyles(
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.primary,
                ).toSpanStyle(),
            ),
        )

        CompositionLocalProvider(LocalMarkdownTypography provides markdownTypography) {
            PrivacyPolicyScreen(
                markdownState = { parseMarkdown(privacyPolicyMarkdown) },
            )
        }
    }
}

@ThemePreviews
@Composable
internal fun PreviewPrivacyPolicyScreenBottom() {
    val privacyPolicyMarkdown = rememberAssetText("PRIVACY.md")

    PreviewPachliTheme {
        // TODO: When the Markdown library is a dependency
        // in core.ui this can be moved into PreviewPachliTheme.
        val markdownTypography = markdownTypography(
            h1 = MaterialTheme.typography.titleLarge,
            h2 = MaterialTheme.typography.titleMedium,
            h3 = MaterialTheme.typography.titleSmall,
            text = MaterialTheme.typography.bodyMedium,
            paragraph = MaterialTheme.typography.bodyMedium,
            ordered = MaterialTheme.typography.bodyMedium,
            bullet = MaterialTheme.typography.bodyMedium,
            list = MaterialTheme.typography.bodyMedium,
            textLink = TextLinkStyles(
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.primary,
                ).toSpanStyle(),
            ),
        )

        CompositionLocalProvider(LocalMarkdownTypography provides markdownTypography) {
            PrivacyPolicyScreen(
                markdownState = { parseMarkdown(privacyPolicyMarkdown) },
                scrollState = ScrollState(99999),
            )
        }
    }
}
