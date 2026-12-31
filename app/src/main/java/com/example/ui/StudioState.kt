package com.example.ui

import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

enum class StudioAspectRatio(
    val label: String,
    val ratio: Float,
    val widthPx: Int,
    val heightPx: Int
) {
    SQUARE("1:1 Post", 1f, 1080, 1080),
    PORTRAIT("4:5 Feed", 4f / 5f, 1080, 1350),
    STORY("9:16 Story", 9f / 16f, 1080, 1920)
}

enum class StudioFont(
    val label: String,
    val fontFamily: FontFamily,
    @FontRes val fontRes: Int
) {
    PLAYFAIR("Playfair", PlayfairDisplayFontFamily, R.font.playfair_display),
    CINZEL("Cinzel", CinzelFontFamily, R.font.cinzel),
    DEVANAGARI("हिंदी Serif", NotoDevanagariFontFamily, R.font.noto_serif_devanagari),
    JAKARTA("Modern", PlusJakartaSansFontFamily, R.font.plus_jakarta_sans),
    SCRIPT("Cursive", DancingScriptFontFamily, R.font.dancing_script)
}

enum class StudioTextAlign(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right")
}

data class StudioBackground(
    val id: String,
    val label: String,
    val startColor: Color,
    val centerColor: Color,
    val endColor: Color,
    @DrawableRes val imageRes: Int? = null
)

object StudioPresets {
    val backgrounds: List<StudioBackground> = listOf(
        StudioBackground(
            id = "ART_ROYAL",
            label = "Gold Marble",
            startColor = Color(0xFF141118),
            centerColor = Color(0xFF0B0A0F),
            endColor = Color(0xFF1A140F),
            imageRes = R.drawable.img_bg_royal_attitude
        ),
        StudioBackground(
            id = "ART_RAIN",
            label = "Rain Rose",
            startColor = Color(0xFF121017),
            centerColor = Color(0xFF0B0A0F),
            endColor = Color(0xFF1F1016),
            imageRes = R.drawable.img_bg_broken_heart
        ),
        StudioBackground(
            id = "ART_MOON",
            label = "Palace Moon",
            startColor = Color(0xFF0D1429),
            centerColor = Color(0xFF0B0E18),
            endColor = Color(0xFF110F18),
            imageRes = R.drawable.img_bg_night_moon
        ),
        StudioBackground(
            id = "ART_LANTERN",
            label = "Royal Velvet",
            startColor = Color(0xFF1B1316),
            centerColor = Color(0xFF0B0A0F),
            endColor = Color(0xFF1E170F),
            imageRes = R.drawable.img_hero_royal
        ),
        StudioBackground(
            id = "OBSIDIAN_GOLD",
            label = "Obsidian",
            startColor = Color(0xFF1D1824),
            centerColor = Color(0xFF0D0B12),
            endColor = Color(0xFF211A0E)
        ),
        StudioBackground(
            id = "CRIMSON_NOIR",
            label = "Crimson",
            startColor = Color(0xFF471220),
            centerColor = Color(0xFF1B090F),
            endColor = Color(0xFF0B0709)
        ),
        StudioBackground(
            id = "MIDNIGHT_EMERALD",
            label = "Emerald",
            startColor = Color(0xFF10372F),
            centerColor = Color(0xFF0A1B18),
            endColor = Color(0xFF090C0C)
        ),
        StudioBackground(
            id = "ROYAL_PLUM",
            label = "Plum Dusk",
            startColor = Color(0xFF331B45),
            centerColor = Color(0xFF170D21),
            endColor = Color(0xFF0D0914)
        ),
        StudioBackground(
            id = "BRONZE_EMBER",
            label = "Bronze",
            startColor = Color(0xFF3B2413),
            centerColor = Color(0xFF1A100A),
            endColor = Color(0xFF0C0908)
        )
    )

    val textColors: List<Color> = listOf(
        Color(0xFFF6F0E4), // Warm Ivory
        Color(0xFFF5DC93), // Bright Gold
        Color(0xFFF09EB0), // Soft Rose
        Color(0xFFE05268), // Crimson
        Color(0xFFB3D5F0), // Moonlight Blue
        Color(0xFF9EE0CC)  // Mint Pearl
    )
}

data class StudioState(
    val text: String = "Toote hue dil ki khamoshi bhi ek shayari hoti hai,\nJo sabko sunayi nahi deti, bas mehsoos hoti hai.",
    val author: String = "Mahal Originals",
    val categoryLabel: String = "BROKEN HEART",
    val aspectRatio: StudioAspectRatio = StudioAspectRatio.SQUARE,
    val background: StudioBackground = StudioPresets.backgrounds.first(),
    val overlayDim: Float = 0.42f,
    val font: StudioFont = StudioFont.PLAYFAIR,
    val fontSizeSp: Float = 22f,
    val lineHeightMultiplier: Float = 1.45f,
    val letterSpacingSp: Float = 0.4f,
    val textAlign: StudioTextAlign = StudioTextAlign.CENTER,
    val textColor: Color = StudioPresets.textColors.first(),
    val isBold: Boolean = false,
    val showGoldFrame: Boolean = true,
    val showAuthor: Boolean = true,
    val showWatermark: Boolean = true,
    val showCategoryTag: Boolean = true
)
