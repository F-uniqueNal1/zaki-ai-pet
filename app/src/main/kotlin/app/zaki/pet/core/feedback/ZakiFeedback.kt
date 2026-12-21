package app.zaki.pet.core.feedback

enum class ZakiSoundEffect {
    OPEN,
    PAGE,
    CATCH,
    MISS,
    REWARD,
    FEED,
    CRUNCH,
    PLAY,
    POKE,
    TICKLE,
    PET,
    BUBBLE,
    SPLASH,
    NIGHT,
    SWING
}

enum class ZakiHapticCue {
    TAP,
    CATCH,
    MISS,
    SUCCESS,
    FEED,
    TICKLE,
    PET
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
