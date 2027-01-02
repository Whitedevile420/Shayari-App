package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class ShayariCategory(
    val id: String,
    val title: String,
    val hindiLabel: String,
    val subtitle: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val icon: ImageVector,
    @DrawableRes val backdropRes: Int,
    val isInstagramCategory: Boolean = false
) {
    BROKEN_HEART(
        id = "BROKEN_HEART",
        title = "Broken Heart",
        hindiLabel = "टूटा दिल • दर्द",
        subtitle = "Heartbreak & deep pain",
        accentColor = Color(0xFFD94A60),
        secondaryColor = Color(0xFF471622),
        icon = Icons.Rounded.HeartBroken,
        backdropRes = R.drawable.img_bg_broken_heart
    ),
    ROYAL(
        id = "ROYAL",
        title = "Royal & Nawabi",
        hindiLabel = "रॉयल • नवाबी",
        subtitle = "Shahi andaaz & prestige",
        accentColor = Color(0xFFDFB858),
        secondaryColor = Color(0xFF332612),
        icon = Icons.Rounded.WorkspacePremium,
        backdropRes = R.drawable.img_bg_royal_attitude
    ),
    ATTITUDE(
        id = "ATTITUDE",
        title = "Attitude",
        hindiLabel = "एटीट्यूड • दमदार",
        subtitle = "Bold, fearless & fierce",
        accentColor = Color(0xFFE08B3E),
        secondaryColor = Color(0xFF3A2011),
        icon = Icons.Rounded.LocalFireDepartment,
        backdropRes = R.drawable.img_bg_royal_attitude
    ),
    SAD(
        id = "SAD",
        title = "Sad Poetry",
        hindiLabel = "उदास शायरी • ग़म",
        subtitle = "Quiet sorrow & rain",
        accentColor = Color(0xFF7D9AD4),
        secondaryColor = Color(0xFF1A253B),
        icon = Icons.Rounded.WaterDrop,
        backdropRes = R.drawable.img_bg_broken_heart
    ),
    BEWAFA(
        id = "BEWAFA",
        title = "Bewafa & Dhoka",
        hindiLabel = "बेवफ़ा • धोखा",
        subtitle = "Betrayal & cold goodbyes",
        accentColor = Color(0xFFBC688E),
        secondaryColor = Color(0xFF361A28),
        icon = Icons.Rounded.BrokenImage,
        backdropRes = R.drawable.img_bg_broken_heart
    ),
    TANHAAI(
        id = "TANHAAI",
        title = "Tanhaai & Yaadein",
        hindiLabel = "तन्हाई • यादें",
        subtitle = "Midnight solitude & memory",
        accentColor = Color(0xFF9C7CD1),
        secondaryColor = Color(0xFF231A38),
        icon = Icons.Rounded.NightsStay,
        backdropRes = R.drawable.img_bg_night_moon
    ),
    LOVE(
        id = "LOVE",
        title = "Ishq & Mohabbat",
        hindiLabel = "इश्क़ • मोहब्बत",
        subtitle = "Timeless velvet romance",
        accentColor = Color(0xFFE26D85),
        secondaryColor = Color(0xFF3C1722),
        icon = Icons.Rounded.Favorite,
        backdropRes = R.drawable.img_hero_royal
    ),
    INSTA_ROYAL(
        id = "INSTA_ROYAL",
        title = "IG Royal Posts",
        hindiLabel = "इंस्टा रॉयल",
        subtitle = "King & Queen feed captions",
        accentColor = Color(0xFFF0CB6E),
        secondaryColor = Color(0xFF352A14),
        icon = Icons.Rounded.Diamond,
        backdropRes = R.drawable.img_bg_royal_attitude,
        isInstagramCategory = true
    ),
    INSTA_ATTITUDE(
        id = "INSTA_ATTITUDE",
        title = "IG Attitude",
        hindiLabel = "इंस्टा एटीट्यूड",
        subtitle = "Short punchy reel & bio lines",
        accentColor = Color(0xFFE65C8A),
        secondaryColor = Color(0xFF381626),
        icon = Icons.Rounded.CameraAlt,
        backdropRes = R.drawable.img_bg_royal_attitude,
        isInstagramCategory = true
    ),
    ZINDAGI(
        id = "ZINDAGI",
        title = "Zindagi & Soch",
        hindiLabel = "ज़िन्दगी • हक़ीक़त",
        subtitle = "Wisdom, rise & self-worth",
        accentColor = Color(0xFF4CA892),
        secondaryColor = Color(0xFF142E28),
        icon = Icons.Rounded.SelfImprovement,
        backdropRes = R.drawable.img_bg_night_moon
    ),
    MOTIVATIONAL(
        id = "MOTIVATIONAL",
        title = "Motivational",
        hindiLabel = "मोटिवेशनल • हौसला",
        subtitle = "Success, hustle & rising strong",
        accentColor = Color(0xFFF0A840),
        secondaryColor = Color(0xFF36250F),
        icon = Icons.Rounded.EmojiEvents,
        backdropRes = R.drawable.img_bg_royal_attitude
    ),
    TWO_LINE(
        id = "TWO_LINE",
        title = "Two-Line Status",
        hindiLabel = "दो लाइन स्टेटस",
        subtitle = "Crisp WhatsApp status hits",
        accentColor = Color(0xFFCBB17B),
        secondaryColor = Color(0xFF2B2418),
        icon = Icons.Rounded.FormatQuote,
        backdropRes = R.drawable.img_hero_royal,
        isInstagramCategory = true
    ),
    CUSTOM(
        id = "CUSTOM",
        title = "Apni Shayari",
        hindiLabel = "मेरी क़लम",
        subtitle = "Your personal notebook",
        accentColor = Color(0xFFBFA0F0),
        secondaryColor = Color(0xFF271D38),
        icon = Icons.Rounded.AutoAwesome,
        backdropRes = R.drawable.img_bg_night_moon
    );

    companion object {
        fun fromId(id: String): ShayariCategory =
            entries.find { it.id == id } ?: BROKEN_HEART

        val browsableCategories: List<ShayariCategory>
            get() = entries.filter { it != CUSTOM }
    }
}

enum class ShayariLanguage(val code: String, val label: String) {
    ALL("ALL", "All"),
    HINGLISH("HINGLISH", "Hinglish"),
    HINDI("HI", "हिंदी")
}
