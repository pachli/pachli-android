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

package app.pachli.feature.about

import android.os.Build
import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.pachli.core.data.repository.Loadable
import app.pachli.core.data.repository.getOrNull
import app.pachli.core.designsystem.theme.ThemePreviews
import app.pachli.core.designsystem.theme.androidAttrTextColorTertiary
import app.pachli.core.designsystem.theme.pachliColors
import app.pachli.core.ui.components.PreviewPachliTheme
import app.pachli.core.ui.components.VerticalScrollbar
import com.composeunstyled.UnstyledIcon
import com.composeunstyled.rememberScrollbarState

/**
 * Shows the "About" screen, with a button that calls
 * [onCopyToClipboard] with app and device information when
 * clicked.
 *
 * @param uiState
 * @param modifier
 * @param onCopyToClipboard Called with text to copy to the
 * clipboard
 */
@Composable
internal fun AboutScreen(
    uiState: () -> AboutFragmentViewModel.UiState?,
    onCopyToClipboard: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.androidAttrTextColorTertiary,
    ) {
        SelectionContainer {
            AboutContent(
                uiState,
                onCopyToClipboard = onCopyToClipboard,
            )
        }
    }
}

/**
 * Shows the "About" screen, with a button that calls
 * [onCopyToClipboard] with app and device information when
 * clicked.
 *
 * @param uiState
 * @param modifier
 * @param onCopyToClipboard Called with text to copy to the
 * clipboard
 */
@Composable
private fun AboutContent(
    uiState: () -> AboutFragmentViewModel.UiState?,
    onCopyToClipboard: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState = uiState() ?: return

    val localUriHandler = LocalUriHandler.current

    val version = stringResource(R.string.about_app_version, stringResource(R.string.app_name), uiState.versionName)

    val deviceInfo = stringResource(
        R.string.about_device_info,
        Build.MANUFACTURER,
        Build.MODEL,
        Build.VERSION.RELEASE,
        Build.VERSION.SDK_INT,
    )

    val scrollState = rememberScrollState()
    val scrollbarState = rememberScrollbarState(scrollState)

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
            Text(
                text = version,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )

            Column {
                Text(
                    text = stringResource(R.string.about_device_info_title),
                    style = MaterialTheme.typography.titleMedium,
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = deviceInfo,
                    style = MaterialTheme.typography.bodyMedium,

                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.about_account_info_title),
                    style = MaterialTheme.typography.titleMedium,

                )

                uiState.accountInfo.getOrNull()?.let { accountInfo ->
                    Row(Modifier.widthIn(max = 300.dp)) {
                        val accountInfoString = stringResource(
                            R.string.about_account_info,
                            accountInfo.username,
                            accountInfo.domain,
                            accountInfo.serverVersion,
                        )
                        Text(
                            text = accountInfoString,
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 600.dp)
                                .padding(top = 4.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        IconButton(
                            onClick = {
                                onCopyToClipboard(
                                    "$version\n\nDevice: $deviceInfo\n\nAccount:\n\n$accountInfoString",
                                )
                            },
                            modifier = Modifier.testTag("CopyToClipboard"),
                        ) {
                            UnstyledIcon(
                                painterResource(app.pachli.core.ui.R.drawable.ic_content_copy_24),
                                contentDescription = stringResource(R.string.about_copy),
                                tint = pachliColors.colorControlNormal,
                            )
                        }
                    }
                } ?: CircularProgressIndicator(
                    modifier = Modifier.padding(4.dp),
                )
            }

            if (uiState.customInstance.isNotBlank()) {
                Text(
                    text = stringResource(R.string.about_powered_by_pachli),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Text(
                text = AnnotatedString.fromHtml(
                    htmlString = stringResource(R.string.about_nivenly_foundation),
                    linkStyles = TextLinkStyles(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = if (uiState.underlineLinks) TextDecoration.Underline else null,
                        ),
                    ),
                ),
                style = MaterialTheme.typography.bodyMedium,

            )

            Text(
                text = addLinks(
                    text = stringResource(R.string.about_pachli_license),
                    underline = uiState.underlineLinks,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )

            Text(
                text = addLinks(
                    text = stringResource(R.string.about_project_site),
                    underline = uiState.underlineLinks,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )

            Text(
                text = addLinks(
                    text = stringResource(R.string.about_bug_feature_request_site),
                    underline = uiState.underlineLinks,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )

            DisableSelection {
                PachliAppButton(
                    text = stringResource(R.string.about_pachli_account),
                    onClick = { localUriHandler.openUri(BuildConfig.SUPPORT_ACCOUNT_URL) },
                )
            }

            // TODO: Hack to ensure the button above clears the navigation bars.
            // Necessary while the "About" code is a mix of Fragments and Compose.
            // When it's all Compose then Compose edge-to-edge support can be used.
            Spacer(Modifier.requiredHeight(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
        }

        VerticalScrollbar(
            scrollbarState = scrollbarState,
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }
}

@ThemePreviews
@Composable
internal fun PreviewAboutScreen() {
    PreviewPachliTheme {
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
            onCopyToClipboard = {},
        )
    }
}

/**
 * Displays [text] in a button styled like @style/AppButton.
 *
 * - Min. width of 88dp
 * - Rounded corners @ 4dp
 * - Slight elevation
 * - Horizontal and vertical padding on the content.
 *
 * @param text Text to display in the button
 * @param modifier
 * @param onClick
 */
@Composable
internal fun PachliAppButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    // Note: ElevatedButton not used, as that defaults to different colours.
    // Easier to set some elevation on this button.
    Button(
        modifier = modifier
            .widthIn(min = 88.dp)
            .clip(RoundedCornerShape(4.dp)),
        shape = RoundedCornerShape(4.dp),
        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 2.dp),
        contentPadding = PaddingValues(horizontal = dimensionResource(app.pachli.core.designsystem.R.dimen.text_content_margin), vertical = 8.dp),
        onClick = onClick,
    ) {
        PachliAppButtonText(text = text)
    }
}

/**
 * Displays [text] styled to appear in a [Button].
 *
 * @param text Text to style.
 * @param modifier
 */
@Composable
fun PachliAppButtonText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        ),
    )
}

