package com.example.domain

enum class CalculationMethod(
    val id: String,
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int? = null
) {
    UMM_AL_QURA("UMM_AL_QURA", "أم القرى (مكة المكرمة)", 18.5, null, 90),
    MWL("MWL", "رابطة العالم الإسلامي", 18.0, 17.0),
    EGYPT("EGYPT", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    KARACHI("KARACHI", "جامعة العلوم الإسلامية (كراتشي)", 18.0, 18.0),
    ISNA("ISNA", "الجمعية الإسلامية لأمريكا الشمالية", 15.0, 15.0);

    companion object {
        fun fromId(raw: String): CalculationMethod =
            entries.firstOrNull { it.id == raw } ?: UMM_AL_QURA
    }
}

enum class AsrMethod(val id: String, val arabicName: String, val shadowFactor: Double) {
    STANDARD("STANDARD", "الجمهور (شافعي، مالكي، حنبلي)", 1.0),
    HANAFI("HANAFI", "الحنفي", 2.0);

    companion object {
        fun fromId(raw: String): AsrMethod =
            entries.firstOrNull { it.id == raw } ?: STANDARD
    }
}

enum class AlertMode(val id: String, val arabicName: String) {
    SOUND("SOUND", "صوت الأذان"),
    VIBRATE("VIBRATE", "اهتزاز فقط"),
    SILENT("SILENT", "صامت");

    companion object {
        fun fromId(raw: String): AlertMode =
            entries.firstOrNull { it.id == raw } ?: SOUND
    }
}

enum class AppThemeId(val id: String, val arabicName: String, val subtitle: String) {
    ISLAMIC_GREEN("ISLAMIC_GREEN", "أخضر إسلامي", "زمردي هادئ مع لمسات ذهبية"),
    CALM_DAY("CALM_DAY", "نهاري هادئ", "سماوي مريح للقراءة نهاراً"),
    MIDNIGHT_DARK("MIDNIGHT_DARK", "ليلي داكن", "مريح للعينين في الإضاءة المنخفضة"),
    WARM_SAND("WARM_SAND", "رملي دافئ", "ألوان ترابية دافئة وأصيلة");

    companion object {
        fun fromId(raw: String): AppThemeId =
            entries.firstOrNull { it.id == raw } ?: ISLAMIC_GREEN
    }
}

enum class PrayerType(val id: String, val arabicName: String, val isObligatory: Boolean) {
    FAJR("fajr", "الفجر", true),
    SUNRISE("sunrise", "الشروق", false),
    DHUHR("dhuhr", "الظهر", true),
    ASR("asr", "العصر", true),
    MAGHRIB("maghrib", "المغرب", true),
    ISHA("isha", "العشاء", true);

    companion object {
        fun fromId(raw: String): PrayerType =
            entries.firstOrNull { it.id == raw } ?: FAJR
    }
}

data class PrayerOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun get(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    fun withDelta(type: PrayerType, delta: Int): PrayerOffsets {
        val clamp: (Int) -> Int = { (it + delta).coerceIn(-60, 60) }
        return when (type) {
            PrayerType.FAJR -> copy(fajr = clamp(fajr))
            PrayerType.SUNRISE -> copy(sunrise = clamp(sunrise))
            PrayerType.DHUHR -> copy(dhuhr = clamp(dhuhr))
            PrayerType.ASR -> copy(asr = clamp(asr))
            PrayerType.MAGHRIB -> copy(maghrib = clamp(maghrib))
            PrayerType.ISHA -> copy(isha = clamp(isha))
        }
    }
}

data class PrayerTimeEntry(
    val type: PrayerType,
    val minutesFromMidnight: Int,
    val timeMillis: Long,
    val isNext: Boolean = false
)

data class CityOption(
    val id: String,
    val arabicName: String,
    val countryName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
)

data class MuazzinOption(
    val id: String,
    val arabicName: String,
    val origin: String,
    val rawResName: String
)

object MuazzinCatalog {
    val options = listOf(
        MuazzinOption("adhan_makkah", "أذان المسجد الحرام", "مكة المكرمة", "adhan_makkah"),
        MuazzinOption("adhan_alafasy", "الشيخ مشاري راشد العفاسي", "الكويت", "adhan_alafasy"),
        MuazzinOption("adhan_alqatami", "الشيخ ناصر القطامي", "السعودية", "adhan_alqatami"),
        MuazzinOption("adhan_abdulbasit", "الشيخ عبد الباسط عبد الصمد", "مصر", "adhan_abdulbasit"),
        MuazzinOption("adhan_minshawi", "الشيخ محمد صديق المنشاوي", "مصر", "adhan_minshawi"),
        MuazzinOption("adhan_refaat", "الشيخ محمد رفعت", "مصر", "adhan_refaat"),
        MuazzinOption("adhan_suhaib", "الشيخ صهيب خطبة", "أذان عذب ووقور", "adhan_suhaib")
    )

    fun findById(id: String): MuazzinOption =
        options.firstOrNull { it.id == id } ?: options.first()

    fun resolveRawResId(context: android.content.Context, id: String): Int {
        val option = findById(id)
        val resId = context.resources.getIdentifier(option.rawResName, "raw", context.packageName)
        return if (resId != 0) resId else com.example.R.raw.adhan_makkah
    }
}

object CitiesCatalog {
    val cities = listOf(
        CityOption("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, 3.0),
        CityOption("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6111, 3.0),
        CityOption("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, 3.0),
        CityOption("jeddah", "جدة", "السعودية", 21.5433, 39.1728, 3.0),
        CityOption("dammam", "الدمام", "السعودية", 26.4207, 50.0888, 3.0),
        CityOption("damascus", "دمشق", "سوريا", 33.5138, 36.2765, 3.0),
        CityOption("aleppo", "حلب", "سوريا", 36.2021, 37.1343, 3.0),
        CityOption("homs", "حمص", "سوريا", 34.7324, 36.7137, 3.0),
        CityOption("latakia", "اللاذقية", "سوريا", 35.5317, 35.7918, 3.0),
        CityOption("idlib", "إدلب", "سوريا", 35.9306, 36.6339, 3.0),
        CityOption("cairo", "القاهرة", "مصر", 30.0444, 31.2357, 2.0),
        CityOption("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, 2.0),
        CityOption("amman", "عمّان", "الأردن", 31.9454, 35.9284, 3.0),
        CityOption("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, 2.0),
        CityOption("beirut", "بيروت", "لبنان", 33.8938, 35.5018, 2.0),
        CityOption("baghdad", "بغداد", "العراق", 33.3152, 44.3661, 3.0),
        CityOption("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, 3.0),
        CityOption("doha", "الدوحة", "قطر", 25.2854, 51.5310, 3.0),
        CityOption("dubai", "دبي", "الإمارات", 25.2048, 55.2708, 4.0),
        CityOption("abu_dhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, 4.0),
        CityOption("muscat", "مسقط", "عُمان", 23.5880, 58.3829, 4.0),
        CityOption("manama", "المنامة", "البحرين", 26.2285, 50.5860, 3.0),
        CityOption("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, 3.0),
        CityOption("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, 2.0),
        CityOption("tripoli", "طرابلس", "ليبيا", 32.8872, 13.1913, 2.0),
        CityOption("tunis", "تونس", "تونس", 36.8065, 10.1815, 1.0),
        CityOption("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, 1.0),
        CityOption("rabat", "الرباط", "المغرب", 34.0209, -6.8416, 1.0),
        CityOption("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, 3.0),
        CityOption("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, 0.0),
        CityOption("paris", "باريس", "فرنسا", 48.8566, 2.3522, 1.0),
        CityOption("berlin", "برلين", "ألمانيا", 52.5200, 13.4050, 1.0),
        CityOption("kuala_lumpur", "كوالالمبور", "ماليزيا", 3.1390, 101.6869, 8.0),
        CityOption("new_york", "نيويورك", "الولايات المتحدة", 40.7128, -74.0060, -5.0)
    )

    val defaultCity: CityOption = cities.first { it.id == "makkah" }

    fun findById(id: String): CityOption? = cities.firstOrNull { it.id == id }
}
