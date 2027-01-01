package com.example.ui

import android.app.Application
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.PrayerAlarmScheduler
import com.example.alarm.SalawatAlarmScheduler
import com.example.data.cloud.CloudSyncRepository
import com.example.data.cloud.attemptSilentGoogleSignIn
import com.example.data.cloud.authStateFlow
import com.example.data.cloud.launchInteractiveGoogleSignIn
import com.example.data.cloud.signOutGoogle
import com.example.data.local.AdhkarProgressEntity
import com.example.data.local.AppDatabase
import com.example.data.local.PrayerAlarmEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.UserSettingsState
import com.example.domain.AdhkarCatalog
import com.example.domain.AdhkarCategory
import com.example.domain.AlertMode
import com.example.domain.AppThemeId
import com.example.domain.AsrMethod
import com.example.domain.CalculationMethod
import com.example.domain.CityOption
import com.example.domain.DailyReflection
import com.example.domain.DailyReflectionCatalog
import com.example.domain.HijriCalendarHelper
import com.example.domain.MuazzinCatalog
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerTimeEntry
import com.example.domain.PrayerType
import com.example.domain.QiblaCalculator
import com.example.domain.QuranRepository
import com.example.domain.QuranSurah
import com.example.media.AdhanAudioPlayer
import com.example.sensor.CompassReading
import com.example.sensor.CompassSensorManager
import com.example.domain.AppIconCatalog
import com.example.domain.AppLanguageCatalog
import com.example.domain.IslamicBackgroundCatalog
import com.example.util.AppIconSwitcher
import com.example.util.LocationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

