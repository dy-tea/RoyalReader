package app.royalreader.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.royalreader.core.AmbientLightTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Global app preferences, persisted via DataStore.
 **/
data class AppSettings(
    val reducedAnimations: Boolean = false,
    val autoBrightness: Boolean = false,
    val ambientDarkMode: Boolean = false,
    val ambientDarkThresholdLux: Float = AmbientLightTheme.DEFAULT_DARK_THRESHOLD_LUX,
    val ambientLightThresholdLux: Float = AmbientLightTheme.DEFAULT_LIGHT_THRESHOLD_LUX,
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore("app_settings")

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val store: DataStore<Preferences> = context.settingsDataStore

    private object Keys {
        val REDUCED_ANIMATIONS = booleanPreferencesKey("reduced_animations")
        val AUTO_BRIGHTNESS = booleanPreferencesKey("auto_brightness")
        val AMBIENT_DARK_MODE = booleanPreferencesKey("ambient_dark_mode")
        val AMBIENT_DARK_THRESHOLD_LUX = floatPreferencesKey("ambient_dark_threshold_lux")
        val AMBIENT_LIGHT_THRESHOLD_LUX = floatPreferencesKey("ambient_light_threshold_lux")
    }

    val settings: Flow<AppSettings> = store.data.map { prefs ->
        AppSettings(
            reducedAnimations = prefs[Keys.REDUCED_ANIMATIONS] ?: false,
            autoBrightness = prefs[Keys.AUTO_BRIGHTNESS] ?: false,
            ambientDarkMode = prefs[Keys.AMBIENT_DARK_MODE] ?: false,
            ambientDarkThresholdLux = prefs[Keys.AMBIENT_DARK_THRESHOLD_LUX]
                ?: AmbientLightTheme.DEFAULT_DARK_THRESHOLD_LUX,
            ambientLightThresholdLux = prefs[Keys.AMBIENT_LIGHT_THRESHOLD_LUX]
                ?: AmbientLightTheme.DEFAULT_LIGHT_THRESHOLD_LUX,
        )
    }

    suspend fun setReducedAnimations(enabled: Boolean) {
        store.edit { it[Keys.REDUCED_ANIMATIONS] = enabled }
    }

    suspend fun setAutoBrightness(enabled: Boolean) {
        store.edit { it[Keys.AUTO_BRIGHTNESS] = enabled }
    }

    suspend fun setAmbientDarkMode(enabled: Boolean) {
        store.edit { it[Keys.AMBIENT_DARK_MODE] = enabled }
    }

    suspend fun setAmbientThresholds(darkThresholdLux: Float, lightThresholdLux: Float) {
        val thresholds = AmbientLightTheme.normalizeThresholds(
            darkThresholdLux,
            lightThresholdLux,
        )
        store.edit {
            it[Keys.AMBIENT_DARK_THRESHOLD_LUX] = thresholds.darkLux
            it[Keys.AMBIENT_LIGHT_THRESHOLD_LUX] = thresholds.lightLux
        }
    }
}
