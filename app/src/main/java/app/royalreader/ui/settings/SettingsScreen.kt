package app.royalreader.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import app.royalreader.core.AmbientLightTheme
import kotlin.math.roundToInt

/**
 * Global app settings.
 **/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewmodel: SettingsViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull<androidx.lifecycle.ViewModelStoreOwner>(LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            },
        null
    ),
) {
    val state by viewmodel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            SettingsToggle(
                title = "Reduced animations",
                subtitle = "Skip reader transitions to save battery",
                checked = state.reducedAnimations,
                onCheckedChange = viewmodel::setReducedAnimations,
            )
            HorizontalDivider()
            SettingsToggle(
                title = "Auto brightness",
                subtitle = "Dim the reading surface as system brightness falls",
                checked = state.autoBrightness,
                onCheckedChange = viewmodel::setAutoBrightness,
            )
            HorizontalDivider()
            SettingsToggle(
                title = "Dark mode by ambient light",
                subtitle = "Use the light sensor to switch between light and dark themes",
                checked = state.ambientDarkMode,
                onCheckedChange = viewmodel::setAmbientDarkMode,
            )
            if (state.ambientDarkMode) {
                SettingsThresholdRange(
                    darkThresholdLux = state.ambientDarkThresholdLux,
                    lightThresholdLux = state.ambientLightThresholdLux,
                    onValueChangeFinished = viewmodel::setAmbientThresholds,
                )
            }
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "About",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Text(
                text = "RoyalReader - read RoyalRoad novels offline. " +
                    "Version 1.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsThresholdRange(
    darkThresholdLux: Float,
    lightThresholdLux: Float,
    onValueChangeFinished: (Float, Float) -> Unit,
) {
    var dark by remember(darkThresholdLux) { mutableStateOf(darkThresholdLux) }
    var light by remember(lightThresholdLux) { mutableStateOf(lightThresholdLux) }
    val min = AmbientLightTheme.MIN_THRESHOLD_LUX
    val max = AmbientLightTheme.MAX_THRESHOLD_LUX
    val gap = AmbientLightTheme.MIN_HYSTERESIS_LUX
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column {
            Text(
                text = "Switching thresholds",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "Dark theme below ${dark.roundToInt()} lux, " +
                    "light theme above ${light.roundToInt()} lux",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        RangeSlider(
            value = dark..light,
            onValueChange = { range ->
                if (range.start != dark) {
                    dark = range.start.coerceAtMost(max - gap)
                    light = maxOf(range.endInclusive, dark + gap).coerceAtMost(max)
                } else {
                    light = range.endInclusive.coerceAtLeast(min + gap)
                    dark = minOf(range.start, light - gap).coerceAtLeast(min)
                }
            },
            onValueChangeFinished = { onValueChangeFinished(dark, light) },
            valueRange = min..max,
            steps = thresholdSteps(),
        )
    }
}

private fun thresholdSteps(): Int {
    val interval = AmbientLightTheme.THRESHOLD_STEP_LUX
    return ((AmbientLightTheme.MAX_THRESHOLD_LUX -
        AmbientLightTheme.MIN_THRESHOLD_LUX) / interval).toInt() - 1
}
