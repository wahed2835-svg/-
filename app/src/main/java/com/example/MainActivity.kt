package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.AppLanguageCatalog
import com.example.domain.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SalawatScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AlMuazzinTheme

enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null
) {
    HOME("home", "المواقيت", Icons.Filled.AccessTimeFilled, Icons.Outlined.AccessTime),
    QIBLA("qibla", "القبلة", Icons.Filled.Explore, Icons.Outlined.Explore),
    SERVICES("services", "الخدمات", Icons.Filled.GridView, Icons.Outlined.GridView),
    SETTINGS("settings", "الإعدادات"),
    QURAN("quran", "القرآن الكريم"),
    ADHKAR("adhkar", "الأذكار"),
    ALARMS("alarms", "المنبهات"),
    SALAWAT("salawat", "الصلاة على النبي ﷺ")
}

private val primaryTabs = listOf(
    AppDestination.HOME,
    AppDestination.QIBLA,
    AppDestination.SERVICES
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlMuazzinApp()
        }
    }
}

@Composable
fun AlMuazzinApp(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val clockState by viewModel.homeClockState.collectAsStateWithLifecycle()
    val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val adhkarProgress by viewModel.adhkarProgress.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val playingMuazzinId by viewModel.playingMuazzinId.collectAsStateWithLifecycle()
    val isPlayingSalawat by viewModel.isPlayingSalawat.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val isLocatingGps by viewModel.isLocatingGps.collectAsStateWithLifecycle()
    val quranSurahs by viewModel.quranSurahs.collectAsStateWithLifecycle()
    val isQuranLoading by viewModel.isQuranLoading.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var previousTab by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var requestedQuranSurahId by rememberSaveable { mutableStateOf<Int?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.checkSilentSignIn(context)
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val qiblaBearing = remember(settings.latitude, settings.longitude) {
        viewModel.getQiblaBearingDegrees()
    }
    val distanceKm = remember(settings.latitude, settings.longitude) {
        viewModel.getQiblaDistanceKm()
    }

    val showChromeNav = currentDestination in primaryTabs
    val activeLang = AppLanguageCatalog.findByCode(settings.appLanguageCode)
    val localized = AppStrings.forCode(settings.appLanguageCode)
    val tabLabel: (AppDestination) -> String = { dest ->
        when (dest) {
            AppDestination.HOME -> localized.tabTimes
            AppDestination.QIBLA -> localized.tabQibla
            AppDestination.SERVICES -> localized.tabServices
            else -> dest.label
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (activeLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
    AlMuazzinTheme(
        themeId = settings.themeId,
        appFontScale = settings.fontScale
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp && showChromeNav

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (showChromeNav && !useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = currentDestination == tab
                                val lbl = tabLabel(tab)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        currentDestination = tab
                                        previousTab = tab
                                    },
                                    icon = {
                                        val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                                        icon?.let { Icon(it, contentDescription = lbl) }
                                    },
                                    label = {
                                        Text(
                                            text = lbl,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            primaryTabs.forEach { tab ->
                                val selected = currentDestination == tab
                                val lbl = tabLabel(tab)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        currentDestination = tab
                                        previousTab = tab
                                    },
                                    icon = {
                                        val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                                        icon?.let { Icon(it, contentDescription = lbl) }
                                    },
                                    label = { Text(lbl) },
                                    modifier = Modifier.testTag("rail_tab_${tab.route}")
                                )
                            }
                        }
                    }

                    when (currentDestination) {
                        AppDestination.HOME -> HomeScreen(
                            clockState = clockState,
                            settings = settings,
                            onOpenSettings = {
                                previousTab = AppDestination.HOME
                                currentDestination = AppDestination.SETTINGS
                            },
                            onOpenAlarms = {
                                previousTab = AppDestination.HOME
                                currentDestination = AppDestination.ALARMS
                            },
                            onOpenQuranSurah = { surahId ->
                                previousTab = AppDestination.HOME
                                requestedQuranSurahId = surahId
                                currentDestination = AppDestination.QURAN
                            },
                            onOpenSalawat = {
                                previousTab = AppDestination.HOME
                                currentDestination = AppDestination.SALAWAT
                            }
                        )

                        AppDestination.QIBLA -> QiblaScreen(
                            settings = settings,
                            compassReading = compassReading,
                            qiblaBearing = qiblaBearing,
                            distanceKm = distanceKm
                        )

                        AppDestination.SERVICES -> ServicesScreen(
                            settings = settings,
                            quranSurahs = quranSurahs,
                            activeAlarmCount = alarms.count { it.enabled },
                            onOpenQuran = {
                                previousTab = AppDestination.SERVICES
                                requestedQuranSurahId = null
                                currentDestination = AppDestination.QURAN
                            },
                            onOpenAdhkar = {
                                previousTab = AppDestination.SERVICES
                                currentDestination = AppDestination.ADHKAR
                            },
                            onOpenAlarms = {
                                previousTab = AppDestination.SERVICES
                                currentDestination = AppDestination.ALARMS
                            },
                            onOpenSalawat = {
                                previousTab = AppDestination.SERVICES
                                currentDestination = AppDestination.SALAWAT
                            },
                            onShowMessage = { viewModel.showToast(it) }
                        )

                        AppDestination.SETTINGS -> SettingsScreen(
                            settings = settings,
                            syncState = syncState,
                            playingMuazzinId = playingMuazzinId,
                            isLocatingGps = isLocatingGps,
                            onBack = { currentDestination = previousTab },
                            onStopAudio = { viewModel.stopAudioPreview() },
                            onSelectCity = { viewModel.selectCity(it) },
                            onDetectGps = { viewModel.detectGpsLocation() },
                            onSetCalcMethod = { viewModel.setCalculationMethod(it) },
                            onSetAsrMethod = { viewModel.setAsrMethod(it) },
                            onAdjustOffset = { type, delta -> viewModel.adjustPrayerOffset(type, delta) },
                            onSelectMuazzin = { viewModel.selectMuazzin(it) },
                            onTogglePreview = { viewModel.toggleMuazzinPreview(it) },
                            onSetAlertMode = { viewModel.setAlertMode(it) },
                            onSetTheme = { viewModel.setTheme(it) },
                            onSetFontScale = { viewModel.setFontScale(it) },
                            onSetUse24Hour = { viewModel.setUse24Hour(it) },
                            onSetAppIcon = { viewModel.setAppIcon(it) },
                            onSetBackground = { viewModel.setBackground(it) },
                            onSetAppLanguage = { viewModel.setAppLanguage(it) },
                            onSignInGoogle = { viewModel.signInWithGoogle(context) },
                            onSyncNow = { viewModel.syncNow() },
                            onRestoreCloud = { viewModel.restoreFromCloud() },
                            onSignOut = { viewModel.signOut() }
                        )

                        AppDestination.QURAN -> QuranScreen(
                            surahs = quranSurahs,
                            isLoading = isQuranLoading,
                            settings = settings,
                            onSaveBookmark = { surahId, page -> viewModel.saveQuranBookmark(surahId, page) },
                            onChangeFontSize = { viewModel.changeQuranFontSize(it) },
                            onBack = {
                                requestedQuranSurahId = null
                                currentDestination = previousTab
                            },
                            initialSurahId = requestedQuranSurahId
                        )

                        AppDestination.ADHKAR -> AdhkarScreen(
                            settings = settings,
                            progressMap = adhkarProgress,
                            onIncrementDhikr = { id, target, cur -> viewModel.incrementDhikr(id, target, cur) },
                            onResetCategory = { viewModel.resetAdhkarCategory(it) },
                            onIncrementTasbih = { viewModel.incrementTasbih() },
                            onResetTasbih = { viewModel.resetTasbihCurrent() },
                            onSetTasbihTarget = { viewModel.setTasbihTarget(it) },
                            onSetTasbihPhrase = { viewModel.setTasbihPhraseIndex(it) },
                            onBack = { currentDestination = AppDestination.SERVICES }
                        )

                        AppDestination.ALARMS -> AlarmsScreen(
                            alarms = alarms,
                            todayPrayers = clockState.prayers,
                            use24Hour = settings.use24Hour,
                            onAddAlarm = { label, h, m, prayerId, vibrateOnly ->
                                viewModel.addAlarm(label, h, m, prayerId, vibrateOnly)
                            },
                            onToggleAlarm = { alarm, enabled -> viewModel.toggleAlarm(alarm, enabled) },
                            onDeleteAlarm = { viewModel.deleteAlarm(it) },
                            onBack = { currentDestination = previousTab }
                        )

                        AppDestination.SALAWAT -> SalawatScreen(
                            settings = settings,
                            nowMillis = nowMillis,
                            isPlayingPreview = isPlayingSalawat,
                            onToggleEnabled = { viewModel.toggleSalawatEnabled(it) },
                            onSelectInterval = { viewModel.setSalawatInterval(it) },
                            onTogglePreview = { viewModel.toggleSalawatPreview() },
                            onIncrementCount = { viewModel.incrementSalawatCount() },
                            onResetCount = { viewModel.resetSalawatCount() },
                            onStopAudio = { viewModel.stopAudioPreview() },
                            onBack = { currentDestination = previousTab }
                        )
                    }
                }
            }
        }
    }
    }
}
