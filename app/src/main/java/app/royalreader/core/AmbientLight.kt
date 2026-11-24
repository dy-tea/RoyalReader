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
    const val DARK_THRESHOLD_LUX = 25f
    const val LIGHT_THRESHOLD_LUX = 60f

    /**
     * Keep readings inside the band from repeadely switching the theme.
     **/
    fun isDark(lux: Float, currentlyDark: Boolean): Boolean = when {
        lux.isNaN() -> currentlyDark
        lux <= DARK_THRESHOLD_LUX -> true
        lux >= LIGHT_THRESHOLD_LUX -> false
        else -> currentlyDark
    }
}

/**
 * Dark theme state driven by the ambient light sensor while [enabled].
 * Falls back to the system theme when disabled or when the device has no
 * light sensor.
 **/
@Composable
fun rememberAmbientDarkTheme(enabled: Boolean): Boolean {
    val systemDark = isSystemInDarkTheme()
    if (!enabled) return systemDark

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

    DisposableEffect(sensorManager, lightSensor, lifecycleOwner) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                dark = AmbientLightTheme.isDark(event.values.firstOrNull() ?: Float.NaN, dark)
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
