package app.royalreader.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Decides the app theme from the ambient light sensor (lux).
 **/
object AmbientLightTheme {
    /**
     * Defaults lux values for theme change thresholds.
     **/
    const val DEFAULT_DARK_THRESHOLD_LUX = 25f
    const val DEFAULT_LIGHT_THRESHOLD_LUX = 60f

    const val MIN_THRESHOLD_LUX = 0f
    const val MAX_THRESHOLD_LUX = 300f
    const val MIN_HYSTERESIS_LUX = 5f
    const val THRESHOLD_STEP_LUX = 5f

    data class Thresholds(val darkLux: Float, val lightLux: Float)

    /**
     * Clamp a pair of thresholds into the supported range, keeping at least
     * [MIN_HYSTERESIS_LUX] between them.
     **/
    fun normalizeThresholds(darkLux: Float, lightLux: Float): Thresholds {
        val light = lightLux.coerceIn(
            MIN_THRESHOLD_LUX + MIN_HYSTERESIS_LUX,
            MAX_THRESHOLD_LUX,
        )
        val dark = darkLux.coerceIn(
            MIN_THRESHOLD_LUX,
            light - MIN_HYSTERESIS_LUX,
        )
        return Thresholds(dark, light)
    }

    /**
     * [darkThresholdLux] is the lux level at or below which the dark theme is
     * applied, and [lightThresholdLux] the level at or above which the light
     * theme is restored.
     **/
    fun isDark(
        lux: Float,
        currentlyDark: Boolean,
        darkThresholdLux: Float = DEFAULT_DARK_THRESHOLD_LUX,
        lightThresholdLux: Float = DEFAULT_LIGHT_THRESHOLD_LUX,
    ): Boolean = when {
        lux.isNaN() -> currentlyDark
        lux <= darkThresholdLux -> true
        lux >= lightThresholdLux -> false
        else -> currentlyDark
    }
}

/**
 * Dark theme state driven by the ambient light sensor while [enabled].
 * Falls back to the system theme when disabled or when the device has no
 * light sensor.
 **/
@Composable
fun rememberAmbientDarkTheme(
    enabled: Boolean,
    darkThresholdLux: Float = AmbientLightTheme.DEFAULT_DARK_THRESHOLD_LUX,
    lightThresholdLux: Float = AmbientLightTheme.DEFAULT_LIGHT_THRESHOLD_LUX,
): Boolean {
    val systemDark = isSystemInDarkTheme()
    if (!enabled) return systemDark

    val thresholds = remember(darkThresholdLux, lightThresholdLux) {
        AmbientLightTheme.normalizeThresholds(darkThresholdLux, lightThresholdLux)
    }
    val context = LocalContext.current
    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val lightSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    }
    if (sensorManager == null || lightSensor == null) return systemDark

    var dark by remember(sensorManager) { mutableStateOf(systemDark) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(sensorManager, lightSensor, lifecycleOwner, thresholds) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                dark = AmbientLightTheme.isDark(
                    event.values.firstOrNull() ?: Float.NaN,
                    dark,
                    thresholds.darkLux,
                    thresholds.lightLux,
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START ->
                    sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)

                Lifecycle.Event.ON_STOP -> sensorManager.unregisterListener(listener)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(listener)
        }
    }
    return dark
}
