package app.royalreader.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AmbientLightThemeTest {

    @Test
    fun `default thresholds switch dark below the band and light above it`() {
        assertTrue(AmbientLightTheme.isDark(25f, currentlyDark = false))
        assertFalse(AmbientLightTheme.isDark(60f, currentlyDark = true))
    }

    @Test
    fun `readings inside the band keep the current theme`() {
        assertTrue(AmbientLightTheme.isDark(40f, currentlyDark = true))
        assertFalse(AmbientLightTheme.isDark(40f, currentlyDark = false))
    }

    @Test
    fun `custom dark threshold controls when the dark theme is applied`() {
        assertTrue(
            AmbientLightTheme.isDark(
                100f,
                currentlyDark = false,
                darkThresholdLux = 100f,
                lightThresholdLux = 200f,
            ),
        )
        assertFalse(
            AmbientLightTheme.isDark(
                150f,
                currentlyDark = false,
                darkThresholdLux = 100f,
                lightThresholdLux = 200f,
            ),
        )
    }

    @Test
    fun `custom light threshold controls when the light theme is restored`() {
        assertTrue(
            AmbientLightTheme.isDark(
                150f,
                currentlyDark = true,
                darkThresholdLux = 100f,
                lightThresholdLux = 200f,
            ),
        )
        assertFalse(
            AmbientLightTheme.isDark(
                200f,
                currentlyDark = true,
                darkThresholdLux = 100f,
                lightThresholdLux = 200f,
            ),
        )
    }

    @Test
    fun `normalizing keeps thresholds in range and separated by the hysteresis gap`() {
        assertEquals(
            AmbientLightTheme.Thresholds(
                darkLux = AmbientLightTheme.MIN_THRESHOLD_LUX,
                lightLux = AmbientLightTheme.MAX_THRESHOLD_LUX,
            ),
            AmbientLightTheme.normalizeThresholds(-10f, 500f),
        )
        assertEquals(
            AmbientLightTheme.Thresholds(darkLux = 20f, lightLux = 25f),
            AmbientLightTheme.normalizeThresholds(25f, 25f),
        )
    }

    @Test
    fun `nan reading keeps the current theme`() {
        assertTrue(AmbientLightTheme.isDark(Float.NaN, currentlyDark = true))
        assertFalse(AmbientLightTheme.isDark(Float.NaN, currentlyDark = false))
    }
}
