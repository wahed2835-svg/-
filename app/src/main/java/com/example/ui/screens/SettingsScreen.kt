package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.UserSettingsState
import com.example.domain.AlertMode
import com.example.domain.AppThemeId
import com.example.domain.AsrMethod
import com.example.domain.CalculationMethod
import com.example.domain.CitiesCatalog
import com.example.domain.CityOption
import com.example.domain.MuazzinCatalog
import com.example.domain.PrayerType
import com.example.ui.SyncStatusState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: UserSettingsState,
    syncState: SyncStatusState,
    playingMuazzinId: String?,
    isLocatingGps: Boolean,
    onBack: () -> Unit,
    onStopAudio: () -> Unit,
    onSelectCity: (CityOption) -> Unit,
    onDetectGps: () -> Unit,
    onSetCalcMethod: (CalculationMethod) -> Unit,
    onSetAsrMethod: (AsrMethod) -> Unit,
    onAdjustOffset: (PrayerType, Int) -> Unit,
    onSelectMuazzin: (String) -> Unit,
    onTogglePreview: (String) -> Unit,
    onSetAlertMode: (AlertMode) -> Unit,
    onSetTheme: (AppThemeId) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetUse24Hour: (Boolean) -> Unit,
    onSetAppIcon: (String) -> Unit,
    onSetBackground: (String) -> Unit,
    onSetAppLanguage: (String) -> Unit,
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onRestoreCloud: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    // Hidden/collapsed by default until user taps each setting row
    var showCalcMethod by remember { mutableStateOf(false) }
    var showManualOffsets by remember { mutableStateOf(false) }
    var showMuazzinSection by remember { mutableStateOf(false) }
    var showThemesSection by remember { mutableStateOf(false) }
    var showAppIconSection by remember { mutableStateOf(false) }
    var showWallpaperSection by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            onDetectGps()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    BackHandler {
        onStopAudio()
        onBack()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            onStopAudio()
                            onBack()
                        },
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "الإعدادات",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 1. Optional Cloud Account & Sync
            item {
                SettingsSectionCard(
                    title = "الحساب والمزامنة (اختياري)",
                    icon = Icons.Filled.CloudSync
                ) {
                    Text(
                        text = "يعمل تطبيق المؤذن بالكامل بدون إنترنت أو حساب. يمكنك تسجيل الدخول اختيارياً بحساب Google لحفظ إعداداتك وموضع قراءتك ومزامنتها.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val user = syncState.user
                    if (user == null) {
                        Button(
                            onClick = onSignInGoogle,
                            enabled = !syncState.isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_google_signin_button")
                        ) {
                            if (syncState.isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("تسجيل الدخول بحساب Google")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ملاحظة: تسجيل الدخول بالبريد الإلكتروني وكلمة المرور يتطلب تفعيلاً يدوياً في لوحة تحكم Firebase.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user.displayName?.takeIf { it.isNotBlank() } ?: "مستخدم Google",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    user.email?.let { email ->
                                        Text(
                                            text = email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (settings.lastSyncedAtMillis > 0L) {
                                        val formatted = remember(settings.lastSyncedAtMillis) {
                                            SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                                                .format(Date(settings.lastSyncedAtMillis))
                                        }
                                        Text(
                                            text = "آخر مزامنة: $formatted",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !syncState.isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_sync_now_button")
                            ) {
                                Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حفظ سحابياً")
                            }
                            OutlinedButton(
                                onClick = onRestoreCloud,
                                enabled = !syncState.isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_restore_cloud_button")
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("استعادة")
                            }
                        }
                        TextButton(
                            onClick = onSignOut,
                            enabled = !syncState.isBusy,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("settings_signout_button")
                        ) {
                            Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تسجيل الخروج")
                        }
                    }

                    syncState.message?.let { msg ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (syncState.isError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
            }

            // 2. Prayer Time Settings (Location, Calculation Method, Asr, Manual Offsets)
            item {
                SettingsSectionCard(
                    title = "ضبط مواقيت الصلاة",
                    icon = Icons.Filled.Tune
                ) {
                    // Location row
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "الموقع الحالي",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = settings.cityName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasCoarse || hasFine) {
                                    onDetectGps()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                }
                            },
                            enabled = !isLocatingGps,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_gps_button")
                        ) {
                            if (isLocatingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تحديد تلقائي")
                            }
                        }
                        OutlinedButton(
                            onClick = { showCityDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_choose_city_button")
                        ) {
                            Icon(Icons.Filled.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اختيار مدينة")
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

                    // Calculation Method & Asr Method (Hidden until tapped)
                    CollapsibleInnerHeader(
                        title = "طريقة الحساب والمذهب",
                        summary = settings.calculationMethod.arabicName.substringBefore(" ("),
                        expanded = showCalcMethod,
                        onToggle = { showCalcMethod = !showCalcMethod },
                        testTag = "toggle_calc_method_section"
                    )
                    AnimatedVisibility(
                        visible = showCalcMethod,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            CalculationMethod.entries.forEach { method ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSetCalcMethod(method) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = settings.calculationMethod == method,
                                        onClick = { onSetCalcMethod(method) }
                                    )
                                    Text(
                                        text = method.arabicName,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "المذهب لحساب العصر",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AsrMethod.entries.forEach { asr ->
                                    FilterChip(
                                        selected = settings.asrMethod == asr,
                                        onClick = { onSetAsrMethod(asr) },
                                        label = { Text(if (asr == AsrMethod.STANDARD) "الجمهور" else "الحنفي") }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Manual Minute Offsets (±) (Hidden until tapped)
                    val nonZeroOffsetsCount = PrayerType.entries.count { settings.offsets.get(it) != 0 }
                    CollapsibleInnerHeader(
                        title = "تعديل الدقائق يدوياً (±)",
                        summary = if (nonZeroOffsetsCount == 0) "بدون تعديل (0 د)" else "$nonZeroOffsetsCount تعديلات مفعّلة",
                        expanded = showManualOffsets,
                        onToggle = { showManualOffsets = !showManualOffsets },
                        testTag = "toggle_manual_offsets_section"
                    )
                    AnimatedVisibility(
                        visible = showManualOffsets,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            PrayerType.entries.forEach { prayer ->
                                val offset = settings.offsets.get(prayer)
                                val sign = if (offset > 0) "+" else ""
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = prayer.arabicName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onAdjustOffset(prayer, -1) },
                                            modifier = Modifier.testTag("offset_minus_${prayer.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Remove,
                                                contentDescription = "إنقاص دقيقة",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "$sign$offset د",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = if (offset != 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(52.dp)
                                        )
                                        IconButton(
                                            onClick = { onAdjustOffset(prayer, 1) },
                                            modifier = Modifier.testTag("offset_plus_${prayer.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = "زيادة دقيقة",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Muazzin Voice & Alert Mode (Hidden until tapped)
            item {
                val activeMuazzin = MuazzinCatalog.findById(settings.muazzinId)
                CollapsibleSettingsCard(
                    title = "اختر صوت المؤذن",
                    subtitle = "${activeMuazzin.arabicName} • ${settings.alertMode.arabicName}",
                    icon = Icons.Filled.MusicNote,
                    expanded = showMuazzinSection,
                    onToggle = {
                        if (showMuazzinSection) onStopAudio()
                        showMuazzinSection = !showMuazzinSection
                    },
                    testTag = "toggle_muazzin_section"
                ) {
                    Text(
                        text = "وضع التنبيه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AlertMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.alertMode == mode,
                                onClick = { onSetAlertMode(mode) },
                                label = { Text(mode.arabicName) },
                                modifier = Modifier.testTag("alert_mode_${mode.id}")
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = "أصوات المؤذنين (تشغيل فوري بدون إنترنت)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    MuazzinCatalog.options.forEach { option ->
                        val isPlaying = playingMuazzinId == option.id
                        val isSelected = settings.muazzinId == option.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectMuazzin(option.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onSelectMuazzin(option.id) }
                                    )
                                    Column {
                                        Text(
                                            text = option.arabicName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = option.origin,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onTogglePreview(option.id) },
                                    modifier = Modifier.testTag("muazzin_preview_${option.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "إيقاف المعاينة" else "تشغيل المعاينة",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Themes & Appearance (Hidden until tapped)
            item {
                CollapsibleSettingsCard(
                    title = "الثيمات والمظهر",
                    subtitle = settings.themeId.arabicName,
                    icon = Icons.Filled.Palette,
                    expanded = showThemesSection,
                    onToggle = { showThemesSection = !showThemesSection },
                    testTag = "toggle_themes_section"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppThemeId.entries.forEach { theme ->
                            val selected = settings.themeId == theme
                            val swatchColors = when (theme) {
                                AppThemeId.ISLAMIC_GREEN -> Color(0xFF0B503B) to Color(0xFFC29547)
                                AppThemeId.CALM_DAY -> Color(0xFF1B6573) to Color(0xFF4D8A78)
                                AppThemeId.MIDNIGHT_DARK -> Color(0xFF0C1513) to Color(0xFF56CBA9)
                                AppThemeId.WARM_SAND -> Color(0xFF8A4C2A) to Color(0xFF3F5943)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSetTheme(theme) }
                                    .testTag("theme_option_${theme.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchColors.first)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchColors.second)
                                                    .border(2.dp, Color.White, CircleShape)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = theme.arabicName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = theme.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "مُفعّل",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Dynamic App Icon Switcher
            item {
                AppIconSelectorSection(
                    selectedIconId = settings.appIconId,
                    expanded = showAppIconSection,
                    onToggle = { showAppIconSection = !showAppIconSection },
                    onSelectIcon = onSetAppIcon
                )
            }

            // 6. Islamic Backgrounds / Wallpapers
            item {
                IslamicBackgroundSelectorSection(
                    selectedBackgroundId = settings.backgroundId,
                    expanded = showWallpaperSection,
                    onToggle = { showWallpaperSection = !showWallpaperSection },
                    onSelectBackground = onSetBackground
                )
            }

            // 7. App Language (Top 15 world languages starting with Arabic)
            item {
                AppLanguageTileCard(
                    currentLanguageCode = settings.appLanguageCode,
                    onClick = { showLanguageDialog = true }
                )
            }

            // 5. Accessibility (Font Scale & 24h Format)
            item {
                SettingsSectionCard(
                    title = "إمكانية القراءة والعرض",
                    icon = Icons.Filled.TextFields
                ) {
                    Text(
                        text = "حجم الخط في التطبيق",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            1.0f to "عادي",
                            1.15f to "كبير",
                            1.30f to "كبير جداً"
                        ).forEach { (scale, label) ->
                            FilterChip(
                                selected = kotlin.math.abs(settings.fontScale - scale) < 0.05f,
                                onClick = { onSetFontScale(scale) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("font_scale_$label")
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "نظام 24 ساعة",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "عرض الوقت بصيغة 18:30 بدلاً من 6:30 م",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.use24Hour,
                            onCheckedChange = onSetUse24Hour,
                            modifier = Modifier.testTag("settings_24h_switch")
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showCityDialog) {
        CityPickerDialog(
            selectedCityId = settings.cityId,
            onDismiss = { showCityDialog = false },
            onSelect = { city ->
                onSelectCity(city)
                showCityDialog = false
            }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedLanguageCode = settings.appLanguageCode,
            onDismiss = { showLanguageDialog = false },
            onSelect = { code ->
                onSetAppLanguage(code)
                showLanguageDialog = false
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun CityPickerDialog(
    selectedCityId: String,
    onDismiss: () -> Unit,
    onSelect: (CityOption) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) CitiesCatalog.cities
        else CitiesCatalog.cities.filter {
            it.arabicName.contains(query, ignoreCase = true) ||
                it.countryName.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر مدينتك", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث عن مدينة أو دولة...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    items(filtered, key = { it.id }) { city ->
                        val isSelected = city.id == selectedCityId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(city) }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = city.arabicName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = city.countryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}
