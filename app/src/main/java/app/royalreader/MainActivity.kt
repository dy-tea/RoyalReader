package app.royalreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import app.royalreader.core.rememberAmbientDarkTheme
import app.royalreader.core.theme.RoyalReaderTheme
import app.royalreader.ui.navigation.RoyalReaderApp
import app.royalreader.ui.settings.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settings by settingsViewModel.uiState.collectAsState()
            val darkTheme = rememberAmbientDarkTheme(
                enabled = settings.ambientDarkMode,
                darkThresholdLux = settings.ambientDarkThresholdLux,
                lightThresholdLux = settings.ambientLightThresholdLux,
            )
            RoyalReaderTheme(darkTheme = darkTheme) {
                RoyalReaderApp()
            }
        }
    }
}
