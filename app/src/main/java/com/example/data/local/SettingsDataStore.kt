package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AlertMode
import com.example.domain.AppThemeId
import com.example.domain.AsrMethod
import com.example.domain.CalculationMethod
import com.example.domain.CitiesCatalog
import com.example.domain.PrayerOffsets
import com.example.domain.PrayerType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "al_muazzin_preferences"
)

data class UserSettingsState(
    val cityId: String = CitiesCatalog.defaultCity.id,
    val cityName: String = CitiesCatalog.defaultCity.arabicName,
    val latitude: Double = CitiesCatalog.defaultCity.latitude,
    val longitude: Double = CitiesCatalog.defaultCity.longitude,
    val timezoneOffsetHours: Double = CitiesCatalog.defaultCity.timezoneOffsetHours,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMethod: AsrMethod = AsrMethod.STANDARD,
    val offsets: PrayerOffsets = PrayerOffsets(),
    val muazzinId: String = "adhan_makkah",
    val alertMode: AlertMode = AlertMode.SOUND,
    val themeId: AppThemeId = AppThemeId.ISLAMIC_GREEN,
    val fontScale: Float = 1.0f,
    val use24Hour: Boolean = false,
    val quranLastSurahId: Int = 1,
    val quranLastPage: Int = 1,
    val quranFontSizeSp: Float = 26f,
    val tasbihCount: Int = 0,
    val tasbihTotal: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPhraseIndex: Int = 0,
    val salawatEnabled: Boolean = false,
    val salawatIntervalMinutes: Int = 30,
    val salawatNextTriggerMillis: Long = 0L,
    val salawatCount: Int = 0,
    val appIconId: String = "emerald",
    val backgroundId: String = "mosque_twilight",
    val appLanguageCode: String = "ar",
    val lastSyncedAtMillis: Long = 0L
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TZ_OFFSET = doublePreferencesKey("tz_offset_hours")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val OFFSET_FAJR = intPreferencesKey("offset_fajr")
        val OFFSET_SUNRISE = intPreferencesKey("offset_sunrise")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")
        val MUAZZIN_ID = stringPreferencesKey("muazzin_id")
        val ALERT_MODE = stringPreferencesKey("alert_mode")
        val THEME_ID = stringPreferencesKey("theme_id")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val QURAN_LAST_SURAH = intPreferencesKey("quran_last_surah")
        val QURAN_LAST_PAGE = intPreferencesKey("quran_last_page")
        val QURAN_FONT_SP = floatPreferencesKey("quran_font_sp")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TOTAL = intPreferencesKey("tasbih_total")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_PHRASE_IDX = intPreferencesKey("tasbih_phrase_idx")
        val SALAWAT_ENABLED = booleanPreferencesKey("salawat_enabled")
        val SALAWAT_INTERVAL_MIN = intPreferencesKey("salawat_interval_min")
        val SALAWAT_NEXT_TRIGGER = longPreferencesKey("salawat_next_trigger")
        val SALAWAT_COUNT = intPreferencesKey("salawat_count")
        val APP_ICON_ID = stringPreferencesKey("app_icon_id")
        val BACKGROUND_ID = stringPreferencesKey("background_id")
        val APP_LANGUAGE_CODE = stringPreferencesKey("app_language_code")
        val LAST_SYNCED = longPreferencesKey("last_synced_millis")
    }

    val settingsFlow: Flow<UserSettingsState> = context.settingsDataStore.data.map { prefs ->
        val defaultCity = CitiesCatalog.defaultCity
        UserSettingsState(
            cityId = prefs[Keys.CITY_ID] ?: defaultCity.id,
            cityName = prefs[Keys.CITY_NAME] ?: defaultCity.arabicName,
            latitude = prefs[Keys.LATITUDE] ?: defaultCity.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: defaultCity.longitude,
            timezoneOffsetHours = prefs[Keys.TZ_OFFSET] ?: defaultCity.timezoneOffsetHours,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD] ?: CalculationMethod.UMM_AL_QURA.id),
            asrMethod = AsrMethod.fromId(prefs[Keys.ASR_METHOD] ?: AsrMethod.STANDARD.id),
            offsets = PrayerOffsets(
                fajr = prefs[Keys.OFFSET_FAJR] ?: 0,
                sunrise = prefs[Keys.OFFSET_SUNRISE] ?: 0,
                dhuhr = prefs[Keys.OFFSET_DHUHR] ?: 0,
                asr = prefs[Keys.OFFSET_ASR] ?: 0,
                maghrib = prefs[Keys.OFFSET_MAGHRIB] ?: 0,
                isha = prefs[Keys.OFFSET_ISHA] ?: 0
            ),
            muazzinId = prefs[Keys.MUAZZIN_ID] ?: "adhan_makkah",
            alertMode = AlertMode.fromId(prefs[Keys.ALERT_MODE] ?: AlertMode.SOUND.id),
            themeId = AppThemeId.fromId(prefs[Keys.THEME_ID] ?: AppThemeId.ISLAMIC_GREEN.id),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.5f),
            use24Hour = prefs[Keys.USE_24_HOUR] ?: false,
            quranLastSurahId = (prefs[Keys.QURAN_LAST_SURAH] ?: 1).coerceIn(1, 114),
            quranLastPage = (prefs[Keys.QURAN_LAST_PAGE] ?: 1).coerceIn(1, 604),
            quranFontSizeSp = (prefs[Keys.QURAN_FONT_SP] ?: 26f).coerceIn(18f, 40f),
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTotal = prefs[Keys.TASBIH_TOTAL] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            tasbihPhraseIndex = prefs[Keys.TASBIH_PHRASE_IDX] ?: 0,
            salawatEnabled = prefs[Keys.SALAWAT_ENABLED] ?: false,
            salawatIntervalMinutes = prefs[Keys.SALAWAT_INTERVAL_MIN] ?: 30,
            salawatNextTriggerMillis = prefs[Keys.SALAWAT_NEXT_TRIGGER] ?: 0L,
            salawatCount = prefs[Keys.SALAWAT_COUNT] ?: 0,
            appIconId = prefs[Keys.APP_ICON_ID] ?: "emerald",
            backgroundId = prefs[Keys.BACKGROUND_ID] ?: "mosque_twilight",
            appLanguageCode = prefs[Keys.APP_LANGUAGE_CODE] ?: "ar",
            lastSyncedAtMillis = prefs[Keys.LAST_SYNCED] ?: 0L
        )
    }

    suspend fun updateCity(
        cityId: String,
        cityName: String,
        latitude: Double,
        longitude: Double,
        timezoneOffsetHours: Double
    ) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = cityId
            prefs[Keys.CITY_NAME] = cityName
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
            prefs[Keys.TZ_OFFSET] = timezoneOffsetHours
        }
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) {
        context.settingsDataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun updateAsrMethod(method: AsrMethod) {
        context.settingsDataStore.edit { it[Keys.ASR_METHOD] = method.id }
    }

    suspend fun adjustOffset(type: PrayerType, delta: Int) {
        context.settingsDataStore.edit { prefs ->
            val key = when (type) {
                PrayerType.FAJR -> Keys.OFFSET_FAJR
                PrayerType.SUNRISE -> Keys.OFFSET_SUNRISE
                PrayerType.DHUHR -> Keys.OFFSET_DHUHR
                PrayerType.ASR -> Keys.OFFSET_ASR
                PrayerType.MAGHRIB -> Keys.OFFSET_MAGHRIB
                PrayerType.ISHA -> Keys.OFFSET_ISHA
            }
            val next = ((prefs[key] ?: 0) + delta).coerceIn(-60, 60)
            prefs[key] = next
        }
    }

    suspend fun updateMuazzin(muazzinId: String) {
        context.settingsDataStore.edit { it[Keys.MUAZZIN_ID] = muazzinId }
    }

    suspend fun updateAlertMode(mode: AlertMode) {
        context.settingsDataStore.edit { it[Keys.ALERT_MODE] = mode.id }
    }

    suspend fun updateTheme(themeId: AppThemeId) {
        context.settingsDataStore.edit { it[Keys.THEME_ID] = themeId.id }
    }

    suspend fun updateFontScale(scale: Float) {
        context.settingsDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.5f) }
    }

    suspend fun updateUse24Hour(use24Hour: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun updateQuranBookmark(surahId: Int, mushafPage: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QURAN_LAST_SURAH] = surahId.coerceIn(1, 114)
            prefs[Keys.QURAN_LAST_PAGE] = mushafPage.coerceIn(1, 604)
        }
    }

    suspend fun updateQuranFontSize(sp: Float) {
        context.settingsDataStore.edit { it[Keys.QURAN_FONT_SP] = sp.coerceIn(18f, 40f) }
    }

    suspend fun updateTasbih(count: Int, total: Int, target: Int, phraseIndex: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.TASBIH_COUNT] = count
            prefs[Keys.TASBIH_TOTAL] = total
            prefs[Keys.TASBIH_TARGET] = target
            prefs[Keys.TASBIH_PHRASE_IDX] = phraseIndex
        }
    }

    suspend fun updateSalawatState(enabled: Boolean, intervalMinutes: Int, nextTriggerMillis: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SALAWAT_ENABLED] = enabled
            prefs[Keys.SALAWAT_INTERVAL_MIN] = intervalMinutes
            prefs[Keys.SALAWAT_NEXT_TRIGGER] = nextTriggerMillis
        }
    }

    suspend fun updateSalawatNextTrigger(nextTriggerMillis: Long) {
        context.settingsDataStore.edit { it[Keys.SALAWAT_NEXT_TRIGGER] = nextTriggerMillis }
    }

    suspend fun incrementSalawatCount() {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SALAWAT_COUNT] = (prefs[Keys.SALAWAT_COUNT] ?: 0) + 1
        }
    }

    suspend fun resetSalawatCount() {
        context.settingsDataStore.edit { it[Keys.SALAWAT_COUNT] = 0 }
    }

    suspend fun updateAppIcon(iconId: String) {
        context.settingsDataStore.edit { it[Keys.APP_ICON_ID] = iconId }
    }

    suspend fun updateBackground(backgroundId: String) {
        context.settingsDataStore.edit { it[Keys.BACKGROUND_ID] = backgroundId }
    }

    suspend fun updateAppLanguage(languageCode: String) {
        context.settingsDataStore.edit { it[Keys.APP_LANGUAGE_CODE] = languageCode }
    }

    suspend fun applySyncedSettings(state: UserSettingsState, syncedAtMillis: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = state.cityId
            prefs[Keys.CITY_NAME] = state.cityName
            prefs[Keys.LATITUDE] = state.latitude
            prefs[Keys.LONGITUDE] = state.longitude
            prefs[Keys.TZ_OFFSET] = state.timezoneOffsetHours
            prefs[Keys.CALC_METHOD] = state.calculationMethod.id
            prefs[Keys.ASR_METHOD] = state.asrMethod.id
            prefs[Keys.OFFSET_FAJR] = state.offsets.fajr
            prefs[Keys.OFFSET_SUNRISE] = state.offsets.sunrise
            prefs[Keys.OFFSET_DHUHR] = state.offsets.dhuhr
            prefs[Keys.OFFSET_ASR] = state.offsets.asr
            prefs[Keys.OFFSET_MAGHRIB] = state.offsets.maghrib
            prefs[Keys.OFFSET_ISHA] = state.offsets.isha
            prefs[Keys.MUAZZIN_ID] = state.muazzinId
            prefs[Keys.ALERT_MODE] = state.alertMode.id
            prefs[Keys.THEME_ID] = state.themeId.id
            prefs[Keys.FONT_SCALE] = state.fontScale.coerceIn(0.85f, 1.5f)
            prefs[Keys.USE_24_HOUR] = state.use24Hour
            prefs[Keys.QURAN_LAST_SURAH] = state.quranLastSurahId.coerceIn(1, 114)
            prefs[Keys.QURAN_LAST_PAGE] = state.quranLastPage.coerceIn(1, 604)
            prefs[Keys.LAST_SYNCED] = syncedAtMillis
        }
    }

    suspend fun markSynced(syncedAtMillis: Long) {
        context.settingsDataStore.edit { it[Keys.LAST_SYNCED] = syncedAtMillis }
    }
}
