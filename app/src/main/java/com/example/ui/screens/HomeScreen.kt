package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserSettingsState
import com.example.domain.AppStrings
import com.example.domain.DailyReflection
import com.example.domain.DailyReflectionCatalog
import com.example.domain.HijriCalendarHelper
import com.example.domain.IslamicBackgroundCatalog
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerTimeEntry
import com.example.domain.PrayerType
import com.example.domain.ReflectionType
import com.example.ui.HomeClockUiState
import com.example.ui.PrayerRemainingInfo
import com.example.ui.theme.AccentGoldBanner
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.HeroDarkScrimBottom
import com.example.ui.theme.HeroDarkScrimTop

@Composable
fun HomeScreen(
    clockState: HomeClockUiState,
    settings: UserSettingsState,
    onOpenSettings: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenQuranSurah: (Int) -> Unit,
    onOpenSalawat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labels = AppStrings.forCode(settings.appLanguageCode)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            item {
                HomeTopHeader(
                    title = labels.appTitle,
                    cityName = settings.cityName,
                    onOpenSettings = onOpenSettings
                )
            }

            // Hero Digital Clock + Dates + Integrated Ramadan Countdown
            item {
                HeroClockBanner(
                    clockState = clockState,
                    cityName = settings.cityName,
                    backgroundId = settings.backgroundId
                )
            }

            // Next Prayer Countdown Strip
            item {
                NextPrayerCountdownCard(
                    clockState = clockState,
                    use24Hour = settings.use24Hour,
                    onQuickAlarm = onOpenAlarms
                )
            }

            // Friday: show ONLY animated Surah Al-Kahf + Salawat reminder (no daily ayah/hadith)
            if (clockState.isFriday) {
                item {
                    FridayAnimatedReminderCard(
                        onReadKahf = { onOpenQuranSurah(18) },
                        onOpenSalawat = onOpenSalawat
                    )
                }
            } else {
                // Other days: show Daily Ayah or Hadith with Explanation
                item {
                    DailyReflectionCard(
                        reflection = clockState.dailyReflection,
                        onOpenSurah = onOpenQuranSurah
                    )
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = labels.todayPrayers,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = settings.calculationMethod.arabicName.substringBefore(" ("),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Prayer Times Rows: Name | Remaining | Time
            items(clockState.prayers, key = { it.type.id }) { entry ->
                PrayerTimeRowCard(
                    entry = entry,
                    remaining = clockState.prayerRemaining[entry.type.id],
                    use24Hour = settings.use24Hour,
                    offsetMinutes = settings.offsets.get(entry.type)
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HomeTopHeader(
    title: String,
    cityName: String,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable(onClick = onOpenSettings)
                    .testTag("home_city_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 1.dp
        ) {
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "الإعدادات",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroClockBanner(
    clockState: HomeClockUiState,
    cityName: String,
    backgroundId: String
) {
    val bgOption = IslamicBackgroundCatalog.findById(backgroundId)
    val previewPainter = if (LocalInspectionMode.current && bgOption.drawableRes != null) {
        painterResource(bgOption.drawableRes)
    } else null

    Card(
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10.6f)
            .testTag("hero_clock_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bgOption.drawableRes != null) {
                AsyncImage(
                    model = bgOption.drawableRes,
                    contentDescription = bgOption.arabicName,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF042D22), Color(0xFF0B503B), Color(0xFF146B52))
                            )
                        )
                )
            }
            // Subtle dark emerald scrim for crisp text legibility in every theme
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(HeroDarkScrimTop, HeroDarkScrimBottom)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = clockState.hijriDate,
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentGoldBanner,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = clockState.digitalTime,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 40.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (clockState.periodLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = clockState.periodLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = AccentGoldBanner,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${clockState.gregorianDate} • $cityName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Ramadan countdown integrated directly inside the Hero Clock card
                val ramadan = clockState.ramadanCountdown
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.34f),
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = AccentGoldBanner.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(50)
                        )
                        .testTag("ramadan_countdown_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NightsStay,
                            contentDescription = null,
                            tint = AccentGoldBanner,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (ramadan.isRamadan) {
                                "رمضان كريم • اليوم ${ramadan.currentRamadanDay} من الشهر المبارك"
                            } else {
                                "باقي ${HijriCalendarHelper.formatArabicDaysCount(ramadan.daysRemaining)} على شهر رمضان المبارك"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = AccentGoldBanner,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NextPrayerCountdownCard(
    clockState: HomeClockUiState,
    use24Hour: Boolean,
    onQuickAlarm: () -> Unit
) {
    val next = clockState.nextPrayer
    val animatedProgress by animateFloatAsState(
        targetValue = clockState.nextPrayerProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "prayer_progress"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_prayer_countdown_card")
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (next != null) {
                                "الصلاة القادمة: ${next.type.arabicName}"
                            } else {
                                "الصلاة القادمة"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (next != null) {
                        Text(
                            text = "موعد الأذان: ${PrayerTimeCalculator.formatMinutes(next.minutesFromMidnight, use24Hour)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = clockState.countdownText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = onQuickAlarm,
                        modifier = Modifier.testTag("home_quick_alarm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "منبهات الصلاة",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun FridayAnimatedReminderCard(
    onReadKahf: () -> Unit,
    onOpenSalawat: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "friday_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_rotation"
    )
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )
    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = AccentGoldBanner.copy(alpha = 0.55f + shimmerShift * 0.35f),
                shape = RoundedCornerShape(26.dp)
            )
            .testTag("friday_animated_reminder_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF063A2B),
                            Color(0xFF0B5640),
                            Color(0xFF073E2E)
                        )
                    )
                )
        ) {
            // Animated Islamic starlight & soft glowing aura background
            Canvas(
                modifier = Modifier
                    .matchParentSize()
            ) {
                val center = Offset(size.width / 2f, size.height * 0.32f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AccentGoldBanner.copy(alpha = 0.22f + shimmerShift * 0.12f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.65f * pulse
                    ),
                    radius = size.minDimension * 0.65f * pulse,
                    center = center
                )

                // Softly rotating ornamental 8-pointed star halo
                rotate(degrees = starRotation, pivot = center) {
                    val outerR = size.minDimension * 0.24f
                    val innerR = outerR * 0.58f
                    val starPath = Path()
                    for (i in 0 until 16) {
                        val angle = Math.toRadians(i * 22.5)
                        val r = if (i % 2 == 0) outerR else innerR
                        val x = center.x + (r * cos(angle)).toFloat()
                        val y = center.y + (r * sin(angle)).toFloat()
                        if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
                    }
                    starPath.close()
                    drawPath(
                        path = starPath,
                        color = AccentGoldBanner.copy(alpha = 0.12f)
                    )
                }

                // Twinkling golden light particles
                val stars = listOf(
                    Offset(size.width * 0.12f, size.height * 0.18f),
                    Offset(size.width * 0.88f, size.height * 0.15f),
                    Offset(size.width * 0.20f, size.height * 0.62f),
                    Offset(size.width * 0.82f, size.height * 0.55f),
                    Offset(size.width * 0.08f, size.height * 0.44f),
                    Offset(size.width * 0.92f, size.height * 0.38f)
                )
                stars.forEachIndexed { idx, pt ->
                    val alpha = if (idx % 2 == 0) starAlpha else (1.3f - starAlpha).coerceIn(0.25f, 1f)
                    val radius = if (idx % 2 == 0) 4.5f * pulse else 3.2f
                    drawCircle(
                        color = AccentGoldBanner.copy(alpha = alpha * 0.85f),
                        radius = radius,
                        center = pt
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AccentGoldBanner.copy(alpha = 0.20f),
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = AccentGoldBanner.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        text = "جمعة مباركة",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AccentGoldBanner,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Breathing glowing crescent & book emblem
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    AccentGoldBanner.copy(alpha = 0.36f),
                                    AccentGoldBanner.copy(alpha = 0.08f)
                                )
                            )
                        )
                        .border(1.5.dp, AccentGoldBanner.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = AccentGoldBanner,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "لا تنسَ قراءة سورة الكهف",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "والإكثار من الصلاة على النبي محمد ﷺ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentGoldBanner,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 32.sp
                    ),
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onReadKahf,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGoldBanner,
                            contentColor = Color(0xFF063628)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("read_kahf_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "سورة الكهف",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenSalawat,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AccentGoldBanner
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = AccentGoldBanner.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("friday_open_salawat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الصلاة عليه ﷺ",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyReflectionCard(
    reflection: DailyReflection,
    onOpenSurah: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("daily_reflection_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (reflection.type == ReflectionType.AYAH) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val badgeContentColor = if (reflection.type == ReflectionType.AYAH) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                        Icon(
                            imageVector = if (reflection.type == ReflectionType.AYAH) {
                                Icons.AutoMirrored.Filled.MenuBook
                            } else {
                                Icons.Filled.FormatQuote
                            },
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = reflection.type.arabicLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = badgeContentColor
                        )
                    }
                }
                Text(
                    text = reflection.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = reflection.text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 36.sp
                ),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(
                        text = "الشرح والفائدة",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = reflection.explanation,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val surahId = reflection.surahId
            if (reflection.type == ReflectionType.AYAH && surahId != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onOpenSurah(surahId) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("daily_reflection_open_surah")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "فتح السورة في المصحف")
                }
            }
        }
    }
}

@Composable
private fun PrayerTimeRowCard(
    entry: PrayerTimeEntry,
    remaining: PrayerRemainingInfo?,
    use24Hour: Boolean,
    offsetMinutes: Int
) {
    val bgColor by animateColorAsState(
        targetValue = if (entry.isNext) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
        },
        animationSpec = tween(250),
        label = "row_bg"
    )
    val borderColor = if (entry.isNext) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        tonalElevation = if (entry.isNext) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (entry.isNext) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("prayer_row_${entry.type.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Column 1 (Start): Icon + Prayer Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1.1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (entry.isNext) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = prayerIcon(entry.type),
                        contentDescription = null,
                        tint = if (entry.isNext) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = entry.type.arabicName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.isNext) {
                        Text(
                            text = "القادمة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    } else if (offsetMinutes != 0) {
                        val sign = if (offsetMinutes > 0) "+" else ""
                        Text(
                            text = "تعديل: $sign$offsetMinutes د",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Column 2 (Center): Remaining time strictly BETWEEN prayer name and prayer time
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (remaining != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            entry.isNext -> MaterialTheme.colorScheme.primaryContainer
                            remaining.isFuture -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        }
                    ) {
                        Text(
                            text = remaining.text,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                entry.isNext -> MaterialTheme.colorScheme.primary
                                remaining.isFuture -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                            },
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Column 3 (End): Prayer Time
            Text(
                text = PrayerTimeCalculator.formatMinutes(entry.minutesFromMidnight, use24Hour),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum",
                    fontSize = 16.sp
                ),
                fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold,
                color = if (entry.isNext) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.9f)
            )
        }
    }
}

private fun prayerIcon(type: PrayerType): ImageVector = when (type) {
    PrayerType.FAJR -> Icons.Filled.WbTwilight
    PrayerType.SUNRISE -> Icons.Filled.WbSunny
    PrayerType.DHUHR -> Icons.Filled.WbSunny
    PrayerType.ASR -> Icons.Filled.WbTwilight
    PrayerType.MAGHRIB -> Icons.Filled.Brightness2
    PrayerType.ISHA -> Icons.Outlined.Nightlight
}
