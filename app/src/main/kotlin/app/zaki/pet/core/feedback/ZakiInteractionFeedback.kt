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
}