data class SyncStatusState(
    val user: FirebaseUser? = null,
    val isBusy: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

data class PrayerRemainingInfo(
    val text: String,
    val isFuture: Boolean
)

data class HomeClockUiState(
    val digitalTime: String = "--:--:--",
    val periodLabel: String = "",
    val gregorianDate: String = "",
    val hijriDate: String = "",
    val prayers: List<PrayerTimeEntry> = emptyList(),
    val prayerRemaining: Map<String, PrayerRemainingInfo> = emptyMap(),
    val nextPrayer: PrayerTimeEntry? = null,
    val countdownText: String = "00:00:00",
    val nextPrayerProgress: Float = 0f,
    val ramadanCountdown: HijriCalendarHelper.RamadanCountdown = HijriCalendarHelper.RamadanCountdown(false, 0, 0),
    val isFriday: Boolean = false,
    val dailyReflection: DailyReflection = DailyReflectionCatalog.entries.first()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val settingsRepo = SettingsRepository(appContext)
    private val db = AppDatabase.getInstance(appContext)
    private val cloudRepo = CloudSyncRepository(appContext)
    private val compassManager = CompassSensorManager(appContext)
    private val audioPlayer = AdhanAudioPlayer(appContext)
    private val credentialManager = CredentialManager.create(appContext)

    val settings: StateFlow<UserSettingsState> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettingsState()
    )

    val alarms: StateFlow<List<PrayerAlarmEntity>> = db.alarmDao().observeAlarms().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val adhkarProgress: StateFlow<Map<String, Int>> = db.adhkarDao().observeProgress()
        .combine(MutableStateFlow(Unit)) { list, _ ->
            list.associate { it.dhikrId to it.currentCount }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val compassReading: StateFlow<CompassReading> = compassManager.observeAzimuth().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CompassReading(0f, 3, compassManager.hasCompassSensor)
    )

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()
    private val _syncState = MutableStateFlow(SyncStatusState(user = Firebase.auth.currentUser))
    val syncState: StateFlow<SyncStatusState> = _syncState.asStateFlow()

    private val _playingMuazzinId = MutableStateFlow<String?>(null)
    val playingMuazzinId: StateFlow<String?> = _playingMuazzinId.asStateFlow()

    private val _isPlayingSalawat = MutableStateFlow(false)
    val isPlayingSalawat: StateFlow<Boolean> = _isPlayingSalawat.asStateFlow()

    private val _isLocatingGps = MutableStateFlow(false)
    val isLocatingGps: StateFlow<Boolean> = _isLocatingGps.asStateFlow()

    private val _quranSurahs = MutableStateFlow<List<QuranSurah>>(emptyList())
    val quranSurahs: StateFlow<List<QuranSurah>> = _quranSurahs.asStateFlow()

    private val _isQuranLoading = MutableStateFlow(true)
    val isQuranLoading: StateFlow<Boolean> = _isQuranLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val homeClockState: StateFlow<HomeClockUiState> = combine(_nowMillis, settings) { nowMs, cfg ->
        buildHomeClockState(nowMs, cfg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = buildHomeClockState(System.currentTimeMillis(), UserSettingsState())
    )

    init {
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            Firebase.auth.authStateFlow().collect { user ->
                _syncState.value = _syncState.value.copy(user = user)
            }
        }
        viewModelScope.launch {
            _isQuranLoading.value = true
            try {
                _quranSurahs.value = QuranRepository.loadAllSurahs(appContext)
            } finally {
                _isQuranLoading.value = false
            }
        }
    }

    private fun buildHomeClockState(nowMs: Long, cfg: UserSettingsState): HomeClockUiState {
        val tzId = String.format(
            "GMT%+03d:%02d",
            cfg.timezoneOffsetHours.toInt(),
            abs(((cfg.timezoneOffsetHours - cfg.timezoneOffsetHours.toInt()) * 60).toInt())
        )
        val cal = Calendar.getInstance(TimeZone.getTimeZone(tzId)).apply {
            timeInMillis = nowMs
        }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)

        val timeText: String
        val periodText: String
        if (cfg.use24Hour) {
            timeText = String.format("%02d:%02d:%02d", hour24, minute, second)
            periodText = ""
        } else {
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            timeText = String.format("%02d:%02d:%02d", h12, minute, second)
            periodText = if (hour24 < 12) "ص" else "م"
        }

        val todayPrayers = PrayerTimeCalculator.calculateDaySchedule(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            latitude = cfg.latitude,
            longitude = cfg.longitude,
            timezoneOffsetHours = cfg.timezoneOffsetHours,
            method = cfg.calculationMethod,
            asrMethod = cfg.asrMethod,
            offsets = cfg.offsets,
            referenceNowMillis = nowMs
        )

        var next = todayPrayers.firstOrNull { it.isNext }
        var prevMillis = todayPrayers.lastOrNull { it.timeMillis <= nowMs }?.timeMillis ?: (nowMs - 3600_000L)
        var effectivePrayers = todayPrayers

        if (next == null) {
            // After Isha — compute tomorrow's Fajr
            val tomorrow = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val tomorrowPrayers = PrayerTimeCalculator.calculateDaySchedule(
                year = tomorrow.get(Calendar.YEAR),
                monthZeroBased = tomorrow.get(Calendar.MONTH),
                dayOfMonth = tomorrow.get(Calendar.DAY_OF_MONTH),
                latitude = cfg.latitude,
                longitude = cfg.longitude,
                timezoneOffsetHours = cfg.timezoneOffsetHours,
                method = cfg.calculationMethod,
                asrMethod = cfg.asrMethod,
                offsets = cfg.offsets,
                referenceNowMillis = nowMs
            )
            next = tomorrowPrayers.firstOrNull()
            effectivePrayers = todayPrayers.mapIndexed { idx, entry ->
                entry.copy(isNext = idx == 0)
            }
        }

        val remainingSec = (((next?.timeMillis ?: nowMs) - nowMs) / 1000L).coerceAtLeast(0L)
        val remH = remainingSec / 3600L
        val remM = (remainingSec % 3600L) / 60L
        val remS = remainingSec % 60L
        val countdown = String.format("%02d:%02d:%02d", remH, remM, remS)

        val spanMs = ((next?.timeMillis ?: nowMs) - prevMillis).coerceAtLeast(1L)
        val elapsedMs = (nowMs - prevMillis).coerceIn(0L, spanMs)
        val progress = elapsedMs.toFloat() / spanMs.toFloat()

        val remainingMap = buildMap<String, PrayerRemainingInfo> {
            effectivePrayers.forEach { entry ->
                if (entry.isNext) {
                    put(entry.type.id, PrayerRemainingInfo(text = "بعد $countdown", isFuture = true))
                } else {
                    val diffSec = (entry.timeMillis - nowMs) / 1000L
                    if (diffSec > 0L) {
                        val h = diffSec / 3600L
                        val m = (diffSec % 3600L) / 60L
                        val label = when {
                            h > 0L && m > 0L -> "بعد $h س $m د"
                            h > 0L -> "بعد $h س"
                            else -> "بعد ${m.coerceAtLeast(1L)} د"
                        }
                        put(entry.type.id, PrayerRemainingInfo(text = label, isFuture = true))
                    } else {
                        put(entry.type.id, PrayerRemainingInfo(text = "مضى", isFuture = false))
                    }
                }
            }
        }

        val ramadanCountdown = HijriCalendarHelper.getRamadanCountdown(cal)
        val isFriday = HijriCalendarHelper.isFriday(cal)
        val dailyReflection = DailyReflectionCatalog.forDay(
            dayOfYear = cal.get(Calendar.DAY_OF_YEAR),
            year = cal.get(Calendar.YEAR)
        )

        return HomeClockUiState(
            digitalTime = timeText,
            periodLabel = periodText,
            gregorianDate = HijriCalendarHelper.formatGregorianArabic(cal),
            hijriDate = HijriCalendarHelper.formatHijriArabic(cal),
            prayers = effectivePrayers,
            prayerRemaining = remainingMap,
            nextPrayer = next,
            countdownText = countdown,
            nextPrayerProgress = progress,
            ramadanCountdown = ramadanCountdown,
            isFriday = isFriday,
            dailyReflection = dailyReflection
        )
    }

    fun getQiblaBearingDegrees(): Double =
        QiblaCalculator.calculateBearingDegrees(settings.value.latitude, settings.value.longitude)

    fun getQiblaDistanceKm(): Int =
        QiblaCalculator.calculateDistanceKm(settings.value.latitude, settings.value.longitude)

    // Settings updates
    fun selectCity(city: CityOption) {
        viewModelScope.launch {
            settingsRepo.updateCity(
                cityId = city.id,
                cityName = city.arabicName,
                latitude = city.latitude,
                longitude = city.longitude,
                timezoneOffsetHours = city.timezoneOffsetHours
            )
            _toastMessage.value = "تم ضبط المدينة على ${city.arabicName}"
        }
    }

    fun detectGpsLocation() {
        viewModelScope.launch {
            _isLocatingGps.value = true
            val resolved = LocationHelper.fetchBestLocation(appContext)
            _isLocatingGps.value = false
            if (resolved != null) {
                settingsRepo.updateCity(
                    cityId = "gps",
                    cityName = resolved.name,
                    latitude = resolved.latitude,
                    longitude = resolved.longitude,
                    timezoneOffsetHours = resolved.timezoneOffsetHours
                )
                _toastMessage.value = "تم تحديث الموقع تلقائياً: ${resolved.name}"
            } else {
                _toastMessage.value = "تعذّر تحديد الموقع عبر GPS، يمكنك اختيار المدينة يدوياً."
            }
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { settingsRepo.updateCalculationMethod(method) }
    }

    fun setAsrMethod(method: AsrMethod) {
        viewModelScope.launch { settingsRepo.updateAsrMethod(method) }
    }

    fun adjustPrayerOffset(type: PrayerType, delta: Int) {
        viewModelScope.launch { settingsRepo.adjustOffset(type, delta) }
    }

    fun selectMuazzin(muazzinId: String) {
        viewModelScope.launch {
            settingsRepo.updateMuazzin(muazzinId)
            // Reschedule enabled alarms so they immediately use the newly chosen voice
            db.alarmDao().getEnabledAlarms().forEach { alarm ->
                PrayerAlarmScheduler.schedule(appContext, alarm, muazzinId)
            }
        }
    }

    fun toggleMuazzinPreview(muazzinId: String) {
        if (_playingMuazzinId.value == muazzinId) {
            audioPlayer.stop()
            _playingMuazzinId.value = null
        } else {
            val resId = MuazzinCatalog.resolveRawResId(appContext, muazzinId)
            _playingMuazzinId.value = muazzinId
            audioPlayer.playPreview(
                rawResId = resId,
                onError = { msg -> _toastMessage.value = msg },
                onFinished = {
                    if (_playingMuazzinId.value == muazzinId) {
                        _playingMuazzinId.value = null
                    }
                }
            )
        }
    }

    fun stopAudioPreview() {
        audioPlayer.stop()
        _playingMuazzinId.value = null
        _isPlayingSalawat.value = false
    }

    // Salawat periodic voice reminder
    fun toggleSalawatEnabled(enabled: Boolean) {
        val interval = settings.value.salawatIntervalMinutes.takeIf { it > 0 } ?: 30
        viewModelScope.launch {
            if (enabled) {
                val nextTrigger = SalawatAlarmScheduler.scheduleNext(appContext, interval)
                settingsRepo.updateSalawatState(true, interval, nextTrigger)
                val exact = PrayerAlarmScheduler.canScheduleExactAlarms(appContext)
                _toastMessage.value = if (exact) {
                    "تم تفعيل تذكير الصلاة على النبي ﷺ (${SalawatAlarmScheduler.labelForMinutes(interval)})"
                } else {
                    "تم التفعيل — اسمح بالمنبهات الدقيقة لتشغيل الصوت في وقته بدقة"
                }
            } else {
                SalawatAlarmScheduler.cancel(appContext)
                settingsRepo.updateSalawatState(false, interval, 0L)
                _toastMessage.value = "تم إيقاف تذكير الصلاة على النبي ﷺ"
            }
        }
    }

    fun setSalawatInterval(intervalMinutes: Int) {
        val safeMinutes = intervalMinutes.coerceAtLeast(1)
        val currentlyEnabled = settings.value.salawatEnabled
        viewModelScope.launch {
            val nextTrigger = if (currentlyEnabled) {
                SalawatAlarmScheduler.scheduleNext(appContext, safeMinutes)
            } else {
                0L
            }
            settingsRepo.updateSalawatState(currentlyEnabled, safeMinutes, nextTrigger)
            _toastMessage.value = "تم ضبط المؤقت على ${SalawatAlarmScheduler.labelForMinutes(safeMinutes)}"
        }
    }

    fun toggleSalawatPreview() {
        if (_isPlayingSalawat.value) {
            audioPlayer.stop()
            _isPlayingSalawat.value = false
        } else {
            _playingMuazzinId.value = null
            _isPlayingSalawat.value = true
            audioPlayer.playPreview(
                rawResId = com.example.R.raw.salli_ala_muhammad,
                onError = { msg -> _toastMessage.value = msg },
                onFinished = { _isPlayingSalawat.value = false }
            )
        }
    }

    fun incrementSalawatCount() {
        viewModelScope.launch { settingsRepo.incrementSalawatCount() }
    }

    fun resetSalawatCount() {
        viewModelScope.launch { settingsRepo.resetSalawatCount() }
    }

    fun setAlertMode(mode: AlertMode) {
        viewModelScope.launch { settingsRepo.updateAlertMode(mode) }
    }

    fun setTheme(themeId: AppThemeId) {
        viewModelScope.launch { settingsRepo.updateTheme(themeId) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { settingsRepo.updateFontScale(scale) }
    }

    fun setUse24Hour(use24Hour: Boolean) {
        viewModelScope.launch { settingsRepo.updateUse24Hour(use24Hour) }
    }

    fun setAppIcon(iconId: String) {
        val option = AppIconCatalog.findById(iconId)
        viewModelScope.launch {
            settingsRepo.updateAppIcon(option.id)
            val ok = AppIconSwitcher.applyIcon(appContext, option.id)
            _toastMessage.value = if (ok) {
                "تم تغيير أيقونة التطبيق إلى: ${option.arabicName}"
            } else {
                "تم حفظ الأيقونة المفضلة: ${option.arabicName}"
            }
        }
    }

    fun setBackground(backgroundId: String) {
        val bg = IslamicBackgroundCatalog.findById(backgroundId)
        viewModelScope.launch {
            settingsRepo.updateBackground(bg.id)
            _toastMessage.value = "تم تغيير الخلفية الإسلامية إلى: ${bg.arabicName}"
        }
    }

    fun setAppLanguage(languageCode: String) {
        val lang = AppLanguageCatalog.findByCode(languageCode)
        viewModelScope.launch {
            settingsRepo.updateAppLanguage(lang.code)
            _toastMessage.value = "تم اختيار اللغة: ${lang.nativeName}"
        }
    }

    // Quran Reader
    fun saveQuranBookmark(surahId: Int, mushafPage: Int) {
        viewModelScope.launch { settingsRepo.updateQuranBookmark(surahId, mushafPage) }
    }

    fun changeQuranFontSize(delta: Float) {
        viewModelScope.launch {
            settingsRepo.updateQuranFontSize((settings.value.quranFontSizeSp + delta).coerceIn(18f, 40f))
        }
    }

    // Adhkar & Tasbih
    fun incrementDhikr(dhikrId: String, target: Int, current: Int) {
        if (current >= target) return
        viewModelScope.launch {
            db.adhkarDao().upsert(
                AdhkarProgressEntity(
                    dhikrId = dhikrId,
                    currentCount = current + 1,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun resetAdhkarCategory(category: AdhkarCategory) {
        val ids = AdhkarCatalog.byCategory(category).map { it.id }
        if (ids.isEmpty()) return
        viewModelScope.launch { db.adhkarDao().resetByIds(ids) }
    }

    fun incrementTasbih() {
        val cfg = settings.value
        val nextCount = if (cfg.tasbihTarget > 0 && cfg.tasbihCount >= cfg.tasbihTarget) {
            1
        } else {
            cfg.tasbihCount + 1
        }
        viewModelScope.launch {
            settingsRepo.updateTasbih(
                count = nextCount,
                total = cfg.tasbihTotal + 1,
                target = cfg.tasbihTarget,
                phraseIndex = cfg.tasbihPhraseIndex
            )
        }
    }

    fun resetTasbihCurrent() {
        val cfg = settings.value
        viewModelScope.launch {
            settingsRepo.updateTasbih(0, cfg.tasbihTotal, cfg.tasbihTarget, cfg.tasbihPhraseIndex)
        }
    }

    fun setTasbihTarget(target: Int) {
        val cfg = settings.value
        viewModelScope.launch {
            settingsRepo.updateTasbih(0, cfg.tasbihTotal, target, cfg.tasbihPhraseIndex)
        }
    }

    fun setTasbihPhraseIndex(index: Int) {
        val cfg = settings.value
        viewModelScope.launch {
            settingsRepo.updateTasbih(0, cfg.tasbihTotal, cfg.tasbihTarget, index)
        }
    }

    // Alarms CRUD + Doze scheduling
    fun addAlarm(label: String, hour: Int, minute: Int, prayerTypeId: String?, vibrateOnly: Boolean) {
        viewModelScope.launch {
            val entity = PrayerAlarmEntity(
                label = label.ifBlank { "منبه الصلاة" },
                hour = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59),
                prayerTypeId = prayerTypeId,
                enabled = true,
                vibrateOnly = vibrateOnly
            )
            val newId = db.alarmDao().upsertAlarm(entity).toInt()
            val saved = entity.copy(id = newId)
            val exact = PrayerAlarmScheduler.schedule(appContext, saved, settings.value.muazzinId)
            _toastMessage.value = if (exact && PrayerAlarmScheduler.canScheduleExactAlarms(appContext)) {
                "تم تفعيل المنبه بدقة (يعمل في وضع السكون)"
            } else {
                "تم تفعيل المنبه — اسمح بالمنبهات الدقيقة لتشغيله بدقة في وضع السكون"
            }
        }
    }

    fun toggleAlarm(alarm: PrayerAlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            db.alarmDao().setEnabled(alarm.id, enabled)
            if (enabled) {
                PrayerAlarmScheduler.schedule(appContext, alarm.copy(enabled = true), settings.value.muazzinId)
            } else {
                PrayerAlarmScheduler.cancel(appContext, alarm.id)
            }
        }
    }

    fun deleteAlarm(alarm: PrayerAlarmEntity) {
        viewModelScope.launch {
            PrayerAlarmScheduler.cancel(appContext, alarm.id)
            db.alarmDao().deleteAlarm(alarm)
        }
    }

    // Optional Google Sign-In & Cloud Sync
    fun checkSilentSignIn(uiContext: Context) {
        attemptSilentGoogleSignIn(uiContext, credentialManager, viewModelScope) { user ->
            _syncState.value = SyncStatusState(user = user, message = "مرحباً ${user.displayName ?: ""}".trim())
        }
    }

    fun signInWithGoogle(uiContext: Context) {
        _syncState.value = _syncState.value.copy(isBusy = true, message = null, isError = false)
        launchInteractiveGoogleSignIn(
            context = uiContext,
            credentialManager = credentialManager,
            scope = viewModelScope,
            onSuccess = { user ->
                _syncState.value = SyncStatusState(
                    user = user,
                    isBusy = false,
                    message = "تم تسجيل الدخول بنجاح"
                )
                syncNow()
            },
            onCancelled = {
                _syncState.value = _syncState.value.copy(
                    isBusy = false,
                    message = null,
                    isError = false
                )
            },
            onError = { err ->
                _syncState.value = _syncState.value.copy(
                    isBusy = false,
                    message = err,
                    isError = true
                )
            }
        )
    }

    fun syncNow() {
        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            _syncState.value = _syncState.value.copy(
                message = "يرجى تسجيل الدخول بحساب Google أولاً",
                isError = true
            )
            return
        }
        viewModelScope.launch {
            _syncState.value = _syncState.value.copy(isBusy = true, message = null, isError = false)
            val uploadResult = cloudRepo.uploadSettings(settings.value, currentUser.displayName)
            uploadResult.fold(
                onSuccess = { syncedAt ->
                    settingsRepo.markSynced(syncedAt)
                    _syncState.value = _syncState.value.copy(
                        isBusy = false,
                        message = "تمت مزامنة إعداداتك وحفظها سحابياً",
                        isError = false
                    )
                },
                onFailure = { e ->
                    _syncState.value = _syncState.value.copy(
                        isBusy = false,
                        message = "تعذّرت المزامنة حالياً: ${e.localizedMessage ?: "تحقق من الاتصال"}",
                        isError = true
                    )
                }
            )
        }
    }

    fun restoreFromCloud() {
        if (Firebase.auth.currentUser == null) return
        viewModelScope.launch {
            _syncState.value = _syncState.value.copy(isBusy = true, message = null, isError = false)
            val result = cloudRepo.downloadSettings()
            result.fold(
                onSuccess = { remote ->
                    if (remote != null) {
                        settingsRepo.applySyncedSettings(remote, remote.lastSyncedAtMillis)
                        _syncState.value = _syncState.value.copy(
                            isBusy = false,
                            message = "تمت استعادة الإعدادات من السحابة بنجاح",
                            isError = false
                        )
                    } else {
                        _syncState.value = _syncState.value.copy(
                            isBusy = false,
                            message = "لا توجد نسخة محفوظة سحابياً بعد",
                            isError = false
                        )
                    }
                },
                onFailure = { e ->
                    _syncState.value = _syncState.value.copy(
                        isBusy = false,
                        message = "تعذّرت الاستعادة: ${e.localizedMessage ?: "تحقق من الاتصال"}",
                        isError = true
                    )
                }
            )
        }
    }

    fun signOut() {
        signOutGoogle(credentialManager, viewModelScope) {
            _syncState.value = SyncStatusState(
                user = null,
                isBusy = false,
                message = "تم تسجيل الخروج؛ يعمل التطبيق الآن محلياً",
                isError = false
            )
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
    }
}
