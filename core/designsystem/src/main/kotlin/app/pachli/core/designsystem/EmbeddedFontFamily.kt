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

package app.pachli.core.designsystem

import androidx.annotation.FontRes
import androidx.annotation.StyleRes
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

enum class EmbeddedFontFamily(@FontRes val font: Int, @StyleRes val style: Int) {
    DEFAULT(-1, -1),
    ATKINSON_HYPERLEGIBLE_NEXT(R.font.atkinson_hyperlegible_next, R.style.FontAtkinsonHyperlegibleNext),
    COMICNEUE(R.font.comicneue, R.style.FontComicNeue),
    ESTEDAD(R.font.estedad, R.style.FontEstedad),
    LEXEND(R.font.lexend, R.style.FontLexend),
    LUCIOLE(R.font.luciole, R.style.FontLuciole),
    OPENDYSLEXIC(R.font.opendyslexic, R.style.FontOpenDyslexic),
    ;

    companion object {
        fun from(s: String?): EmbeddedFontFamily {
            s ?: return DEFAULT

            return try {
                valueOf(s.uppercase())
            } catch (_: Throwable) {
                DEFAULT
            }
        }
    }
}

// Compose can't load XML font definitions, they have to duplicated in
// code.

// Equivalent to res/font/atkinson_hyperlegible_next.xml
private val AtkinsonHyperlegibleFontFamily = FontFamily(
    Font(R.font.atkinson_hyperlegible_next_extralight, FontWeight.ExtraLight),
    Font(R.font.atkinson_hyperlegible_next_extralightitalic, FontWeight.ExtraLight, style = FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_next_light, FontWeight.Light),
    Font(R.font.atkinson_hyperlegible_next_lightitalic, FontWeight.Light, style = FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_next_regular),
    Font(R.font.atkinson_hyperlegible_next_regularitalic, style = FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_next_medium, FontWeight.Medium),
    Font(R.font.atkinson_hyperlegible_next_mediumitalic, FontWeight.Medium, style = FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_next_semibold, FontWeight.SemiBold),
    Font(R.font.atkinson_hyperlegible_next_semibolditalic, FontWeight.SemiBold, style = FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_next_bold, FontWeight.Bold),
    Font(R.font.atkinson_hyperlegible_next_bolditalic, FontWeight.Bold, style = FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_next_extrabold, FontWeight.ExtraBold),
    Font(R.font.atkinson_hyperlegible_next_extrabolditalic, FontWeight.ExtraBold, style = FontStyle.Italic),
)

// Equivalent to res/font/comicneue.xml
private val ComicNeueFontFamily = FontFamily(
    Font(R.font.comicneue_light, weight = FontWeight.Light),
    Font(R.font.comicneue_lightitalic, weight = FontWeight.Light, style = FontStyle.Italic),
    Font(R.font.comicneue_regular, weight = FontWeight.Normal),
    Font(R.font.comicneue_bold, weight = FontWeight.Bold),
    Font(R.font.comicneue_italic, style = FontStyle.Italic),
    Font(R.font.comicneue_bolditalic, weight = FontWeight.Bold, style = FontStyle.Italic),
)

// Equivalent to res/font/estedad.xml
private val EstedadFontFamily = FontFamily(
    Font(R.font.estedad_thin, FontWeight.Thin),
    Font(R.font.estedad_extralight, FontWeight.ExtraLight),
    Font(R.font.estedad_light, FontWeight.Light),
    Font(R.font.estedad_regular, FontWeight.Normal),
    Font(R.font.estedad_medium, FontWeight.Medium),
    Font(R.font.estedad_semibold, FontWeight.SemiBold),
    Font(R.font.estedad_bold, FontWeight.Bold),
    Font(R.font.estedad_extrabold, FontWeight.ExtraBold),
    Font(R.font.estedad_black, FontWeight.Black),
)

// Equivalent to res/font/lexend.xml
private val LexendFontFamily = FontFamily(
    Font(R.font.lexend_thin, FontWeight.Thin),
    Font(R.font.lexend_extralight, FontWeight.ExtraLight),
    Font(R.font.lexend_light, FontWeight.Light),
    Font(R.font.lexend_regular, FontWeight.Normal),
    Font(R.font.lexend_medium, FontWeight.Medium),
    Font(R.font.lexend_semibold, FontWeight.SemiBold),
    Font(R.font.lexend_bold, FontWeight.Bold),
    Font(R.font.lexend_extrabold, FontWeight.ExtraBold),
    Font(R.font.lexend_black, FontWeight.Black),
)

// Equivalent to res/font/luciole.xml
private val LucioleFontFamily = FontFamily(
    Font(R.font.luciole_regular, FontWeight.Normal),
    Font(R.font.luciole_regular_italic, FontWeight.Normal, style = FontStyle.Italic),
    Font(R.font.luciole_bold, FontWeight.Bold),
    Font(R.font.luciole_bold_italic, FontWeight.Bold, style = FontStyle.Italic),
)

// Equivalent to res/font/opendyslexic.xml
private val OpenDyslexicFontFamily = FontFamily(
    Font(R.font.opendyslexic_regular, FontWeight.Normal),
    Font(R.font.opendyslexic_italic, FontWeight.Normal, style = FontStyle.Italic),
    Font(R.font.opendyslexic_bold, FontWeight.Bold),
    Font(R.font.opendyslexic_bold_italic, FontWeight.Bold, style = FontStyle.Italic),

)

fun EmbeddedFontFamily.toFontFamily() = when (this) {
    EmbeddedFontFamily.DEFAULT -> null
    EmbeddedFontFamily.ATKINSON_HYPERLEGIBLE_NEXT -> AtkinsonHyperlegibleFontFamily
    EmbeddedFontFamily.COMICNEUE -> ComicNeueFontFamily
    EmbeddedFontFamily.ESTEDAD -> EstedadFontFamily
    EmbeddedFontFamily.LEXEND -> LexendFontFamily
    EmbeddedFontFamily.LUCIOLE -> LucioleFontFamily
    EmbeddedFontFamily.OPENDYSLEXIC -> OpenDyslexicFontFamily
}
