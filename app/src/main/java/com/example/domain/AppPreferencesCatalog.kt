package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R

data class AppIconOption(
    val id: String,
    val arabicName: String,
    val aliasClassName: String,
    @DrawableRes val previewRes: Int
)

object AppIconCatalog {
    val options: List<AppIconOption> = listOf(
        AppIconOption(
            id = "emerald",
            arabicName = "زمردي (الافتراضي)",
            aliasClassName = "com.example.LauncherEmerald",
            previewRes = R.drawable.ic_almuazzin_logo
        ),
        AppIconOption(
            id = "navy",
            arabicName = "كحلي ملكي",
            aliasClassName = "com.example.LauncherNavy",
            previewRes = R.drawable.ic_almuazzin_navy
        ),
        AppIconOption(
            id = "sand",
            arabicName = "رملي دافئ",
            aliasClassName = "com.example.LauncherSand",
            previewRes = R.drawable.ic_almuazzin_sand
        ),
        AppIconOption(
            id = "charcoal",
            arabicName = "أسود وقور",
            aliasClassName = "com.example.LauncherCharcoal",
            previewRes = R.drawable.ic_almuazzin_charcoal
        )
    )

    fun findById(id: String): AppIconOption =
        options.firstOrNull { it.id == id } ?: options.first()
}

data class IslamicBackgroundOption(
    val id: String,
    val arabicName: String,
    @DrawableRes val drawableRes: Int?
)

object IslamicBackgroundCatalog {
    val options: List<IslamicBackgroundOption> = listOf(
        IslamicBackgroundOption(
            id = "mosque_twilight",
            arabicName = "المسجد عند الغسق",
            drawableRes = R.drawable.img_hero_mosque_pattern
        ),
        IslamicBackgroundOption(
            id = "kaaba_night",
            arabicName = "الكعبة المشرفة ليلاً",
            drawableRes = R.drawable.img_bg_kaaba_night
        ),
        IslamicBackgroundOption(
            id = "andalus_arch",
            arabicName = "الأقواس الأندلسية",
            drawableRes = R.drawable.img_bg_andalus_arch
        ),
        IslamicBackgroundOption(
            id = "quran_ornament",
            arabicName = "زخارف المصحف الشريف",
            drawableRes = R.drawable.img_quran_header
        ),
        IslamicBackgroundOption(
            id = "emerald_gradient",
            arabicName = "تدرّج زمردي هادئ",
            drawableRes = null
        )
    )

    fun findById(id: String): IslamicBackgroundOption =
        options.firstOrNull { it.id == id } ?: options.first()
}

data class AppLanguageOption(
    val code: String,
    val nativeName: String,
    val arabicName: String,
    val isRtl: Boolean
)

/**
 * Top 15 world languages with Arabic first, as requested.
 */
object AppLanguageCatalog {
    val options: List<AppLanguageOption> = listOf(
        AppLanguageOption("ar", "العربية", "العربية", true),
        AppLanguageOption("en", "English", "الإنجليزية", false),
        AppLanguageOption("zh", "中文", "الصينية", false),
        AppLanguageOption("hi", "हिन्दी", "الهندية", false),
        AppLanguageOption("es", "Español", "الإسبانية", false),
        AppLanguageOption("fr", "Français", "الفرنسية", false),
        AppLanguageOption("bn", "বাংলা", "البنغالية", false),
        AppLanguageOption("pt", "Português", "البرتغالية", false),
        AppLanguageOption("ru", "Русский", "الروسية", false),
        AppLanguageOption("ur", "اردو", "الأردية", true),
        AppLanguageOption("id", "Bahasa Indonesia", "الإندونيسية", false),
        AppLanguageOption("de", "Deutsch", "الألمانية", false),
        AppLanguageOption("tr", "Türkçe", "التركية", false),
        AppLanguageOption("ja", "日本語", "اليابانية", false),
        AppLanguageOption("fa", "فارسی", "الفارسية", true)
    )

    fun findByCode(code: String): AppLanguageOption =
        options.firstOrNull { it.code == code } ?: options.first()
}
