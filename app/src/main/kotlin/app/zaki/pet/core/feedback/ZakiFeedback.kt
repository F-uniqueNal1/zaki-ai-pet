package app.zaki.pet.core.feedback

enum class ZakiSoundEffect {
    OPEN,
    PAGE,
    CATCH,
    MISS,
    REWARD
}

enum class ZakiHapticCue {
    TAP,
    CATCH,
    MISS,
    SUCCESS
}

interface ZakiTonePlayer {
    fun play(effect: ZakiSoundEffect)
}

/**
 * Small, settings-aware facade for on-device SFX and haptics. Short sound effects only;
 * Zaki never plays background music.
 */
class ZakiFeedback(
    private val isSoundEnabled: () -> Boolean,
    private val isHapticsEnabled: () -> Boolean,
    private val tonePlayer: ZakiTonePlayer,
    private val hapticPerformer: (ZakiHapticCue) -> Unit
) {
    fun sound(effect: ZakiSoundEffect) {
        if (isSoundEnabled()) tonePlayer.play(effect)
    }

    fun haptic(cue: ZakiHapticCue) {
        if (isHapticsEnabled()) hapticPerformer(cue)
    }
}
