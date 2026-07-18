package com.paperwords.app

import androidx.compose.ui.graphics.Color

/**
 * Mirrors the website's POSTER_PALETTES array: a solid background color plus
 * matching text colors (quote / meta / rule / deco).
 */
data class PosterPalette(
    val background: Color,
    val quoteColor: Color,
    val metaColor: Color,
    val ruleColor: Color,
    val decoColor: Color,
)

val posterPalettes = listOf(
    PosterPalette(Color(0xFFFF006E), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFF8338EC), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFFFB5607), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFFFFBE0B), Color(0xFF1A0A00), Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.1f)),
    PosterPalette(Color(0xFF3A86FF), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFF06D6A0), Color(0xFF0A1F1A), Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.1f)),
    PosterPalette(Color(0xFFEF233C), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFF0077B6), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFF007F5F), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFFB5179E), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
    PosterPalette(Color(0xFF1A1208), Color(0xFFF5F0E8), Color(0xFFF5F0E8).copy(alpha = 0.6f), Color(0xFFF5F0E8).copy(alpha = 0.3f), Color.White.copy(alpha = 0.09f)),
    PosterPalette(Color(0xFFD62828), Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f)),
)

/** Picks a random palette index, avoiding repeating [excludeIndex] when possible — mirrors applyPalette(). */
fun randomPaletteIndex(excludeIndex: Int): Int {
    if (posterPalettes.size <= 1) return 0
    var idx: Int
    do {
        idx = posterPalettes.indices.random()
    } while (idx == excludeIndex)
    return idx
}

/**
 * Auto-detects light vs dark text for a custom background color, same perceived-luminance
 * formula as the website's applyCustomColour().
 */
fun deriveColorsFromBackground(bg: Color): PosterPalette {
    val lum = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    val isDark = lum < 0.55f
    return if (isDark) {
        PosterPalette(bg, Color.White, Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f))
    } else {
        PosterPalette(bg, Color(0xFF1A0A00), Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.1f))
    }
}

/** Parses a "#RRGGBB" hex string, auto-prepending "#" if missing. Returns null if invalid. */
fun parseHexColor(input: String): Color? {
    val cleaned = if (input.startsWith("#")) input else "#$input"
    if (!Regex("^#([0-9A-Fa-f]{6})$").matches(cleaned)) return null
    return try {
        Color(android.graphics.Color.parseColor(cleaned))
    } catch (e: IllegalArgumentException) {
        null
    }
}

/** Formats a Color back to "#RRGGBB" for display in the hex field. */
fun Color.toHexString(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}
