package app.zaki.pet.core.data.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferenceTest {

    @Test
    fun storedValuesMapToThemes() {
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromStored(null))
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromStored("system"))
        assertEquals(ThemePreference.LIGHT, ThemePreference.fromStored("light"))
        assertEquals(ThemePreference.DARK, ThemePreference.fromStored("dark"))
    }

    @Test
    fun unknownStoredValueFallsBackToSystem() {
        assertEquals(ThemePreference.SYSTEM, ThemePreference.fromStored("sepia"))
    }

    @Test
    fun defaultsAreFamilyFriendly() {
        val settings = UserSettings()
        assertEquals(true, settings.soundEffectsEnabled)
        assertEquals(true, settings.hapticsEnabled)
        assertEquals(ThemePreference.SYSTEM, settings.theme)
    }
}
