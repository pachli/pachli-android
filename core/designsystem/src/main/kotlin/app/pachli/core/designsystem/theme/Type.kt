package app.pachli.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em

fun getDynamicTypography(fontFamily: FontFamily? = null): Typography {
    val defaultTypography = Typography()

    // Material 3's default letter spacing gives everything a very specific,
    // slightly too-open look. Reset to 0 for a tighter feel.
    val defaultLetterSpacing = 0.em

    return Typography(
        displayLarge = defaultTypography.displayLarge.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        displayMedium = defaultTypography.displayMedium.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        displaySmall = defaultTypography.displaySmall.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        headlineLarge = defaultTypography.headlineLarge.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        headlineMedium = defaultTypography.headlineMedium.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        headlineSmall = defaultTypography.headlineSmall.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        titleLarge = defaultTypography.titleLarge.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        titleMedium = defaultTypography.titleMedium.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        titleSmall = defaultTypography.titleSmall.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        bodyLarge = defaultTypography.bodyLarge.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        bodyMedium = defaultTypography.bodyMedium.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        bodySmall = defaultTypography.bodySmall.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        labelLarge = defaultTypography.labelLarge.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        labelMedium = defaultTypography.labelMedium.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
        labelSmall = defaultTypography.labelSmall.copy(
            fontFamily = fontFamily,
            letterSpacing = defaultLetterSpacing,
        ),
    )
}
