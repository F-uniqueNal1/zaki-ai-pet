package app.zaki.pet.core.feedback

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZakiFeedbackTest {

    @Test
    fun soundAndHapticsAreGatedByTheirSettings() {
        val tones = mutableListOf<ZakiSoundEffect>()
        val haptics = mutableListOf<ZakiHapticCue>()
        var soundEnabled = false
        var hapticsEnabled = false
        val feedback = ZakiFeedback(
            isSoundEnabled = { soundEnabled },
            isHapticsEnabled = { hapticsEnabled },
            tonePlayer = object : ZakiTonePlayer {
                override fun play(effect: ZakiSoundEffect) {
                    tones += effect
                }
            },
            hapticPerformer = { cue -> haptics += cue }
        )

        feedback.sound(ZakiSoundEffect.CATCH)
        feedback.haptic(ZakiHapticCue.CATCH)
        assertTrue(tones.isEmpty())
        assertTrue(haptics.isEmpty())

        soundEnabled = true
        feedback.sound(ZakiSoundEffect.REWARD)
        feedback.haptic(ZakiHapticCue.SUCCESS)
        assertEquals(listOf(ZakiSoundEffect.REWARD), tones)
        assertTrue(haptics.isEmpty())

        hapticsEnabled = true
        soundEnabled = false
        feedback.sound(ZakiSoundEffect.MISS)
        feedback.haptic(ZakiHapticCue.MISS)
        assertEquals(listOf(ZakiSoundEffect.REWARD), tones)
        assertEquals(listOf(ZakiHapticCue.MISS), haptics)
    }

    @Test
    fun hapticCuesMapToPlatformHapticTypes() {
        assertEquals(HapticFeedbackType.TextHandleMove, ZakiHapticCue.TAP.toHapticFeedbackType())
        assertEquals(HapticFeedbackType.ContextClick, ZakiHapticCue.CATCH.toHapticFeedbackType())
        assertEquals(HapticFeedbackType.Reject, ZakiHapticCue.MISS.toHapticFeedbackType())
        assertEquals(HapticFeedbackType.Confirm, ZakiHapticCue.SUCCESS.toHapticFeedbackType())
    }
}
