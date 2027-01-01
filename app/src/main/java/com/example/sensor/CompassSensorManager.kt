package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassReading(
    val azimuthDegrees: Float,
    val accuracy: Int,
    val hasHardwareSensor: Boolean
) {
    val needsCalibration: Boolean
        get() = hasHardwareSensor && (
            accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
            )
}

class CompassSensorManager(private val context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val displayManager = context.getSystemService(DisplayManager::class.java)

    val hasCompassSensor: Boolean
        get() = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null ||
            (sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null &&
                sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null)

    fun observeAzimuth(): Flow<CompassReading> = callbackFlow {
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationVector == null && (accelerometer == null || magnetometer == null)) {
            trySend(CompassReading(0f, SensorManager.SENSOR_STATUS_ACCURACY_HIGH, false))
            awaitClose { }
            return@callbackFlow
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasGeo = false
        var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
        var sinSmooth = 0.0
        var cosSmooth = 1.0
        var initialized = false
        val alpha = 0.14

        fun emitHeading(rawDeg: Float) {
            val rad = Math.toRadians(rawDeg.toDouble())
            if (!initialized) {
                sinSmooth = sin(rad)
                cosSmooth = cos(rad)
                initialized = true
            } else {
                sinSmooth = (1 - alpha) * sinSmooth + alpha * sin(rad)
                cosSmooth = (1 - alpha) * cosSmooth + alpha * cos(rad)
            }
            val smoothed = ((Math.toDegrees(atan2(sinSmooth, cosSmooth)) + 360.0) % 360.0).toFloat()
            trySend(
                CompassReading(
                    azimuthDegrees = smoothed,
                    accuracy = currentAccuracy,
                    hasHardwareSensor = true
                )
            )
        }

        fun remapForDisplay(rotationMatrix: FloatArray, outMatrix: FloatArray) {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            when (rotation) {
                Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(
                    rotationMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, outMatrix
                )
                Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(
                    rotationMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, outMatrix
                )
                Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(
                    rotationMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, outMatrix
                )
                else -> System.arraycopy(rotationMatrix, 0, outMatrix, 0, rotationMatrix.size)
            }
        }

        val listener = object : SensorEventListener {
            private val rMatrix = FloatArray(9)
            private val remapped = FloatArray(9)
            private val orientation = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMatrix, event.values)
                        remapForDisplay(rMatrix, remapped)
                        SensorManager.getOrientation(remapped, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        emitHeading(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasGeo = true
                    }
                }
                if (rotationVector == null && hasGravity && hasGeo) {
                    val ok = SensorManager.getRotationMatrix(rMatrix, null, gravity, geomagnetic)
                    if (ok) {
                        remapForDisplay(rMatrix, remapped)
                        SensorManager.getOrientation(remapped, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        emitHeading(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    currentAccuracy = accuracy
                    val heading = ((Math.toDegrees(atan2(sinSmooth, cosSmooth)) + 360.0) % 360.0).toFloat()
                    trySend(CompassReading(heading, currentAccuracy, true))
                }
            }
        }

        if (rotationVector != null) {
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magnetometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        awaitClose { sensorManager.unregisterListener(listener) }
    }
}
