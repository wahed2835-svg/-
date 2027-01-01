package com.example.ui.screens

import android.graphics.Paint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettingsState
import com.example.sensor.CompassReading
import com.example.ui.theme.QiblaAlignedGreen
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    settings: UserSettingsState,
    compassReading: CompassReading,
    qiblaBearing: Double,
    distanceKm: Int,
    modifier: Modifier = Modifier
) {
    val heading = if (compassReading.hasHardwareSensor) compassReading.azimuthDegrees else 0f
    // Relative angle from device top toward Kaaba
    val rawRelative = ((qiblaBearing.toFloat() - heading) + 540f) % 360f - 180f
    val isAligned = compassReading.hasHardwareSensor && abs(rawRelative) <= 6f

    val dialRotation by animateFloatAsState(
        targetValue = -heading,
        animationSpec = spring(stiffness = 120f, dampingRatio = 0.8f),
        label = "compass_dial_rotation"
    )
    val qiblaPointerRotation by animateFloatAsState(
        targetValue = qiblaBearing.toFloat() - heading,
        animationSpec = spring(stiffness = 120f, dampingRatio = 0.8f),
        label = "qibla_pointer_rotation"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVar = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "اتجاه القبلة",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "بناءً على موقعك الحالي: ${settings.cityName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Calibration alert banner when magnetometer accuracy is low
            AnimatedVisibility(visible = compassReading.needsCalibration) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .testTag("qibla_calibration_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ScreenRotation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "دقة البوصلة منخفضة",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "حرّك الهاتف بلطف على شكل رقم 8 في الهواء لمعايرة المستشعر المغناطيسي.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Alignment status pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAligned) {
                    QiblaAlignedGreen
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.testTag("qibla_status_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Filled.CheckCircle else Icons.Filled.Explore,
                        contentDescription = null,
                        tint = if (isAligned) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isAligned -> "أنت الآن باتجاه القبلة المشرفة"
                            !compassReading.hasHardwareSensor -> "زاوية القبلة محسوبَة فلكياً (لا يتوفر مستشعر بوصلة)"
                            rawRelative > 0 -> "أدر الهاتف نحو اليمين قليلاً (${abs(rawRelative).toInt()}°)"
                            else -> "أدر الهاتف نحو اليسار قليلاً (${abs(rawRelative).toInt()}°)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isAligned) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Interactive Compass Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .aspectRatio(1f)
                    .testTag("qibla_compass_canvas"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f * 0.90f

                    // Alignment glow halo
                    drawCircle(
                        color = if (isAligned) {
                            QiblaAlignedGreen.copy(alpha = 0.18f)
                        } else {
                            primaryColor.copy(alpha = 0.06f)
                        },
                        radius = radius * 1.09f,
                        center = center
                    )

                    // Dial body
                    drawCircle(
                        color = surfaceColor,
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = if (isAligned) QiblaAlignedGreen else primaryColor.copy(alpha = 0.35f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = if (isAligned) 8f else 5f)
                    )

                    // Inner ring
                    drawCircle(
                        color = surfaceVar,
                        radius = radius * 0.72f,
                        center = center,
                        style = Stroke(width = 3f)
                    )

                    // Fixed top device reference tick
                    drawLine(
                        color = if (isAligned) QiblaAlignedGreen else primaryColor,
                        start = Offset(center.x, center.y - radius - 14f),
                        end = Offset(center.x, center.y - radius + 16f),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )

                    // Rotating compass rose
                    rotate(degrees = dialRotation, pivot = center) {
                        for (deg in 0 until 360 step 5) {
                            val angleRad = Math.toRadians((deg - 90).toDouble())
                            val isMajor = deg % 90 == 0
                            val isMid = deg % 30 == 0
                            val outer = radius - 12f
                            val inner = outer - when {
                                isMajor -> 28f
                                isMid -> 18f
                                else -> 10f
                            }
                            drawLine(
                                color = if (isMajor) primaryColor else mutedColor.copy(alpha = 0.45f),
                                start = Offset(
                                    center.x + (outer * cos(angleRad)).toFloat(),
                                    center.y + (outer * sin(angleRad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (inner * cos(angleRad)).toFloat(),
                                    center.y + (inner * sin(angleRad)).toFloat()
                                ),
                                strokeWidth = if (isMajor) 5f else 2f,
                                cap = StrokeCap.Round
                            )
                        }

                        // Arabic cardinal letters (N/E/S/W)
                        val cardinals = listOf(
                            0 to "ش",
                            90 to "ق",
                            180 to "ج",
                            270 to "غ"
                        )
                        val textPaint = Paint().apply {
                            isAntiAlias = true
                            textAlign = Paint.Align.CENTER
                            textSize = radius * 0.13f
                            isFakeBoldText = true
                        }
                        cardinals.forEach { (deg, label) ->
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val dist = radius * 0.57f
                            val x = center.x + (dist * cos(rad)).toFloat()
                            val y = center.y + (dist * sin(rad)).toFloat() + textPaint.textSize * 0.35f
                            textPaint.color = if (deg == 0) goldColor.toArgb() else onSurface.toArgb()
                            drawContext.canvas.nativeCanvas.drawText(label, x, y, textPaint)
                        }
                    }

                    // Rotating golden Qibla direction arrow + Kaaba icon at tip
                    rotate(degrees = qiblaPointerRotation, pivot = center) {
                        val arrowPath = Path().apply {
                            moveTo(center.x, center.y - radius * 0.80f)
                            lineTo(center.x - radius * 0.09f, center.y + radius * 0.10f)
                            lineTo(center.x, center.y + radius * 0.01f)
                            lineTo(center.x + radius * 0.09f, center.y + radius * 0.10f)
                            close()
                        }
                        drawPath(
                            path = arrowPath,
                            color = if (isAligned) QiblaAlignedGreen else goldColor
                        )

                        // Stylized miniature Kaaba square at the arrow tip
                        val kSize = radius * 0.15f
                        val kLeft = center.x - kSize / 2f
                        val kTop = center.y - radius * 0.94f
                        drawRect(
                            color = Color(0xFF1A1A1A),
                            topLeft = Offset(kLeft, kTop),
                            size = Size(kSize, kSize)
                        )
                        // Golden Kiswah band
                        drawRect(
                            color = goldColor,
                            topLeft = Offset(kLeft, kTop + kSize * 0.28f),
                            size = Size(kSize, kSize * 0.16f)
                        )
                    }

                    // Center pivot medallion
                    drawCircle(
                        color = if (isAligned) QiblaAlignedGreen else primaryColor,
                        radius = radius * 0.09f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White,
                        radius = radius * 0.038f,
                        center = center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Readout Cards: Qibla Angle & Distance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricReadoutCard(
                    title = "زاوية القبلة",
                    value = String.format("%.1f°", qiblaBearing),
                    subtitle = "من الشمال الجغرافي",
                    modifier = Modifier.weight(1f)
                )
                MetricReadoutCard(
                    title = "المسافة إلى مكة",
                    value = String.format("%,d كم", distanceKm),
                    subtitle = "المسافة المستقيمة",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Helpful static tip card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "لأدق نتيجة، ضع الهاتف بشكل أفقي مستوٍ وأبعده عن الأجسام المعدنية والأجهزة الكهربائية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MetricReadoutCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}
