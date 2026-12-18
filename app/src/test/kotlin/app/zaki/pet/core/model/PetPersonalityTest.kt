package app.zaki.pet.core.model

import app.zaki.pet.core.data.settings.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class PetPersonalityTest {

    @Test
    fun storedValuesRoundTrip() {
        PetPersonality.entries.forEach { personality ->
            assertEquals(personality, PetPersonality.fromStored(personality.storageValue))
        }
    }

    @Test
    fun unknownOrMissingStoredValueFallsBackToFunny() {
        assertEquals(PetPersonality.FUNNY, PetPersonality.fromStored(null))
        assertEquals(PetPersonality.FUNNY, PetPersonality.fromStored("calm"))
    }

    @Test
    fun settingsDefaultToFunnyPersonality() {
        assertEquals(PetPersonality.FUNNY, UserSettings().personality)
    }
}
