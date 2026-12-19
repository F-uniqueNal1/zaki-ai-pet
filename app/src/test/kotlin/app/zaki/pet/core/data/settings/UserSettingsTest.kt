package app.zaki.pet.core.data.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserSettingsTest {

    @Test
    fun smartAiRequiresDisclosureAndToggle() {
        val defaults = UserSettings()

        assertFalse(defaults.aiDisclosureAccepted)
        assertTrue(defaults.smartAiEnabled)
        assertFalse(defaults.smartAiActive)

        val accepted = defaults.copy(aiDisclosureAccepted = true)
        assertTrue(accepted.smartAiActive)

        assertTrue(accepted.copy(smartAiEnabled = true).smartAiActive)
        assertFalse(accepted.copy(smartAiEnabled = false).smartAiActive)
        assertFalse(defaults.copy(aiDisclosureAccepted = false, smartAiEnabled = true).smartAiActive)
    }

    @Test
    fun voiceAndSpeechDefaultsAreOn() {
        val defaults = UserSettings()

        assertTrue(defaults.voiceEffectsEnabled)
        assertTrue(defaults.replySpeechEnabled)
        assertTrue(defaults.soundEffectsEnabled)
        assertTrue(defaults.hapticsEnabled)
        assertTrue(defaults.smartAiEnabled)
    }
}
