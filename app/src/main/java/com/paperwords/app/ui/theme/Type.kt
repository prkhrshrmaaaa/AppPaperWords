package com.paperwords.app.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.paperwords.app.R

val HeadlineFont = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display_italic, FontWeight.Normal, FontStyle.Italic)
)

val DMSansFont = FontFamily(
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans_italic, FontWeight.Normal, FontStyle.Italic)
)

val DecoFont = DMSansFont

data class QuoteFont(
    val label: String,
    val family: FontFamily,
    val style: FontStyle = FontStyle.Normal,
    val weight: FontWeight = FontWeight.Normal
)

val quoteFonts = listOf(
    QuoteFont("DM Sans Light", DMSansFont, FontStyle.Normal, FontWeight.Light),
    QuoteFont("DM Sans", DMSansFont, FontStyle.Normal, FontWeight.Normal),
    QuoteFont("DM Sans Medium", DMSansFont, FontStyle.Normal, FontWeight.Medium),
    QuoteFont("DM Sans Bold", DMSansFont, FontStyle.Normal, FontWeight.Bold),
    QuoteFont("DM Sans Italic", DMSansFont, FontStyle.Italic, FontWeight.Normal),
)
