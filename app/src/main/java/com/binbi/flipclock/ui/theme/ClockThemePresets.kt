package com.binbi.flipclock.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Theme presets shared across Android and Web. The Android app now keeps the same public
 * theme surface as the Web version: Paper Desk, Classic Black, and Pure Black.
 */
object ClockThemePresets {

    val PaperDesk = ClockTheme(
        id = "paper_desk",
        displayName = "Paper Desk",
        background = Color(0xFFF4ECDF),
        card = Color(0xFFFFFDF8),
        digit = Color(0xFF26231F),
        date = Color(0xFF6F6253),
        signature = Color(0xFF4A4036),
        accent = Color(0xFF7B5A35),
        outline = Color(0xFFD7C9B6),
    )

    val ClassicBlack = ClockTheme(
        id = "classic_black",
        displayName = "Classic Black",
        background = Color(0xFF000000),
        card = Color(0xFF1B1B1B),
        digit = Color(0xFFFFFFFF),
        date = Color(0xFFFFFFFF),
        signature = Color(0xFFFFFFFF),
        accent = Color(0xFFFFFFFF),
        outline = Color(0xFF3F3F3F),
    )

    val PureBlack = ClockTheme(
        id = "pure_black",
        displayName = "Pure Black",
        background = Color(0xFF000000),
        card = Color(0xFF101012),
        digit = Color(0xFFDADAE0),
        date = Color(0xFF76767D),
        signature = Color(0xFF8A8A92),
        accent = Color(0xFFDADAE0),
        outline = Color(0xFF25252A),
    )

    val all: List<ClockTheme> = listOf(ClassicBlack, PaperDesk, PureBlack)

    fun byId(id: String): ClockTheme =
        when (id) {
            "paper_desk" -> PaperDesk
            "classic_black" -> ClassicBlack
            "pure_black" -> PureBlack
            else -> ClassicBlack
        }
}