/**
 * Returns an [AnnotatedString] from [text] where content in [text] that
 * matches [Patterns.WEB_URL] (i.e., bare links) is wrapped in
 * [LinkAnnotation].
 *
 * @param text Text to process.
 * @param underline True if found links should be underlined.
 * @param linkColor Color to use for links.
 */
@Composable
fun addLinks(
    text: String,
    underline: Boolean,
    linkColor: Color = MaterialTheme.colorScheme.primary,
): AnnotatedString {
    val annotatedString = remember(text, underline, linkColor) {
        val linkStyles = TextLinkStyles(
            style = SpanStyle(
                color = linkColor,
                textDecoration = if (underline) TextDecoration.Underline else null,
            ),
        )

        buildAnnotatedString {
            val matcher = Patterns.WEB_URL.matcher(text)
            var lastMatchEnd = 0

            // Loop through all found URLs in the dynamic text
            while (matcher.find()) {
                val start = matcher.start()
                val end = matcher.end()

                // Append the text before the URL
                if (start > lastMatchEnd) {
                    append(text.substring(lastMatchEnd, start))
                }

                // Append the URL wrapped in LinkAnnotation
                val url = text.substring(start, end)
                withLink(LinkAnnotation.Url(url = url, styles = linkStyles)) {
                    append(url)
                }

                lastMatchEnd = end
            }

            // Append any remaining text after the last URL match
            if (lastMatchEnd < text.length) {
                append(text.substring(lastMatchEnd))
            }
        }
    }
    return annotatedString
}
