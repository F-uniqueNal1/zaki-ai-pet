package app.zaki.pet.feature.home

import app.zaki.pet.core.designsystem.component.ZakiRoomEffect
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.feature.game.domain.CareAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeRoomFeedbackTest {

    @Test
    fun feedingFliesFoodThenCrunchesInEveryRoom() {
        ZakiRoomStyle.entries.forEach { roomStyle ->
            val feedback = homeCareFeedback(CareAction.FEED, roomStyle)

            assertEquals(ZakiRoomEffect.FEED, feedback.effect)
            assertEquals(ZakiSoundEffect.FEED, feedback.sound)
            assertEquals(ZakiSoundEffect.CRUNCH, feedback.followUpSound)
            assertEquals(FEED_CRUNCH_DELAY_MILLIS, feedback.followUpDelayMillis)
            assertEquals(ZakiHapticCue.FEED, feedback.haptic)
        }
    }

    @Test
    fun bathroomPlayBubblesAndSplashes() {
        val feedback = homeCareFeedback(CareAction.PLAY, ZakiRoomStyle.BATHROOM)

        assertEquals(ZakiRoomEffect.PLAY, feedback.effect)
        assertEquals(ZakiSoundEffect.BUBBLE, feedback.sound)
        assertEquals(ZakiSoundEffect.SPLASH, feedback.followUpSound)
        assertEquals(PLAY_SPLASH_DELAY_MILLIS, feedback.followUpDelayMillis)
        assertEquals(ZakiHapticCue.TAP, feedback.haptic)
    }

    @Test
    fun bedroomPlayAndRestUseNightChime() {
        val play = homeCareFeedback(CareAction.PLAY, ZakiRoomStyle.BEDROOM)
        val rest = homeCareFeedback(CareAction.REST, ZakiRoomStyle.BEDROOM)

        assertEquals(ZakiRoomEffect.PLAY, play.effect)
        assertEquals(ZakiSoundEffect.NIGHT, play.sound)
        assertNull(play.followUpSound)
        assertEquals(ZakiRoomEffect.REST, rest.effect)
        assertEquals(ZakiSoundEffect.NIGHT, rest.sound)
        assertEquals(ZakiHapticCue.TAP, rest.haptic)
    }

    @Test
    fun livingRoomAndKitchenPlayUsePlayfulChirp() {
        listOf(ZakiRoomStyle.LIVING_ROOM, ZakiRoomStyle.KITCHEN).forEach { roomStyle ->
            val feedback = homeCareFeedback(CareAction.PLAY, roomStyle)

            assertEquals(ZakiRoomEffect.PLAY, feedback.effect)
            assertEquals(ZakiSoundEffect.PLAY, feedback.sound)
            assertNull(feedback.followUpSound)
        }
    }
}
