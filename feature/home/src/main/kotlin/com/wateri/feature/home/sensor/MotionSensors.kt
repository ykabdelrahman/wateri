package com.wateri.feature.home.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * One accelerometer listener for both home-screen gestures, registered only while the screen is resumed
 * and only when [tilt] or [shake] is on:
 * - returns the water-plane tilt in degrees (low-pass filtered, clamped to ±[MAX_TILT]);
 * - calls [onShake] on a firm shake (> [SHAKE_G] g), at most once per [SHAKE_COOLDOWN_MS].
 */
@Composable
fun rememberMotionSensors(tilt: Boolean, shake: Boolean, onShake: () -> Unit): State<Float> {
    val context = LocalContext.current
    val degrees = remember { mutableFloatStateOf(0f) }
    val latestOnShake = rememberUpdatedState(onShake)
    LifecycleResumeEffect(tilt, shake) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = if (manager != null && sensor != null && (tilt || shake)) {
            MotionListener(tilt, shake, onTilt = { degrees.floatValue = it }, onShake = { latestOnShake.value() })
                .also { manager.registerListener(it, sensor, SensorManager.SENSOR_DELAY_UI) }
        } else {
            null
        }
        if (!tilt) degrees.floatValue = 0f
        onPauseOrDispose { listener?.let { manager?.unregisterListener(it) } }
    }
    return degrees
}

private class MotionListener(
    private val tilt: Boolean,
    private val shake: Boolean,
    private val onTilt: (Float) -> Unit,
    private val onShake: () -> Unit,
) : SensorEventListener {
    private var smoothed = 0f
    private var lastShakeAt = 0L

    override fun onSensorChanged(event: SensorEvent) {
        val (x, y, z) = Triple(event.values[0], event.values[1], event.values[2])
        if (tilt) {
            // Rolling the phone left (x > 0) should slosh the water's surface the other way round.
            val raw = Math.toDegrees(atan2(x.toDouble(), y.toDouble().coerceAtLeast(MIN_UPRIGHT))).toFloat()
            smoothed += (raw.coerceIn(-MAX_TILT, MAX_TILT) - smoothed) * SMOOTHING
            onTilt(-smoothed)
        }
        if (shake) {
            val g = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
            val now = event.timestamp / 1_000_000
            if (g > SHAKE_G && now - lastShakeAt > SHAKE_COOLDOWN_MS) {
                lastShakeAt = now
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

private const val MAX_TILT = 25f
private const val SMOOTHING = 0.12f
private const val MIN_UPRIGHT = 1.0
private const val SHAKE_G = 2.6f
private const val SHAKE_COOLDOWN_MS = 1_500L
