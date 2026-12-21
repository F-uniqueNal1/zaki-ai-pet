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

    @Test
    fun zoneReactionsMapToUniqueRoomEffectsAndFeedback() {
        val head = ZakiMascotInteraction.HEAD_TAP.toFeedback()
        val belly = ZakiMascotInteraction.BELLY_RUB.toFeedback()
        val foot = ZakiMascotInteraction.FOOT_TAP.toFeedback()
        val ear = ZakiMascotInteraction.EAR_TAP.toFeedback()
        val swing = ZakiMascotInteraction.SWING.toFeedback()

        assertEquals(ZakiRoomEffect.DIZZY, head.effect)
        assertEquals(ZakiSoundEffect.POKE, head.sound)
        assertEquals(ZakiHapticCue.TAP, head.haptic)

        assertEquals(ZakiRoomEffect.GIGGLE, belly.effect)
        assertEquals(ZakiSoundEffect.TICKLE, belly.sound)
        assertEquals(ZakiHapticCue.TICKLE, belly.haptic)

        assertEquals(ZakiRoomEffect.JUMP, foot.effect)
        assertEquals(ZakiSoundEffect.PLAY, foot.sound)
        assertEquals(ZakiHapticCue.TAP, foot.haptic)

        assertEquals(ZakiRoomEffect.EAR_TWITCH, ear.effect)
        assertEquals(ZakiSoundEffect.PET, ear.sound)
        assertEquals(ZakiHapticCue.TAP, ear.haptic)

        assertEquals(ZakiRoomEffect.SWING, swing.effect)
        assertEquals(ZakiSoundEffect.SWING, swing.sound)
        assertEquals(ZakiHapticCue.TICKLE, swing.haptic)
    }

    @Test
    fun everyMascotInteractionHasFeedback() {
        val effects = ZakiMascotInteraction.entries.map { interaction -> interaction.toFeedback().effect }
        assertEquals(ZakiMascotInteraction.entries.size, effects.toSet().size)
    }
}
