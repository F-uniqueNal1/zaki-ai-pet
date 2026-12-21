package app.zaki.pet.core.feedback

import app.zaki.pet.core.designsystem.component.ZakiMascotInteraction
import app.zaki.pet.core.designsystem.component.ZakiRoomEffect

data class ZakiInteractionFeedback(val effect: ZakiRoomEffect, val sound: ZakiSoundEffect, val haptic: ZakiHapticCue)

fun ZakiMascotInteraction.toFeedback(): ZakiInteractionFeedback = when (this) {
    ZakiMascotInteraction.POKE -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.POKE,
        sound = ZakiSoundEffect.POKE,
        haptic = ZakiHapticCue.TAP
    )
    ZakiMascotInteraction.TICKLE -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.TICKLE,
        sound = ZakiSoundEffect.TICKLE,
        haptic = ZakiHapticCue.TICKLE
    )
    ZakiMascotInteraction.PET -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.PET,
        sound = ZakiSoundEffect.PET,
        haptic = ZakiHapticCue.PET
    )
    ZakiMascotInteraction.HEAD_TAP -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.DIZZY,
        sound = ZakiSoundEffect.POKE,
        haptic = ZakiHapticCue.TAP
    )
    ZakiMascotInteraction.BELLY_RUB -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.GIGGLE,
        sound = ZakiSoundEffect.TICKLE,
        haptic = ZakiHapticCue.TICKLE
    )
    ZakiMascotInteraction.FOOT_TAP -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.JUMP,
        sound = ZakiSoundEffect.PLAY,
        haptic = ZakiHapticCue.TAP
    )
    ZakiMascotInteraction.EAR_TAP -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.EAR_TWITCH,
        sound = ZakiSoundEffect.PET,
        haptic = ZakiHapticCue.TAP
    )
    ZakiMascotInteraction.SWING -> ZakiInteractionFeedback(
        effect = ZakiRoomEffect.SWING,
        sound = ZakiSoundEffect.SWING,
        haptic = ZakiHapticCue.TICKLE
    )
}
