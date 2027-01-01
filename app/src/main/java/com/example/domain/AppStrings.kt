package com.example.domain

/**
 * Lightweight immediate UI localization for the 15 supported app languages.
 * Updates labels instantaneously inside Jetpack Compose without requiring an app restart.
 */
data class LocalizedUiLabels(
    val appTitle: String,
    val tabTimes: String,
    val tabQibla: String,
    val tabServices: String,
    val settingsTitle: String,
    val todayPrayers: String,
    val nextPrayerPrefix: String,
    val servicesTitle: String
)

object AppStrings {
    private val map: Map<String, LocalizedUiLabels> = mapOf(
        "ar" to LocalizedUiLabels("المؤذن", "المواقيت", "القبلة", "الخدمات", "الإعدادات", "مواقيت اليوم", "الصلاة القادمة", "الخدمات والأدوات"),
        "en" to LocalizedUiLabels("Al-Muazzin", "Times", "Qibla", "Services", "Settings", "Today's Prayers", "Next Prayer", "Services & Tools"),
        "zh" to LocalizedUiLabels("宣礼员", "礼拜时间", "朝向", "服务", "设置", "今日礼拜", "下次礼拜", "服务与工具"),
        "hi" to LocalizedUiLabels("अल-मुअज़्ज़िन", "समय", "क़िबला", "सेवाएं", "सेटिंग्स", "आज की नमाज़", "अगली नमाज़", "सेवाएं और उपकरण"),
        "es" to LocalizedUiLabels("Al-Muazzin", "Horarios", "Qibla", "Servicios", "Ajustes", "Oraciones de hoy", "Próxima oración", "Servicios"),
        "fr" to LocalizedUiLabels("Al-Muazzin", "Horaires", "Qibla", "Services", "Paramètres", "Prières du jour", "Prochaine prière", "Services & Outils"),
        "bn" to LocalizedUiLabels("আল-মুয়াজ্জিন", "সময়", "কিবলা", "সেবা", "সেটিংস", "আজকের নামাজ", "পরবর্তী নামাজ", "সেবা ও সরঞ্জাম"),
        "pt" to LocalizedUiLabels("Al-Muazzin", "Horários", "Qibla", "Serviços", "Configurações", "Orações de hoje", "Próxima oração", "Serviços"),
        "ru" to LocalizedUiLabels("Аль-Муаззин", "Время", "Кибла", "Сервисы", "Настройки", "Молитвы сегодня", "След. молитва", "Сервисы"),
        "ur" to LocalizedUiLabels("المؤذن", "اوقات", "قبلہ", "خدمات", "ترتیبات", "آج کی نمازیں", "اگلی نماز", "خدمات اور ٹولز"),
        "id" to LocalizedUiLabels("Al-Muazzin", "Jadwal", "Kiblat", "Layanan", "Pengaturan", "Shalat Hari Ini", "Shalat Berikutnya", "Layanan & Alat"),
        "de" to LocalizedUiLabels("Al-Muazzin", "Zeiten", "Qibla", "Dienste", "Einstellungen", "Gebete heute", "Nächstes Gebet", "Dienste"),
        "tr" to LocalizedUiLabels("Müezzin", "Vakitler", "Kıble", "Hizmetler", "Ayarlar", "Bugünkü Vakitler", "Sonraki Namaz", "Hizmetler"),
        "ja" to LocalizedUiLabels("ムアッジン", "礼拝時刻", "キブラ", "サービス", "設定", "今日の礼拝", "次の礼拝", "サービス"),
        "fa" to LocalizedUiLabels("مؤذن", "اوقات", "قبله", "خدمات", "تنظیمات", "نمازهای امروز", "نماز بعدی", "خدمات و ابزارها")
    )

    fun forCode(code: String): LocalizedUiLabels = map[code] ?: map.getValue("ar")
}
