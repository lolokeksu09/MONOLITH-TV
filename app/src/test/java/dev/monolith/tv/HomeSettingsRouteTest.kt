package dev.monolith.tv

import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSettingsRouteTest {
    @Test fun directHomeSettingsStopsWithoutFallback() {
        val attempts = mutableListOf<String>()
        assertTrue(openHomeSelection { action -> attempts.add(action); true })
        assertEquals(listOf(Settings.ACTION_HOME_SETTINGS), attempts)
    }

    @Test fun unavailableHomeSettingsFallsBackToGeneralSettings() {
        val attempts = mutableListOf<String>()
        assertTrue(openHomeSelection { action ->
            attempts.add(action)
            action == Settings.ACTION_SETTINGS
        })
        assertEquals(listOf(Settings.ACTION_HOME_SETTINGS, Settings.ACTION_SETTINGS), attempts)
    }

    @Test fun bothUnavailableReturnFailureWithoutRetry() {
        val attempts = mutableListOf<String>()
        assertFalse(openHomeSelection { action -> attempts.add(action); false })
        assertEquals(listOf(Settings.ACTION_HOME_SETTINGS, Settings.ACTION_SETTINGS), attempts)
    }
}
