package app.zaki.pet.core.feedback

import app.zaki.pet.core.designsystem.component.ZakiMascotInteraction
import app.zaki.pet.core.designsystem.component.ZakiRoomEffect
import org.junit.Assert.assertEquals
import org.junit.Test

class ZakiInteractionFeedbackTest {

    @Test
    fun pokeTickleAndPetMapToDistinctFeedback() {
        val poke = ZakiMascotInteraction.POKE.toFeedback()
        val tickle = ZakiMascotInteraction.TICKLE.toFeedback()
        val pet = ZakiMascotInteraction.PET.toFeedback()

        assertEquals(ZakiRoomEffect.POKE, poke.effect)
        assertEquals(ZakiSoundEffect.POKE, poke.sound)
        assertEquals(ZakiHapticCue.TAP, poke.haptic)

        assertEquals(ZakiRoomEffect.TICKLE, tickle.effect)
        assertEquals(ZakiSoundEffect.TICKLE, tickle.sound)
        assertEquals(ZakiHapticCue.TICKLE, tickle.haptic)

        assertEquals(ZakiRoomEffect.PET, pet.effect)
        assertEquals(ZakiSoundEffect.PET, pet.sound)
        assertEquals(ZakiHapticCue.PET, pet.haptic)
    }
}
