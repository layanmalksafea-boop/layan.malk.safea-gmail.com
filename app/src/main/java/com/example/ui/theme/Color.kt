package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class PixoThemeId(
    val titleAr: String,
    val subtitleAr: String,
    val isDark: Boolean,
    val previewBg: Color,
    val previewAccent: Color,
    val previewSecondary: Color
) {
    CINEMATIC_NIGHT(
        titleAr = "ليلي سينمائي",
        subtitleAr = "الافتراضي • تدرج أزرق وبنفسجي",
        isDark = true,
        previewBg = Color(0xFF0B0F1A),
        previewAccent = Color(0xFF3B82F6),
        previewSecondary = Color(0xFF8B5CF6)
    ),
    AMOLED_BLACK(
        titleAr = "أسود AMOLED",
        subtitleAr = "سواد تام • لمسات سماوية",
        isDark = true,
        previewBg = Color(0xFF000000),
        previewAccent = Color(0xFF22D3EE),
        previewSecondary = Color(0xFF06B6D4)
    ),
    PURE_LIGHT(
        titleAr = "نهاري نقي",
        subtitleAr = "مضيء • أزرق عصري نقي",
        isDark = false,
        previewBg = Color(0xFFF8FAFC),
        previewAccent = Color(0xFF2563EB),
        previewSecondary = Color(0xFF4F46E5)
    ),
    WARM_SUNSET(
        titleAr = "غروب دافئ",
        subtitleAr = "بنفسجي عميق • لمسات برتقالية",
        isDark = true,
        previewBg = Color(0xFF18121E),
        previewAccent = Color(0xFFF97316),
        previewSecondary = Color(0xFFFB7185)
    ),
    TECH_EMERALD(
        titleAr = "زمردي تقني",
        subtitleAr = "داكن حيوي • أخضر زمردي",
        isDark = true,
        previewBg = Color(0xFF071412),
        previewAccent = Color(0xFF10B981),
        previewSecondary = Color(0xFF14B8A6)
    ),
    LUXURY_GOLD(
        titleAr = "ذهبي فاخر",
        subtitleAr = "فحمي دافئ • بريق ذهبي",
        isDark = true,
        previewBg = Color(0xFF11100E),
        previewAccent = Color(0xFFEAB308),
        previewSecondary = Color(0xFFF59E0B)
    );

    companion object {
        fun fromKey(key: String?): PixoThemeId =
            entries.firstOrNull { it.name == key } ?: CINEMATIC_NIGHT
    }
}

// Cinematic Night tokens
val NightBg = Color(0xFF0B0F1A)
val NightSurface = Color(0xFF121826)
val NightSurfaceVariant = Color(0xFF1A2236)
val NightPrimary = Color(0xFF3B82F6)
val NightSecondary = Color(0xFF8B5CF6)
val NightOutline = Color(0xFF28344E)

// AMOLED tokens
val AmoledBg = Color(0xFF000000)
val AmoledSurface = Color(0xFF0A0D10)
val AmoledSurfaceVariant = Color(0xFF12181E)
val AmoledPrimary = Color(0xFF22D3EE)
val AmoledSecondary = Color(0xFF0EA5E9)
val AmoledOutline = Color(0xFF1E2B33)

// Pure Light tokens
val LightBg = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEFF3F8)
val LightPrimary = Color(0xFF2563EB)
val LightSecondary = Color(0xFF4F46E5)
val LightOutline = Color(0xFFCBD5E1)

// Warm Sunset tokens
val SunsetBg = Color(0xFF18121E)
val SunsetSurface = Color(0xFF221A2B)
val SunsetSurfaceVariant = Color(0xFF2D2238)
val SunsetPrimary = Color(0xFFF97316)
val SunsetSecondary = Color(0xFFEC4899)
val SunsetOutline = Color(0xFF3F304D)

// Tech Emerald tokens
val EmeraldBg = Color(0xFF071412)
val EmeraldSurface = Color(0xFF0D201D)
val EmeraldSurfaceVariant = Color(0xFF142E29)
val EmeraldPrimary = Color(0xFF10B981)
val EmeraldSecondary = Color(0xFF06B6D4)
val EmeraldOutline = Color(0xFF1F423B)

// Luxury Gold tokens
val GoldBg = Color(0xFF11100E)
val GoldSurface = Color(0xFF1A1814)
val GoldSurfaceVariant = Color(0xFF25221C)
val GoldPrimary = Color(0xFFEAB308)
val GoldSecondary = Color(0xFFF59E0B)
val GoldOutline = Color(0xFF3B3528)
